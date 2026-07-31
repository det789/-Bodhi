package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

class TtsManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking

    private val _currentText = MutableStateFlow("")
    val currentText: StateFlow<String> = _currentText

    init {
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
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val thaiLocale = Locale("th", "TH")
            val result = tts?.setLanguage(thaiLocale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.language = Locale.US
            }
            tts?.setSpeechRate(0.95f)
            isInitialized = true
        } else {
            Log.e("TtsManager", "TTS Initialization failed")
        }
    }

    fun speak(text: String) {
        if (!isInitialized || tts == null) return

        if (_isSpeaking.value && _currentText.value == text) {
            stop()
            return
        }

        stop()
        _currentText.value = text
        _isSpeaking.value = true
        val cleanText = text.replace("💙", "").replace("*", "").trim()
        tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "BodhikijTtsId")
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
        _currentText.value = ""
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
    }
}
