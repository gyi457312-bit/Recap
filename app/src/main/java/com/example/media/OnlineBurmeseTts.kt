package com.example.media

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.math.roundToInt

enum class BurmeseVoiceOption(
    val shortLabel: String,
    val burmeseLabel: String,
    val edgeVoiceName: String,
    val preferCloudMp3: Boolean = false
) {
    NILAR(
        shortLabel = "Nilar (F)",
        burmeseLabel = "နီလာ · မိန်းကလေး AI",
        edgeVoiceName = "my-MM-NilarNeural"
    ),
    THIHA(
        shortLabel = "Thiha (M)",
        burmeseLabel = "သီဟ · ယောက်ျားလေး AI",
        edgeVoiceName = "my-MM-ThihaNeural"
    ),
    CLOUD_MY(
        shortLabel = "Standard",
        burmeseLabel = "Cloud Burmese MP3",
        edgeVoiceName = "my-MM-NilarNeural",
        preferCloudMp3 = true
    )
}

data class TtsAudioResult(
    val cacheFile: File,
    val savedMediaStorePath: String?,
    val engineLabel: String
)

/**
 * Free, zero-API-key Burmese AI Voice synthesizer.
 * Works on ANY Android phone (even Xiaomi / Mi AI Speech Engine with no my-MM pack!):
 * 1. Microsoft Edge Neural TTS WebSocket (my-MM-NilarNeural / my-MM-ThihaNeural)
 * 2. Automatic fallback: Free Google Translate Burmese MP3 TTS (chunked cleanly)
 */
object OnlineBurmeseTts {
    private const val TRUSTED_CLIENT_TOKEN = "6A5AA1D4EAFF4E9FB37E23D68491D6F4"
    private const val CHROMIUM_FULL_VERSION = "130.0.2849.68"
    private const val WIN_EPOCH_OFFSET_SEC = 11644473600L

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun synthesizeToMp3(
        context: Context,
        text: String,
        voice: BurmeseVoiceOption,
        pitch: Float,
        rate: Float,
        fileBaseName: String,
        saveToMusic: Boolean = true
    ): TtsAudioResult? = withContext(Dispatchers.IO) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return@withContext null

        var mp3Bytes: ByteArray? = null
        var engineLabel = ""

        // 1) Try Microsoft Edge Neural Burmese AI voice (Nilar / Thiha) first
        if (!voice.preferCloudMp3) {
            mp3Bytes = tryEdgeNeuralTts(cleanText, voice.edgeVoiceName, pitch, rate)
            if (mp3Bytes != null && mp3Bytes.size > 512) {
                engineLabel = "Edge Neural AI (${voice.shortLabel})"
            } else {
                mp3Bytes = null
            }
        }

        // 2) Fallback: Free Cloud Burmese MP3 TTS (super reliable, zero voice pack needed!)
        if (mp3Bytes == null) {
            mp3Bytes = tryCloudBurmeseMp3(cleanText)
            if (mp3Bytes != null && mp3Bytes.size > 512) {
                engineLabel = "Free Burmese Cloud MP3"
            } else {
                mp3Bytes = null
            }
        }

        if (mp3Bytes == null) return@withContext null

        val safeName = "${fileBaseName.replace(Regex("[^a-zA-Z0-9_]"), "_")}.mp3"
        val cacheFile = File(context.cacheDir, safeName)
        FileOutputStream(cacheFile).use { it.write(mp3Bytes) }

        val savedPath = if (saveToMusic) {
            saveMp3ToMusic(context, cacheFile, safeName)
        } else null

        TtsAudioResult(
            cacheFile = cacheFile,
            savedMediaStorePath = savedPath,
            engineLabel = engineLabel
        )
    }

    private suspend fun tryEdgeNeuralTts(
        text: String,
        voiceName: String,
        pitch: Float,
        rate: Float
    ): ByteArray? = suspendCancellableCoroutine { cont ->
        val connId = UUID.randomUUID().toString().replace("-", "")
        val reqId = UUID.randomUUID().toString().replace("-", "")
        val secMsGec = generateSecMsGec()
        val url = "wss://speech.platform.bing.com/consumer/speech/synthesize/readaloud/edge/v1" +
            "?TrustedClientToken=$TRUSTED_CLIENT_TOKEN" +
            "&Sec-MS-GEC=$secMsGec" +
            "&Sec-MS-GEC-Version=1-$CHROMIUM_FULL_VERSION" +
            "&ConnectionId=$connId"

        val request = Request.Builder()
            .url(url)
            .header("Pragma", "no-cache")
            .header("Cache-Control", "no-cache")
            .header("Origin", "chrome-extension://jdiccldimpdaibmpdkjnbmckianbfold")
            .header(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36 Edg/130.0.0.0"
            )
            .build()

        val audioOut = ByteArrayOutputStream()
        var finished = false
        val ratePct = ((rate - 1.0f) * 100f).roundToInt().coerceIn(-40, 60)
        val rateStr = if (ratePct >= 0) "+$ratePct%" else "$ratePct%"
        val pitchHz = ((pitch - 1.0f) * 40f).roundToInt().coerceIn(-25, 25)
        val pitchStr = if (pitchHz >= 0) "+${pitchHz}Hz" else "${pitchHz}Hz"

        fun complete(bytes: ByteArray?) {
            if (!finished && cont.isActive) {
                finished = true
                cont.resume(bytes)
            }
        }

        val listener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val ts = isoTimestamp()
                val configPayload = "X-Timestamp:$ts\r\n" +
                    "Content-Type:application/json; charset=utf-8\r\n" +
                    "Path:speech.config\r\n\r\n" +
                    """{"context":{"synthesis":{"audio":{"metadataoptions":{"sentenceBoundaryEnabled":"false","wordBoundaryEnabled":"false"},"outputFormat":"audio-24khz-48kbitrate-mono-mp3"}}}}"""
                webSocket.send(configPayload)

                val escaped = escapeXml(text.take(1500))
                val ssml = "<speak version='1.0' xmlns='http://www.w3.org/2001/10/synthesis' xml:lang='my-MM'>" +
                    "<voice name='$voiceName'><prosody pitch='$pitchStr' rate='$rateStr' volume='+0%'>" +
                    escaped +
                    "</prosody></voice></speak>"
                val ssmlPayload = "X-RequestId:$reqId\r\n" +
                    "Content-Type:application/ssml+xml\r\n" +
                    "X-Timestamp:${ts}Z\r\n" +
                    "Path:ssml\r\n\r\n" +
                    ssml
                webSocket.send(ssmlPayload)
            }

            override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                val raw = bytes.toByteArray()
                if (raw.size < 2) return
                val headerLen = ((raw[0].toInt() and 0xFF) shl 8) or (raw[1].toInt() and 0xFF)
                val audioStart = 2 + headerLen
                if (audioStart < raw.size) {
                    val headerStr = String(raw, 2, headerLen.coerceAtMost(raw.size - 2), Charsets.UTF_8)
                    if (headerStr.contains("Path:audio")) {
                        audioOut.write(raw, audioStart, raw.size - audioStart)
                    }
                }
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                if (text.contains("Path:turn.end")) {
                    val result = audioOut.toByteArray()
                    webSocket.close(1000, "done")
                    complete(if (result.size > 256) result else null)
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                complete(null)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                val result = audioOut.toByteArray()
                complete(if (result.size > 256) result else null)
            }
        }

        val ws = client.newWebSocket(request, listener)
        cont.invokeOnCancellation {
            runCatching { ws.cancel() }
        }
    }

    /**
     * Chunks long Burmese scripts into <=150 char sentences and merges real MP3 frames.
     * Requires zero API key and zero on-device voice pack.
     */
    private fun tryCloudBurmeseMp3(fullText: String): ByteArray? {
        val chunks = splitBurmeseChunks(fullText, maxChars = 140)
        if (chunks.isEmpty()) return null
        val combined = ByteArrayOutputStream()
        var successCount = 0

        for (chunk in chunks.take(16)) {
            try {
                val encoded = URLEncoder.encode(chunk, "UTF-8")
                val url = "https://translate.googleapis.com/translate_tts?ie=UTF-8&tl=my&client=tw-ob&q=$encoded"
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36")
                    .header("Referer", "https://translate.google.com/")
                    .get()
                    .build()
                client.newCall(req).execute().use { res ->
                    if (res.isSuccessful) {
                        val bytes = res.body?.bytes()
                        if (bytes != null && bytes.size > 200) {
                            combined.write(bytes)
                            successCount++
                        }
                    }
                }
            } catch (_: Exception) {
                // Skip chunk failure and keep remaining audio if possible
            }
        }
        return if (successCount > 0) combined.toByteArray() else null
    }

    private fun splitBurmeseChunks(text: String, maxChars: Int): List<String> {
        val normalized = text.replace("\r\n", "\n")
            .split(Regex("(?<=[။\\n.!?])"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val chunks = mutableListOf<String>()
        var buffer = StringBuilder()
        for (part in normalized) {
            if (part.length > maxChars) {
                if (buffer.isNotEmpty()) {
                    chunks.add(buffer.toString().trim())
                    buffer = StringBuilder()
                }
                var idx = 0
                while (idx < part.length) {
                    val end = (idx + maxChars).coerceAtMost(part.length)
                    chunks.add(part.substring(idx, end).trim())
                    idx = end
                }
            } else if (buffer.length + part.length + 1 <= maxChars) {
                if (buffer.isNotEmpty()) buffer.append(" ")
                buffer.append(part)
            } else {
                chunks.add(buffer.toString().trim())
                buffer = StringBuilder(part)
            }
        }
        if (buffer.isNotEmpty()) chunks.add(buffer.toString().trim())
        return chunks
    }

    private fun saveMp3ToMusic(context: Context, src: File, displayName: String): String? {
        return try {
            val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                put(MediaStore.MediaColumns.MIME_TYPE, "audio/mpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_MUSIC}/MyaRecap")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }
            val uri = context.contentResolver.insert(collection, values) ?: return null
            context.contentResolver.openOutputStream(uri)?.use { out ->
                src.inputStream().use { input -> input.copyTo(out) }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
            }
            "Music/MyaRecap/$displayName"
        } catch (_: Exception) {
            null
        }
    }

    private fun generateSecMsGec(): String {
        var ticks = (System.currentTimeMillis() / 1000L) + WIN_EPOCH_OFFSET_SEC
        ticks -= (ticks % 300L) // Round down to nearest 5 minutes
        ticks *= 10_000_000L // Convert seconds to 100-ns Windows file time ticks
        val strToHash = "$ticks$TRUSTED_CLIENT_TOKEN"
        val digest = MessageDigest.getInstance("SHA-256").digest(strToHash.toByteArray(Charsets.US_ASCII))
        return digest.joinToString("") { "%02X".format(it) }
    }

    private fun isoTimestamp(): String {
        val sdf = SimpleDateFormat("EEE MMM dd yyyy HH:mm:ss 'GMT+0000 (Coordinated Universal Time)'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    private fun escapeXml(input: String): String =
        input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
}
