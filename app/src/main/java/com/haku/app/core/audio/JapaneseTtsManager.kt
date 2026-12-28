package com.haku.app.core.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class TtsStatus {
    INITIALIZING,
    READY,
    JAPANESE_MISSING,
    ERROR
}

class JapaneseTtsManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private val _status = MutableStateFlow(TtsStatus.INITIALIZING)
    val status: StateFlow<TtsStatus> = _status.asStateFlow()

    override fun onInit(initStatus: Int) {
        if (initStatus != TextToSpeech.SUCCESS) {
            _status.value = TtsStatus.ERROR
            return
        }
        val engine = tts ?: return
        val result = engine.setLanguage(Locale.JAPANESE)
        _status.value = when (result) {
            TextToSpeech.LANG_MISSING_DATA, TextToSpeech.LANG_NOT_SUPPORTED -> TtsStatus.JAPANESE_MISSING
            else -> TtsStatus.READY
        }
    }

    fun speak(japaneseText: String, slow: Boolean = false) {
        val engine = tts ?: return
        if (_status.value != TtsStatus.READY) return
        engine.setSpeechRate(if (slow) 0.58f else 0.92f)
        engine.setPitch(1.0f)
        engine.speak(japaneseText, TextToSpeech.QUEUE_FLUSH, null, "haku_${System.currentTimeMillis()}")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
