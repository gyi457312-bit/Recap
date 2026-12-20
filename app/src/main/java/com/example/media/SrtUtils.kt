package com.example.media

import android.content.Context
import android.net.Uri
import com.example.data.model.SubtitleSegment
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object SrtUtils {
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val listType = Types.newParameterizedType(List::class.java, SubtitleSegment::class.java)
    private val listAdapter = moshi.adapter<List<SubtitleSegment>>(listType)

    fun toJson(segments: List<SubtitleSegment>): String = listAdapter.toJson(segments)

    fun fromJson(json: String): List<SubtitleSegment> {
        return try {
            listAdapter.fromJson(json).orEmpty()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun formatTimestamp(ms: Long): String {
        val safe = ms.coerceAtLeast(0L)
        val hours = safe / 3_600_000
        val minutes = (safe % 3_600_000) / 60_000
        val seconds = (safe % 60_000) / 1000
        val millis = safe % 1000
        return "%02d:%02d:%02d,%03d".format(hours, minutes, seconds, millis)
    }

    fun formatShortTime(ms: Long): String {
        val safe = (ms.coerceAtLeast(0L)) / 1000
        val minutes = safe / 60
        val seconds = safe % 60
        return "%d:%02d".format(minutes, seconds)
    }

    fun generateSrt(segments: List<SubtitleSegment>, useTranslated: Boolean = true): String {
        return buildString {
            segments.forEachIndexed { index, seg ->
                val text = if (useTranslated) seg.translatedText.ifBlank { seg.sourceText } else seg.sourceText
                appendLine(index + 1)
                appendLine("${formatTimestamp(seg.startMs)} --> ${formatTimestamp(seg.endMs)}")
                appendLine(text)
                appendLine()
            }
        }
    }

    fun parseSrt(content: String): List<SubtitleSegment> {
        val normalized = content.replace("\r\n", "\n").replace("\r", "\n").trim()
        if (normalized.isEmpty()) return emptyList()
        val blocks = normalized.split(Regex("\\n\\s*\\n"))
        val result = mutableListOf<SubtitleSegment>()
        var nextId = 1

        val timeRegex = Regex("(\\d{2}):(\\d{2}):(\\d{2})[,.](\\d{3})\\s*-->\\s*(\\d{2}):(\\d{2}):(\\d{2})[,.](\\d{3})")

        for (block in blocks) {
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val timeLineIndex = lines.indexOfFirst { timeRegex.containsMatchIn(it) }
            if (timeLineIndex == -1) continue
            val match = timeRegex.find(lines[timeLineIndex]) ?: continue
            val startMs = toMillis(
                match.groupValues[1].toLong(),
                match.groupValues[2].toLong(),
                match.groupValues[3].toLong(),
                match.groupValues[4].toLong()
            )
            val endMs = toMillis(
                match.groupValues[5].toLong(),
                match.groupValues[6].toLong(),
                match.groupValues[7].toLong(),
                match.groupValues[8].toLong()
            )
            val textLines = lines.drop(timeLineIndex + 1).joinToString(" ").trim()
            if (textLines.isNotEmpty()) {
                result.add(
                    SubtitleSegment(
                        id = nextId++,
                        startMs = startMs,
                        endMs = endMs.coerceAtLeast(startMs + 800L),
                        sourceText = textLines,
                        translatedText = ""
                    )
                )
            }
        }
        return result
    }

    fun readTextFromUri(context: Context, uri: Uri): String {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
            }.orEmpty()
        }.getOrDefault("")
    }

    private fun toMillis(h: Long, m: Long, s: Long, ms: Long): Long =
        h * 3_600_000L + m * 60_000L + s * 1000L + ms
}
