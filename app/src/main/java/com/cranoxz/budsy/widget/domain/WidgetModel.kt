package com.cranoxz.budsy.widget.domain

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.material3.SheetState
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class WidgetModel(application: Application) : AndroidViewModel(application = application) {
    private val _isListening = MutableStateFlow(false)
    val isListening = _isListening.asStateFlow()
    private val _speechStatus = MutableStateFlow("")
    val speechStatus = _speechStatus.asStateFlow()

    fun changeStatus(string: String) {
        _speechStatus.value = string
    }

    private val _transcript = MutableStateFlow("")
    val transcript = _transcript.asStateFlow()

    fun transcript(string: String) {
        _transcript.value = string
    }

    private val recognizer: SpeechRecognizer?

    init {
        recognizer =
            if (SpeechRecognizer.isRecognitionAvailable(application.applicationContext)) SpeechRecognizer.createSpeechRecognizer(
                application.applicationContext
            ).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(p0: Bundle?) {
                        _isListening.value = true
                        _speechStatus.value = "Listening..."
                    }

                    override fun onResults(results: Bundle?) {
                        _isListening.value = false
                        val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                        if (!text.isNullOrBlank()) {
                            _transcript.value = text
                            _speechStatus.value = "got yaa..."
                        } else _speechStatus.value = "Tap retry to speak again."
                    }

                    override fun onError(error: Int) {
                        _speechStatus.value = "could not catch that [$error]. Tap retry."
                    }

                    override fun onBeginningOfSpeech() {}

                    override fun onBufferReceived(p0: ByteArray?) {}

                    override fun onEndOfSpeech() {}

                    override fun onEvent(p0: Int, p1: Bundle?) {}

                    override fun onPartialResults(result: Bundle?) {
                        val partial = result?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )?.firstOrNull()
                        if (!partial.isNullOrBlank()) _transcript.value = partial
                    }

                    override fun onRmsChanged(p0: Float) {}
                })
            }
            else null
    }

    fun startListening() {
        val sr = recognizer ?: run {
            _speechStatus.value = "Speech recognition unavailable on this device"
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
        }
        _isListening.value = true
        _speechStatus.value = "Listening..."
        sr.startListening(intent)
    }

    fun stopListening() = recognizer?.stopListening()

    override fun onCleared() {
        super.onCleared()
        recognizer?.destroy()
    }

}