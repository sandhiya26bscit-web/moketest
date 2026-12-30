package com.translia.dictionary.data.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class SpeechManager(context: Context) : TextToSpeech.OnInitListener {

    private var textToSpeech: TextToSpeech? = null
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private var speechRate: Float = 0.9f
    private val tamilLocale = Locale.forLanguageTag("ta-IN")
    private val englishLocale = Locale.US

    init {
        textToSpeech = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        _isReady.value = status == TextToSpeech.SUCCESS
        if (_isReady.value) {
            textToSpeech?.setSpeechRate(speechRate)
        }
    }

    fun updateSpeechRate(rate: Float) {
        speechRate = rate.coerceIn(0.6f, 1.3f)
        textToSpeech?.setSpeechRate(speechRate)
    }

    fun speakTamil(tamilText: String, fallbackTransliteration: String = "") {
        val engine = textToSpeech ?: return
        if (!_isReady.value) return
        val availability = engine.isLanguageAvailable(tamilLocale)
        if (availability >= TextToSpeech.LANG_AVAILABLE) {
            engine.language = tamilLocale
            engine.setSpeechRate(speechRate)
            engine.speak(tamilText, TextToSpeech.QUEUE_FLUSH, null, "translia_ta")
        } else if (fallbackTransliteration.isNotBlank()) {
            speakEnglish(fallbackTransliteration)
        }
    }

    fun speakEnglish(text: String) {
        val engine = textToSpeech ?: return
        if (!_isReady.value) return
        engine.language = englishLocale
        engine.setSpeechRate(speechRate)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "translia_en")
    }

    fun stop() {
        textToSpeech?.stop()
    }

    fun shutdown() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        _isReady.value = false
    }
}
