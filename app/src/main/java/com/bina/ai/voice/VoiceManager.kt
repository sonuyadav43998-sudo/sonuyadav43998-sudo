package com.bina.ai.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** Speech-to-text (SpeechRecognizer) + Text-to-speech (TextToSpeech). */
class VoiceManager(
    private val ctx: Context,
    private val onFinal: (String) -> Unit
) {
    var listening by mutableStateOf(false)
        private set
    var heard by mutableStateOf("")
        private set
    var error by mutableStateOf<String?>(null)

    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(ctx) { /* ready */ }
    }

    fun start(lang: String) {
        error = null
        if (!SpeechRecognizer.isRecognitionAvailable(ctx)) {
            error = "इस फ़ोन पर वॉइस रिकग्निशन उपलब्ध नहीं है।"
            return
        }
        stopSpeaking()
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(ctx).also { r ->
            r.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onEvent(eventType: Int, params: Bundle?) {}

                override fun onError(code: Int) {
                    listening = false
                    error = when (code) {
                        SpeechRecognizer.ERROR_NO_MATCH,
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "कुछ सुनाई नहीं दिया, फिर से बोलिए।"
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "नेटवर्क की दिक्कत है।"
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "माइक की अनुमति दीजिए।"
                        else -> "वॉइस एरर ($code)"
                    }
                }

                override fun onResults(results: Bundle?) {
                    listening = false
                    val text = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                    heard = ""
                    if (!text.isNullOrBlank()) onFinal(text)
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    heard = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull() ?: ""
                }
            })
        }
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        heard = ""
        listening = true
        recognizer?.startListening(i)
    }

    fun stopListening() {
        recognizer?.stopListening()
        listening = false
    }

    fun speak(text: String, tag: String = "auto") {
        val hindi = text.any { it.code in 0x0900..0x097F }
        val loc = if (tag == "auto") {
            if (hindi) Locale("hi", "IN") else Locale.getDefault()
        } else {
            Locale.forLanguageTag(tag)
        }
        val r = tts?.setLanguage(loc)
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.setLanguage(Locale.getDefault())
        }
        tts?.speak(text.take(3500), TextToSpeech.QUEUE_FLUSH, null, "bina")
    }

    fun stopSpeaking() {
        tts?.stop()
    }

    fun destroy() {
        recognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
    }
}
