package com.ooredoo_robot_app.utils

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SpeechToTextState {
    INITIALIZING,
    IDLE,
    LISTENING,
    STOPPED,
    RELEASED,
    ERROR
}

data class SpeechUpdate(
    val text: String? = null,
    val isFinal: Boolean = false,
    val isNewUtterance: Boolean = false
)

object SpeechToTextUtils {
    private const val TAG = "SpeechToText"
    private const val SILENCE_TIMEOUT_MS = 10_000L
    private const val RESTART_DELAY_MS = 350L

    private val mainHandler = Handler(Looper.getMainLooper())
    private val _state = MutableStateFlow(SpeechToTextState.INITIALIZING)
    val state = _state.asStateFlow()

    private val _recognizedText = MutableSharedFlow<SpeechUpdate>(
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val recognizedText = _recognizedText.asSharedFlow()

    private var applicationContext: Context? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var isInitialized = false
    private var isInForeground = false
    private var isPaused = false
    private var consecutiveRecognitionErrors = 0
    private var idleTimeout: Runnable? = null
    private var restartTask: Runnable? = null

    fun initialize(context: Context) {
        if (isInitialized || _state.value == SpeechToTextState.RELEASED) return

        _state.value = SpeechToTextState.INITIALIZING
        try {
            val appContext = context.applicationContext
            if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
                throw IllegalStateException("Speech recognition is not available on this device.")
            }

            applicationContext = appContext
            isInitialized = true
            _state.value = SpeechToTextState.IDLE
            Log.i(TAG, "Speech recognition initialized.")
        } catch (exception: Exception) {
            _state.value = SpeechToTextState.ERROR
            Log.e(TAG, "Speech recognition initialization failed.", exception)
        }
    }

    fun setAppInForeground(inForeground: Boolean) {
        if (!isInitialized || _state.value == SpeechToTextState.RELEASED) return

        isInForeground = inForeground
        if (inForeground) {
            Log.i(TAG, "App entered foreground; starting speech recognition.")
            startListening()
        } else {
            Log.i(TAG, "App entered background; stopping speech recognition.")
            cancelRestartTask()
            releaseRecognizer()
            _state.value = SpeechToTextState.STOPPED
        }
    }

    fun startListening() {
        // Android recognition is for dev and qa only
        if (SpeechMode.useRobotSdk) return
        if (!isInitialized || _state.value == SpeechToTextState.RELEASED) {
            Log.w(TAG, "Cannot listen: speech recognition is not initialized.")
            return
        }
        if (!isInForeground || isPaused || speechRecognizer != null) {
            Log.d(
                TAG,
                "Listening not started (foreground=$isInForeground, paused=$isPaused, " +
                    "recognizerActive=${speechRecognizer != null})."
            )
            return
        }

        val context = applicationContext ?: run {
            Log.e(TAG, "Cannot listen: application context is missing.")
            return
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            _state.value = SpeechToTextState.STOPPED
            Log.w(TAG, "Cannot listen: RECORD_AUDIO permission has not been granted.")
            return
        }

        try {
            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                throw IllegalStateException("Speech recognition is not available on this device.")
            }

            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(createRecognitionListener(recognizer))

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US.toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(
                    RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS,
                    SILENCE_TIMEOUT_MS.toInt()
                )
                putExtra(
                    RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS,
                    SILENCE_TIMEOUT_MS.toInt()
                )
            }
            _state.value = SpeechToTextState.LISTENING
            recognizer.startListening(intent)
            scheduleSilenceTimeout(recognizer)
            Log.i(TAG, "Speech recognizer started; waiting for speech.")
        } catch (exception: Exception) {
            releaseRecognizer()
            _state.value = SpeechToTextState.ERROR
            Log.e(TAG, "Could not start speech recognition.", exception)
        }
    }

    fun pauseListening() {
        isPaused = true
        cancelRestartTask()
        releaseRecognizer()
        if (_state.value != SpeechToTextState.RELEASED) {
            _state.value = SpeechToTextState.STOPPED
        }
    }

    fun resumeListening() {
        isPaused = false
        if (isInForeground) {
            _state.value = SpeechToTextState.IDLE
            scheduleRestart()
        }
    }

    fun stopListening() {
        isInForeground = false
        cancelRestartTask()
        releaseRecognizer()
        if (_state.value != SpeechToTextState.RELEASED) {
            _state.value = SpeechToTextState.STOPPED
        }
    }

    fun release() {
        stopListening()
        applicationContext = null
        isInitialized = false
        _state.value = SpeechToTextState.RELEASED
    }

    private fun createRecognitionListener(recognizer: SpeechRecognizer) =
        object : RecognitionListener {
            private var lastPartialResult: String? = null

            override fun onReadyForSpeech(params: Bundle?) {
                if (speechRecognizer == recognizer) {
                    Log.i(TAG, "Ready for speech.")
                }
            }

            override fun onBeginningOfSpeech() {
                if (speechRecognizer == recognizer) {
                    Log.i(TAG, "Speech detected.")
                    cancelSilenceTimeout()
                    _recognizedText.tryEmit(SpeechUpdate(isNewUtterance = true))
                }
            }

            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                if (speechRecognizer == recognizer) {
                    Log.i(TAG, "Speech ended; waiting for recognition result.")
                    cancelSilenceTimeout()
                }
            }

            override fun onError(error: Int) {
                if (speechRecognizer != recognizer) return
                Log.w(TAG, "Speech recognition ended: ${recognitionErrorName(error)} ($error).")
                consecutiveRecognitionErrors = (consecutiveRecognitionErrors + 1).coerceAtMost(6)
                val restartDelay = RESTART_DELAY_MS * (1L shl (consecutiveRecognitionErrors - 1))
                enterIdleAndRestart(recognizer, restartDelay)
            }

            override fun onResults(results: Bundle?) {
                if (speechRecognizer != recognizer) return
                consecutiveRecognitionErrors = 0
                val finalResult = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                val text = finalResult?.takeIf { it.isNotEmpty() } ?: lastPartialResult
                if (!text.isNullOrEmpty()) {
                    Log.i(TAG, "Recognized text: $text")
                    _recognizedText.tryEmit(SpeechUpdate(text = text, isFinal = true))
                } else {
                    Log.w(
                        TAG,
                        "Recognition returned no text. Bundle keys: ${results?.keySet()?.joinToString() ?: "null"}"
                    )
                }
                enterIdleAndRestart(recognizer)
            }

            override fun onPartialResults(partialResults: Bundle?) {
                if (speechRecognizer != recognizer) return
                val text = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                if (!text.isNullOrEmpty()) {
                    lastPartialResult = text
                    Log.d(TAG, "Partial recognition: $text")
                    _recognizedText.tryEmit(SpeechUpdate(text = text))
                } else {
                    Log.d(
                        TAG,
                        "Partial recognition had no text. Bundle keys: " +
                            (partialResults?.keySet()?.joinToString() ?: "null")
                    )
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        }

    private fun scheduleSilenceTimeout(recognizer: SpeechRecognizer) {
        cancelSilenceTimeout()
        val timeout = Runnable {
            if (speechRecognizer == recognizer && _state.value == SpeechToTextState.LISTENING) {
                Log.i(TAG, "No speech detected for 10 seconds; returning to idle.")
                enterIdleAndRestart(recognizer)
            }
        }
        idleTimeout = timeout
        mainHandler.postDelayed(timeout, SILENCE_TIMEOUT_MS)
    }

    private fun cancelSilenceTimeout() {
        idleTimeout?.let(mainHandler::removeCallbacks)
        idleTimeout = null
    }

    private fun enterIdleAndRestart(
        recognizer: SpeechRecognizer,
        restartDelayMs: Long = RESTART_DELAY_MS
    ) {
        if (speechRecognizer != recognizer) return
        releaseRecognizer()
        if (_state.value != SpeechToTextState.RELEASED) {
            _state.value = SpeechToTextState.IDLE
            scheduleRestart(restartDelayMs)
        }
    }

    private fun scheduleRestart(delayMs: Long = RESTART_DELAY_MS) {
        cancelRestartTask()
        if (!isInitialized || !isInForeground || isPaused) return

        val task = Runnable {
            restartTask = null
            if (_state.value == SpeechToTextState.IDLE) startListening()
        }
        restartTask = task
        mainHandler.postDelayed(task, delayMs)
    }

    private fun cancelRestartTask() {
        restartTask?.let(mainHandler::removeCallbacks)
        restartTask = null
    }

    private fun recognitionErrorName(error: Int): String =
        when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "audio error"
            SpeechRecognizer.ERROR_CLIENT -> "client error"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "microphone permission error"
            SpeechRecognizer.ERROR_NETWORK -> "network error"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "network timeout"
            SpeechRecognizer.ERROR_NO_MATCH -> "no speech recognized"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "recognizer busy"
            SpeechRecognizer.ERROR_SERVER -> "recognition service error"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "speech timeout"
            else -> "unknown recognition error"
        }

    private fun releaseRecognizer() {
        cancelSilenceTimeout()
        val recognizer = speechRecognizer ?: return
        speechRecognizer = null
        try {
            recognizer.cancel()
            Log.d(TAG, "Speech recognizer cancelled.")
        } catch (exception: Exception) {
            Log.w(TAG, "Could not cancel speech recognition cleanly.", exception)
        }
        try {
            recognizer.destroy()
        } catch (exception: Exception) {
            Log.e(TAG, "Could not release speech recognition.", exception)
        }
    }
}
