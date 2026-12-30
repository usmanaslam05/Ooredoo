package com.ooredoo_robot_app.ui.idle

import com.ooredoo_robot_app.logging.AppLog
import com.ooredoo_robot_app.utils.WakePhrase
import kotlin.math.abs
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.csjbot.sdk.core.RobotSDK
import com.csjbot.sdk.core.SpeakOptions
import com.ooredoo_robot_app.OoredooApp
import com.ooredoo_robot_app.SdkState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Listens for "Hi Obot" on the Idle screen with the Robot SDK, and speaks the temporary greeting
 * on Home. Activity-scoped, so both screens share one instance.
 */
@HiltViewModel
class IdleVoiceViewModel @Inject constructor() : ViewModel() {

    private val _wakePhraseHeard = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val wakePhraseHeard = _wakePhraseHeard.asSharedFlow()

    private val microphone = Mutex()
    private var isMicrophoneInUse = false
    private var listenJob: Job? = null
    private var isGreetingPending = false

    fun startListening() {
        if (listenJob?.isActive == true) return
        listenJob = viewModelScope.launch {
            safely("Listening") {
                OoredooApp.sdkState.first { it == SdkState.Ready }
                launch { safely("Speech results") { collectSpeech() } }
                launch { safely("Microphone level") { logMicrophoneLevel() } }
                microphone.withLock { startMicrophone() }
            }
        }
    }

    /** Returns once the microphone is free for the next screen. */
    suspend fun releaseMicrophone() {
        listenJob?.cancel()
        listenJob = null
        microphone.withLock {
            if (!isMicrophoneInUse) return
            safely("Release microphone") {
                RobotSDK.asr.stopListening()
                    .onFailure { AppLog.e(TAG, "Could not stop listening", it) }
                RobotSDK.audioCapture.stopCapture()
                    .onFailure { AppLog.e(TAG, "Could not stop capture", it) }
                isMicrophoneInUse = false
            }
        }
    }

    fun stopListening() {
        viewModelScope.launch { releaseMicrophone() }
    }

    fun requestGreeting() {
        isGreetingPending = true
    }

    /** The temporary greeting to speak once after leaving Idle, until the AI agent can be reached. */
    fun takePendingGreeting(): String? {
        if (!isGreetingPending) return null
        isGreetingPending = false
        AppLog.d(TAG, "Greeting: $GREETING")
        return GREETING
    }

    fun speakWithRobot(text: String) {
        viewModelScope.launch {
            safely("Speak") {
                OoredooApp.sdkState.first { it == SdkState.Ready }
                RobotSDK.speech.speak(text, SpeakOptions(language = LANGUAGE_ENGLISH))
                    .onFailure { AppLog.e(TAG, "Could not speak", it) }
            }
        }
    }

    private suspend fun startMicrophone() {
        isMicrophoneInUse = true
        RobotSDK.audioCapture.startCapture()
            .onFailure { AppLog.e(TAG, "Could not start capture", it) }
        RobotSDK.asr.setLanguage(LANGUAGE_ENGLISH)
            .onFailure { AppLog.e(TAG, "Could not set the language", it) }
        // With wake-up on, no audio arrives until the SDK wake word is heard (see speech_config.json)
        RobotSDK.asr.setWakeupEnabled(false)
            .onFailure { AppLog.e(TAG, "Could not disable wake-up", it) }
        RobotSDK.asr.startListening()
            .onSuccess { AppLog.d(TAG, "Listening for \"Hi Obot\"") }
            .onFailure { AppLog.e(TAG, "Could not start listening", it) }
    }

    private suspend fun collectSpeech() {
        var lastPartial = ""
        RobotSDK.asr.onSpeechResult()
            .catch { AppLog.e(TAG, "Speech listener failed", it) }
            .collect { result ->
                if (result.error != null) {
                    AppLog.e(TAG, "Speech error: ${result.error}")
                } else if (!result.isFinal) {
                    lastPartial = result.text
                } else {
                    // The words can arrive only as partial results, with "？" alone as the final one
                    val said = "$lastPartial ${result.text}".trim()
                    lastPartial = ""
                    AppLog.d(TAG, "User said: $said")
                    if (WakePhrase.matches(said)) {
                        AppLog.d(TAG, "\"Hi Obot\" recognized")
                        _wakePhraseHeard.tryEmit(Unit)
                    }
                }
            }
    }

    /** Every few seconds: 0% while someone is speaking means a silent microphone. */
    private suspend fun logMicrophoneLevel() {
        var peak = 0
        var reportedAt = 0L
        RobotSDK.audioCapture.audioStream().collect { pcm ->
            // 16-bit little-endian PCM
            for (i in 0 until pcm.size - 1 step 2) {
                val sample = (pcm[i].toInt() and 0xFF) or (pcm[i + 1].toInt() shl 8)
                peak = maxOf(peak, abs(sample))
            }
            val now = System.currentTimeMillis()
            if (now - reportedAt >= LEVEL_INTERVAL_MS) {
                AppLog.d(TAG, "Microphone level ${peak * 100 / Short.MAX_VALUE}%")
                peak = 0
                reportedAt = now
            }
        }
    }

    /** A failing SDK call is logged and must not close the application. */
    private inline fun safely(name: String, block: () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            AppLog.e(TAG, "$name crashed", e)
        }
    }

    private companion object {
        const val TAG = "IdleVoice"
        const val LANGUAGE_ENGLISH = "en-US"
        const val LEVEL_INTERVAL_MS = 3_000L
        const val GREETING = "Hello! Welcome to Ooredoo. How can I help you?"
    }
}
