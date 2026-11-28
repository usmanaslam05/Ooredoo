package com.ooredoo_robot_app.utils

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale
import java.util.UUID

object TextToSpeechUtils {
    private data class SpeechRequest(
        val text: String,
        val onComplete: () -> Unit,
        val onError: (String) -> Unit
    )

    private const val TAG = "TextToSpeechUtils"
    private const val INITIALIZATION_ERROR = "Speech engine initialization failed."
    private const val SPEECH_ERROR = "The welcome message could not be spoken."

    private val mainHandler = Handler(Looper.getMainLooper())
    private val callbacks = mutableMapOf<String, SpeechRequest>()
    private var textToSpeech: TextToSpeech? = null
    private var isReady = false
    private var initializationError: String? = null
    private var pendingRequest: SpeechRequest? = null

    fun initialize(context: Context) {
        if (textToSpeech != null || initializationError != null) return

        try {
            textToSpeech = TextToSpeech(context.applicationContext) { status ->
                try {
                    onInitialized(status)
                } catch (exception: Exception) {
                    failInitialization(INITIALIZATION_ERROR, exception)
                }
            }
            textToSpeech?.setOnUtteranceProgressListener(
                object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        if (utteranceId != null) {
                            dispatchToMain {
                                callbacks.remove(utteranceId)?.let { request ->
                                    invokeCallback("speech completion") {
                                        request.onComplete()
                                    }
                                }
                            }
                        }
                    }

                    override fun onError(utteranceId: String?) {
                        if (utteranceId != null) {
                            dispatchToMain {
                                callbacks.remove(utteranceId)?.let { request ->
                                    notifyError(request, SPEECH_ERROR)
                                }
                            }
                        }
                    }

                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                        if (utteranceId != null) {
                            dispatchToMain { callbacks.remove(utteranceId) }
                        }
                    }
                }
            )
        } catch (exception: Exception) {
            failInitialization(INITIALIZATION_ERROR, exception)
        }
    }

    fun speak(
        text: String,
        onComplete: () -> Unit,
        onError: (String) -> Unit
    ) {
        val request = SpeechRequest(text, onComplete, onError)
        val error = initializationError
        if (error != null) {
            notifyError(request, error)
        } else if (isReady) {
            speakNow(request)
        } else {
            pendingRequest = request
        }
    }

    private fun onInitialized(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            failInitialization(INITIALIZATION_ERROR)
            return
        }

        val engine = textToSpeech ?: run {
            failInitialization(INITIALIZATION_ERROR)
            return
        }
        if (engine.setLanguage(Locale.US) < TextToSpeech.LANG_AVAILABLE) {
            failInitialization("English speech is not available on this device.")
            return
        }

        isReady = true
        pendingRequest?.let { request ->
            pendingRequest = null
            speakNow(request)
        }
    }

    private fun failInitialization(message: String, exception: Exception? = null) {
        initializationError = message
        if (exception == null) {
            Log.e(TAG, message)
        } else {
            Log.e(TAG, message, exception)
        }
        pendingRequest?.let { request ->
            pendingRequest = null
            notifyError(request, message)
        }
    }

    private fun speakNow(request: SpeechRequest) {
        val engine = textToSpeech
        if (engine == null) {
            notifyError(request, INITIALIZATION_ERROR)
            return
        }

        val utteranceId = UUID.randomUUID().toString()
        callbacks[utteranceId] = request
        try {
            if (engine.speak(
                    request.text,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    utteranceId
                ) == TextToSpeech.ERROR
            ) {
                callbacks.remove(utteranceId)
                notifyError(request, "The welcome message could not be started.")
            }
        } catch (exception: Exception) {
            callbacks.remove(utteranceId)
            Log.e(TAG, SPEECH_ERROR, exception)
            notifyError(request, SPEECH_ERROR)
        }
    }

    private fun dispatchToMain(action: () -> Unit) {
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                action()
            } else {
                mainHandler.post(action)
            }
        } catch (exception: Exception) {
            Log.e(TAG, "Unable to dispatch a speech callback.", exception)
        }
    }

    private fun notifyError(request: SpeechRequest, message: String) {
        invokeCallback("speech error") { request.onError(message) }
    }

    private fun invokeCallback(callbackName: String, callback: () -> Unit) {
        try {
            callback()
        } catch (exception: Exception) {
            Log.e(TAG, "Unable to invoke $callbackName callback.", exception)
        }
    }
}
