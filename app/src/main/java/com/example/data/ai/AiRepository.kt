package com.example.data.ai

import com.example.data.model.AiEngineMode
import com.example.data.model.AiSettings
import com.example.data.model.SubtitleSegment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class AiResponse<out T> {
    data class Success<T>(
        val data: T,
        val engineLabel: String,
        val isPlaceholderNotice: Boolean = false
    ) : AiResponse<T>()

    data class Error(val message: String) : AiResponse<Nothing>()
}

/**
 * Single AI repository interface used by all MyaRecap tools.
 * Supports:
 * 1. Sample Preview (placeholder response when Firebase AI Logic is declined/disabled)
 * 2. Offline Glossary (100% on-device Burmese phrase mapping)
 * 3. Local LAN OpenAI-compatible Server (Ollama / LM Studio / LocalAI — zero API keys!)
 */
interface AiRepository {
    suspend fun translateSegments(
        segments: List<SubtitleSegment>,
        settings: AiSettings,
        onBatchProgress: (done: Int, total: Int, stage: String) -> Unit
    ): AiResponse<List<SubtitleSegment>>

    suspend fun generateRecapScript(
        sourceNotes: String,
        tone: String,
        targetMinutes: Int,
        settings: AiSettings
    ): AiResponse<String>

    suspend fun generateCaptionAndHashtags(
        title: String,
        scriptSnippet: String,
        settings: AiSettings
    ): AiResponse<Pair<String, String>>

    suspend fun testLocalServer(serverUrl: String, modelName: String): AiResponse<String>
}

class StudioAiRepository : AiRepository {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    override suspend fun translateSegments(
        segments: List<SubtitleSegment>,
        settings: AiSettings,
        onBatchProgress: (done: Int, total: Int, stage: String) -> Unit
    ): AiResponse<List<SubtitleSegment>> = withContext(Dispatchers.IO) {
        if (segments.isEmpty()) return@withContext AiResponse.Error("ဘာသာပြန်ရန် စာတန်းမရှိသေးပါ။")

        when (settings.mode) {
            AiEngineMode.LOCAL_GLOSSARY -> {
                val results = mutableListOf<SubtitleSegment>()
                segments.forEachIndexed { index, seg ->
                    onBatchProgress(index, segments.size, "Prepare")
                    delay(90)
                    onBatchProgress(index, segments.size, "Reply")
                    val translated = MyanmarOfflineGlossary.translateLine(seg.sourceText)
                    results.add(seg.copy(translatedText = translated))
                    onBatchProgress(index + 1, segments.size, "Check")
                }
                AiResponse.Success(
                    data = results,
                    engineLabel = "Offline Glossary (100% Local)",
                    isPlaceholderNotice = false
                )
            }

            AiEngineMode.SAMPLE_PREVIEW -> {
                val sampleLines = listOf(
                    "မင်းက အမှန်တရားကို ဒီလောက်ကြာအောင် ဖုံးကွယ်ထားခဲ့တာလား။",
                    "ဒီည မင်းမသွားလို့ မဖြစ်ဘူး… ငါတို့အားလုံး အန္တရာယ်ရှိနေပြီ။",
                    "မင်းကို ဘယ်သူမှ ထိခိုက်အောင် မလုပ်နိုင်စေရဘူးလို့ ငါကတိပေးတယ်။",
                    "နောက်ဆုံးတော့ မင်းငါ့ကို လိမ်ခဲ့တယ်ဆိုတာ အားလုံးသိသွားကြပြီ။",
                    "ဒီလက်စားချေမှုက အခုမှ စတင်တာပါ… ဘယ်သူမှ ထွက်ပြေးလို့မရဘူး။",
                    "အချိန်တိုင်း မင်းအနားမှာပဲ နေချင်ခဲ့တာပါ။"
                )
                val results = mutableListOf<SubtitleSegment>()
                segments.forEachIndexed { index, seg ->
                    onBatchProgress(index, segments.size, "Prepare")
                    delay(140)
                    onBatchProgress(index, segments.size, "Send")
                    delay(180)
                    onBatchProgress(index, segments.size, "Reply")
                    val previewText = if (seg.translatedText.isNotBlank() && !seg.translatedText.startsWith("[Sample]")) {
                        seg.translatedText
                    } else {
                        val glossaryHit = MyanmarOfflineGlossary.translateLine(seg.sourceText)
                        if (!glossaryHit.startsWith("[Local]")) glossaryHit
                        else sampleLines[index % sampleLines.size]
                    }
                    results.add(seg.copy(translatedText = previewText))
                    onBatchProgress(index + 1, segments.size, "Check")
                }
                AiResponse.Success(
                    data = results,
                    engineLabel = "Sample Preview (Firebase Required for live Gemini AI)",
                    isPlaceholderNotice = true
                )
            }

            AiEngineMode.LOCAL_LAN_LLM -> {
                val baseUrl = settings.localServerUrl.trim().trimEnd('/')
                if (!baseUrl.startsWith("http://") && !baseUrl.startsWith("https://")) {
                    return@withContext AiResponse.Error("Server URL ကို http:// သို့မဟုတ် https:// ဖြင့် စတင်ထည့်ပေးပါ။")
                }
                val batchSize = 6
                val batches = segments.chunked(batchSize)
                val translatedAll = mutableListOf<SubtitleSegment>()
                var done = 0
                try {
                    for (batch in batches) {
                        onBatchProgress(done, segments.size, "Prepare")
                        val prompt = buildString {
                            appendLine("Translate each numbered subtitle line into natural spoken Burmese (Myanmar Unicode) suitable for short drama videos. Reply strictly as numbered lines matching the input count (e.g. 1. ...).")
                            batch.forEachIndexed { i, seg ->
                                appendLine("${i + 1}. ${seg.sourceText}")
                            }
                        }
                        onBatchProgress(done, segments.size, "Send")
                        val reply = callLocalOpenAiChat(baseUrl, settings.localModelName, prompt)
                        onBatchProgress(done, segments.size, "Reply")
                        val lines = parseNumberedLines(reply, batch.size)
                        batch.forEachIndexed { i, seg ->
                            val line = lines.getOrNull(i)?.takeIf { it.isNotBlank() }
                                ?: MyanmarOfflineGlossary.translateLine(seg.sourceText)
                            translatedAll.add(seg.copy(translatedText = line))
                        }
                        done += batch.size
                        onBatchProgress(done, segments.size, "Check")
                    }
                    AiResponse.Success(
                        data = translatedAll,
                        engineLabel = "Local Server (${settings.localModelName})",
                        isPlaceholderNotice = false
                    )
                } catch (e: Exception) {
                    AiResponse.Error(
                        "Local AI Server ချိတ်ဆက်မရပါ: ${e.localizedMessage ?: "Network error"}\nOffline Glossary သို့မဟုတ် Sample Preview သို့ ပြောင်းသုံးနိုင်ပါသည်။"
                    )
                }
            }
        }
    }

    override suspend fun generateRecapScript(
        sourceNotes: String,
        tone: String,
        targetMinutes: Int,
        settings: AiSettings
    ): AiResponse<String> = withContext(Dispatchers.IO) {
        val cleanInput = sourceNotes.trim().ifBlank { "ဇာတ်လမ်းအကျဉ်း ရေးသားရန် အကြောင်းအရာ" }
        when (settings.mode) {
            AiEngineMode.LOCAL_LAN_LLM -> {
                try {
                    val prompt = """
                        Write a gripping Burmese (Myanmar Unicode) movie recap voice-over script (~$targetMinutes minutes, tone: $tone) based on these notes:
                        $cleanInput
                        Include: [Hook], [Body], and [Ending CTA].
                    """.trimIndent()
                    val reply = callLocalOpenAiChat(
                        settings.localServerUrl.trim().trimEnd('/'),
                        settings.localModelName,
                        prompt
                    )
                    AiResponse.Success(reply, "Local Server (${settings.localModelName})", false)
                } catch (e: Exception) {
                    AiResponse.Error("Local AI Server ချိတ်ဆက်မရပါ: ${e.localizedMessage}")
                }
            }

            AiEngineMode.LOCAL_GLOSSARY, AiEngineMode.SAMPLE_PREVIEW -> {
                delay(450)
                val script = """
                    [Hook — အဖွင့် ၅ စက္ကန့်]
                    လူတိုင်းထင်ထားသလို မဟုတ်ဘဲ ဒီဇာတ်လမ်းရဲ့ အစစ်အမှန်လျှို့ဝှက်ချက်က ဒီညမှာ ပေါ်လာပါတော့မယ်။ ($tone · ~$targetMinutes မိနစ်)

                    [ဇာတ်လမ်းအကျဉ်း — Main Story]
                    "$cleanInput" ကို အခြေခံပြီး ပြောရရင် အဓိကဇာတ်ကောင်ဟာ အတိတ်က နာကျင်စရာတွေကို ဖုံးကွယ်ထားခဲ့ရပါတယ်။ အစပိုင်းမှာ သာမန်တွေ့ဆုံမှုတစ်ခုလို့ ထင်ခဲ့ကြပေမယ့် နောက်ကွယ်မှာတော့ မထင်မှတ်ထားတဲ့ လျှို့ဝှက်အကြံအစည်ကြီး ရှိနေပါတယ်။

                    [အထွတ်အထိပ် — Climax]
                    အမှန်တရားကို သိလိုက်ရတဲ့ အခိုက်အတန့်မှာတော့ ဘယ်သူ့ကို ယုံရမလဲ ဆိုတာ ဆုံးဖြတ်ဖို့ အရမ်းခက်ခဲသွားခဲ့ပါတယ်။

                    [နိဂုံး — Ending CTA]
                    ဒီဇာတ်လမ်းရဲ့ အဆက်ကို သိချင်ရင် Like & Follow လုပ်ထားပေးပြီး Comment မှာ ခံစားချက်လေး ရေးခဲ့ပါဦးနော်။
                """.trimIndent()
                AiResponse.Success(
                    data = script,
                    engineLabel = "Sample Preview (Firebase Required for live Gemini AI)",
                    isPlaceholderNotice = true
                )
            }
        }
    }

    override suspend fun generateCaptionAndHashtags(
        title: String,
        scriptSnippet: String,
        settings: AiSettings
    ): AiResponse<Pair<String, String>> = withContext(Dispatchers.IO) {
        when (settings.mode) {
            AiEngineMode.LOCAL_LAN_LLM -> {
                try {
                    val prompt = """
                        Create a catchy Burmese TikTok/Reels post caption and 6 hashtags for a movie recap titled "$title".
                        Context: ${scriptSnippet.take(300)}
                        Return two sections separated by "---": first the Burmese caption, second the space-separated hashtags.
                    """.trimIndent()
                    val reply = callLocalOpenAiChat(
                        settings.localServerUrl.trim().trimEnd('/'),
                        settings.localModelName,
                        prompt
                    )
                    val parts = reply.split("---")
                    val caption = parts.getOrNull(0)?.trim().orEmpty().ifBlank { reply.trim() }
                    val tags = parts.getOrNull(1)?.trim().orEmpty()
                        .ifBlank { "#ဇာတ်လမ်းအကျဉ်း #မြန်မာစာတန်းထိုး #MyaRecap #MovieRecapMM" }
                    AiResponse.Success(caption to tags, "Local Server (${settings.localModelName})", false)
                } catch (e: Exception) {
                    AiResponse.Error("Local AI Server ချိတ်ဆက်မရပါ: ${e.localizedMessage}")
                }
            }

            AiEngineMode.LOCAL_GLOSSARY, AiEngineMode.SAMPLE_PREVIEW -> {
                delay(280)
                val pair = MyanmarOfflineGlossary.buildOfflineCaption(title)
                AiResponse.Success(
                    data = pair,
                    engineLabel = "Sample Template (Firebase Required for live Gemini AI)",
                    isPlaceholderNotice = true
                )
            }
        }
    }

    override suspend fun testLocalServer(serverUrl: String, modelName: String): AiResponse<String> =
        withContext(Dispatchers.IO) {
            val base = serverUrl.trim().trimEnd('/')
            if (!base.startsWith("http://") && !base.startsWith("https://")) {
                return@withContext AiResponse.Error("URL သည် http:// သို့မဟုတ် https:// ဖြင့် စတင်ရပါမည်။")
            }
            try {
                val request = Request.Builder()
                    .url("$base/models")
                    .get()
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        AiResponse.Success(
                            "Local AI Server ချိတ်ဆက်အောင်မြင်ပါသည်! (HTTP ${response.code} · $modelName)",
                            "Local Server"
                        )
                    } else {
                        AiResponse.Error("Server မှ HTTP ${response.code} ပြန်လာပါသည်။ URL နှင့် Ollama/LM Studio ဖွင့်ထားခြင်း ရှိမရှိ စစ်ဆေးပါ။")
                    }
                }
            } catch (e: Exception) {
                AiResponse.Error("ချိတ်ဆက်မရပါ: ${e.localizedMessage ?: "Host unreachable"}")
            }
        }

    private fun callLocalOpenAiChat(baseUrl: String, modelName: String, userPrompt: String): String {
        val bodyJson = JSONObject().apply {
            put("model", modelName)
            put("temperature", 0.3)
            put(
                "messages",
                JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", "You are a helpful Burmese movie recap and subtitle translator.")
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", userPrompt)
                    })
                }
            )
        }
        val request = Request.Builder()
            .url("$baseUrl/chat/completions")
            .post(bodyJson.toString().toRequestBody(jsonMediaType))
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}: ${response.message}")
            }
            val raw = response.body?.string().orEmpty()
            val json = JSONObject(raw)
            return json.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
        }
    }

    private fun parseNumberedLines(raw: String, expectedCount: Int): List<String> {
        val lines = raw.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { it.replace(Regex("^\\d+[.):\\-]\\s*"), "") }
        return if (lines.size >= expectedCount) lines.take(expectedCount) else lines
    }
}
