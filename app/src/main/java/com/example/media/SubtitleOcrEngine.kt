package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.example.data.model.SubtitleSegment
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import kotlin.coroutines.resume
import kotlin.math.min

/**
 * Extracts REAL subtitles directly from a user's video on-device (100% free & offline!):
 * 1. Reads embedded soft subtitle tracks (MP4/MKV text tracks) when present.
 * 2. Otherwise scans the bottom subtitle zone across sampled frames using
 *    bundled ML Kit Chinese + English OCR to capture hardcoded subtitles.
 */
object SubtitleOcrEngine {

    suspend fun extractSubtitles(
        context: Context,
        videoUri: Uri,
        durationMs: Long,
        onProgress: (percent: Int, status: String) -> Unit
    ): List<SubtitleSegment> = withContext(Dispatchers.IO) {
        onProgress(8, "Checking embedded subtitle track...")
        val embedded = tryExtractEmbeddedSubtitles(context, videoUri)
        if (embedded.isNotEmpty()) {
            onProgress(100, "Found ${embedded.size} embedded subtitle lines!")
            return@withContext embedded
        }

        // Fallback: Scan hardcoded burned-in subtitles via bundled ML Kit Chinese+English OCR
        onProgress(16, "Scanning hardcoded subtitles from video frames...")
        val safeDurationMs = durationMs.coerceAtLeast(3_000L)
        // Adaptive sampling: up to 24 frames across the video so OCR finishes swiftly on phones
        val targetSamples = when {
            safeDurationMs <= 30_000L -> 12
            safeDurationMs <= 120_000L -> 18
            else -> 24
        }
        val stepMs = (safeDurationMs / targetSamples).coerceAtLeast(1_500L)

        val retriever = MediaMetadataRetriever()
        val recognizer = TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
        val rawCues = mutableListOf<Pair<Long, String>>()

        try {
            retriever.setDataSource(context, videoUri)
            for (i in 0 until targetSamples) {
                val timeMs = (i * stepMs + stepMs / 3L).coerceAtMost((safeDurationMs - 300L).coerceAtLeast(0L))
                val pct = (18 + ((i + 1) * 76) / targetSamples).coerceIn(18, 95)
                onProgress(pct, "OCR scanning subtitle frame ${i + 1}/$targetSamples...")

                val frame = retriever.getFrameAtTime(timeMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: continue
                val cropped = cropSubtitleBand(frame)
                if (cropped !== frame) frame.recycle()

                val text = runOcrText(recognizer, cropped)
                cropped.recycle()

                val cleaned = cleanSubtitleText(text)
                if (cleaned.isNotBlank()) {
                    rawCues.add(timeMs to cleaned)
                }
            }
        } catch (_: Exception) {
            // Safely continue with whatever cues were captured
        } finally {
            runCatching { retriever.release() }
            runCatching { recognizer.close() }
        }

        onProgress(98, "Merging duplicate subtitle cues...")
        val merged = mergeConsecutiveCues(rawCues, stepMs)
        onProgress(
            100,
            if (merged.isNotEmpty()) "Extracted ${merged.size} real subtitle lines!"
            else "No readable hardcoded subtitles detected"
        )
        merged
    }

    private fun tryExtractEmbeddedSubtitles(context: Context, uri: Uri): List<SubtitleSegment> {
        val extractor = MediaExtractor()
        val found = mutableListOf<SubtitleSegment>()
        try {
            extractor.setDataSource(context, uri, null)
            var textTrack = -1
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME).orEmpty().lowercase()
                if (mime.startsWith("text/") || mime.contains("subrip") || mime.contains("tx3g") || mime.contains("webvtt")) {
                    textTrack = i
                    break
                }
            }
            if (textTrack < 0) return emptyList()

            extractor.selectTrack(textTrack)
            val buffer = ByteBuffer.allocate(64 * 1024)
            var idx = 1
            while (idx <= 120) {
                buffer.clear()
                val size = extractor.readSampleData(buffer, 0)
                if (size <= 0) break
                val startMs = (extractor.sampleTime / 1000L).coerceAtLeast(0L)
                val bytes = ByteArray(size)
                buffer.get(bytes)
                val decoded = String(bytes, Charsets.UTF_8)
                    .replace(Regex("[\\u0000-\\u001F]"), " ")
                    .trim()
                val cleaned = cleanSubtitleText(decoded)
                if (cleaned.isNotBlank()) {
                    found.add(
                        SubtitleSegment(
                            id = idx++,
                            startMs = startMs,
                            endMs = startMs + 3_500L,
                            sourceText = cleaned,
                            translatedText = ""
                        )
                    )
                }
                if (!extractor.advance()) break
            }
        } catch (_: Exception) {
            return emptyList()
        } finally {
            runCatching { extractor.release() }
        }
        return found
    }

    /**
     * Crops the bottom 38% of the video frame (where short-drama Chinese/English subtitles sit)
     * and scales to a reasonable width so ML Kit OCR runs fast and accurately.
     */
    private fun cropSubtitleBand(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        if (w < 64 || h < 64) return src
        val cropTop = (h * 0.60f).toInt().coerceIn(0, h - 40)
        val cropH = (h - cropTop).coerceAtLeast(40)
        val band = Bitmap.createBitmap(src, 0, cropTop, w, cropH)
        val maxW = 960f
        if (band.width <= maxW) return band
        val scale = min(maxW / band.width, 1f)
        val scaled = Bitmap.createScaledBitmap(
            band,
            (band.width * scale).toInt().coerceAtLeast(1),
            (band.height * scale).toInt().coerceAtLeast(1),
            true
        )
        if (scaled !== band) band.recycle()
        return scaled
    }

    private suspend fun runOcrText(
        recognizer: com.google.mlkit.vision.text.TextRecognizer,
        bitmap: Bitmap
    ): String = suspendCancellableCoroutine { cont ->
        val image = InputImage.fromBitmap(bitmap, 0)
        recognizer.process(image)
            .addOnSuccessListener { result ->
                if (cont.isActive) cont.resume(result.text.orEmpty())
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume("")
            }
    }

    private fun cleanSubtitleText(raw: String): String {
        val lines = raw.lines()
            .map { it.trim() }
            .filter { line ->
                line.length >= 2 &&
                    // Ignore pure timestamps/watermark noise like "00:12" or "123"
                    !line.matches(Regex("^[\\d:.,\\-\\s/]+$")) &&
                    !line.startsWith("@")
            }
        return lines.joinToString(" ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(160)
    }

    private fun mergeConsecutiveCues(raw: List<Pair<Long, String>>, stepMs: Long): List<SubtitleSegment> {
        if (raw.isEmpty()) return emptyList()
        val result = mutableListOf<SubtitleSegment>()
        var currentStart = raw.first().first
        var currentText = raw.first().second
        var currentEnd = currentStart + stepMs

        for (i in 1 until raw.size) {
            val (timeMs, text) = raw[i]
            if (isSimilarText(currentText, text)) {
                currentEnd = timeMs + stepMs
                if (text.length > currentText.length) currentText = text
            } else {
                result.add(
                    SubtitleSegment(
                        id = result.size + 1,
                        startMs = currentStart,
                        endMs = currentEnd.coerceAtLeast(currentStart + 1_800L),
                        sourceText = currentText,
                        translatedText = ""
                    )
                )
                currentStart = timeMs
                currentText = text
                currentEnd = timeMs + stepMs
            }
        }
        result.add(
            SubtitleSegment(
                id = result.size + 1,
                startMs = currentStart,
                endMs = currentEnd.coerceAtLeast(currentStart + 1_800L),
                sourceText = currentText,
                translatedText = ""
            )
        )
        return result.take(80)
    }

    private fun isSimilarText(a: String, b: String): Boolean {
        val na = a.lowercase().replace(Regex("[\\s\\p{Punct}]"), "")
        val nb = b.lowercase().replace(Regex("[\\s\\p{Punct}]"), "")
        if (na == nb) return true
        if (na.isEmpty() || nb.isEmpty()) return false
        if (na.contains(nb) || nb.contains(na)) return true
        val common = na.toSet().intersect(nb.toSet()).size
        val union = na.toSet().union(nb.toSet()).size.coerceAtLeast(1)
        return (common.toFloat() / union) >= 0.72f
    }
}
