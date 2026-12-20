package com.example.media

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale

class TtsVoiceEngine(private val context: Context) {
    private var tts: TextToSpeech? = null
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _statusMessage = MutableStateFlow("Device TTS initializing...")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    private val _hasBurmeseVoice = MutableStateFlow(false)
    val hasBurmeseVoice: StateFlow<Boolean> = _hasBurmeseVoice.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val burmeseLocale = Locale("my", "MM")
                val res = tts?.isLanguageAvailable(burmeseLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                if (res >= TextToSpeech.LANG_AVAILABLE) {
                    tts?.language = burmeseLocale
                    _hasBurmeseVoice.value = true
                    _statusMessage.value = "Burmese (my-MM) TTS Ready"
                } else {
                    tts?.language = Locale.getDefault()
                    _hasBurmeseVoice.value = false
                    _statusMessage.value = "System TTS Ready (Install Google Burmese voice pack in Android Settings for my-MM)"
                }
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }
                })
                _isReady.value = true
            } else {
                _statusMessage.value = "Device TTS engine unavailable"
            }
        }
    }

    fun speak(text: String, pitch: Float = 1.0f, rate: Float = 1.0f) {
        if (text.isBlank()) return
        if (!_isReady.value) {
            _statusMessage.value = "TTS engine is still loading — please wait a second and tap again."
            return
        }
        runCatching {
            tts?.setPitch(pitch.coerceIn(0.6f, 1.8f))
            tts?.setSpeechRate(rate.coerceIn(0.5f, 2.0f))
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "myarecap_preview")
        }.onFailure {
            _isSpeaking.value = false
            _statusMessage.value = "Could not start TTS playback on this device."
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
        _isSpeaking.value = false
    }

    fun exportWavToMusic(
        text: String,
        pitch: Float,
        rate: Float,
        fileBaseName: String,
        onComplete: (String?) -> Unit
    ) {
        if (!_isReady.value || text.isBlank()) {
            onComplete(null)
            return
        }
        val safeName = "${fileBaseName.replace(Regex("[^a-zA-Z0-9_]"), "_")}.wav"
        val cacheWav = File(context.cacheDir, safeName)
        if (cacheWav.exists()) cacheWav.delete()

        tts?.setPitch(pitch.coerceIn(0.6f, 1.8f))
        tts?.setSpeechRate(rate.coerceIn(0.5f, 2.0f))
        val utteranceId = "export_${System.currentTimeMillis()}"
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {
                _isSpeaking.value = true
            }

            override fun onDone(id: String?) {
                _isSpeaking.value = false
                if (id == utteranceId && cacheWav.exists() && cacheWav.length() > 0L) {
                    val saved = saveWav(cacheWav, safeName)
                    onComplete(saved)
                } else {
                    onComplete(null)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) {
                _isSpeaking.value = false
                if (id == utteranceId) onComplete(null)
            }
        })
        tts?.synthesizeToFile(text, null, cacheWav, utteranceId)
    }

    private fun saveWav(src: File, displayName: String): String? {
        return try {
            val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                put(MediaStore.MediaColumns.MIME_TYPE, "audio/wav")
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

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
    }
}
