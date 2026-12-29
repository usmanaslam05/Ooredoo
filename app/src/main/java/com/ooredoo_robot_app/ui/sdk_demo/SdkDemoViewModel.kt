package com.ooredoo_robot_app.ui.sdk_demo

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.csjbot.sdk.core.AudioRecordConfig
import com.csjbot.sdk.core.RobotSDK
import com.csjbot.sdk.core.SpeakOptions
import com.ooredoo_robot_app.OoredooApp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** Temporary: drives the Robot SDK V3 demo screen. Create it only after the SDK is ready. */
class SdkDemoViewModel : ViewModel() {

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs = _logs.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening = _isListening.asStateFlow()

    private val _isEmergencyStopped = MutableStateFlow(false)
    val isEmergencyStopped = _isEmergencyStopped.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking = _isSpeaking.asStateFlow()

    /** Recent microphone peaks from 0 to 1, oldest first, for the sound bars. */
    private val _levels = MutableStateFlow(List(LEVEL_BARS) { 0f })
    val levels = _levels.asStateFlow()

    private var speakTimeoutJob: Job? = null
    private var spokeUntil = 0L
    private var lastPartial = ""
    private var rotationJob: Job? = null
    private var listenerJobs = emptyList<Job>()

    init {
        observe("SDK state", { OoredooApp.sdkStatus }) { log("SDK: $it") }
        observe(
            "Connection",
            { RobotSDK.robotState.map { it.connectionConnected }.distinctUntilChanged() }
        ) { log(if (it) "Robot: connected" else "Robot: not connected") }
        observe("Charging", { RobotSDK.robotState.map { it.isCharging }.distinctUntilChanged() }) {
            log(if (it) "Power: charging" else "Power: not charging")
        }
        observe("Emergency stop", { RobotSDK.chassis.emergencyStopStatus().distinctUntilChanged() }) {
            _isEmergencyStopped.value = it.isNotEmpty()
            log(if (it.isEmpty()) "Emergency stop: clear" else "Emergency stop: active $it")
        }
        observe("Health", { RobotSDK.observeHealthEvents(viewModelScope) }) {
            log("Health [${it.severity}] ${it.errorCode}: ${it.message}")
        }
        observe("Voice engine", { RobotSDK.speech.currentEngine().distinctUntilChanged() }) {
            log("Voice engine: $it")
        }
        observe("Voice status", { RobotSDK.speech.onEngineStatus() }) { log("Voice status: $it") }
        observe("Speaking", { RobotSDK.speech.isSpeaking().distinctUntilChanged() }) {
            if (!it && _isSpeaking.value) spokeUntil = System.currentTimeMillis()
            _isSpeaking.value = it
        }
        observe("Speak complete", { RobotSDK.speech.onSpeakComplete() }) { result ->
            _isSpeaking.value = false
            spokeUntil = System.currentTimeMillis()
            log(result.error?.let { "Speak failed: $it" } ?: "Speak: finished (${result.source})")
        }
    }

    fun speak() = speak(GREETING)

    private fun speak(text: String) {
        if (_isSpeaking.value) return
        _isSpeaking.value = true
        log("Speak: \"$text\"")
        // In case the SDK never reports the end, so the button does not stay disabled
        speakTimeoutJob?.cancel()
        speakTimeoutJob = launchSafely {
            delay(SPEAK_TIMEOUT_MS)
            _isSpeaking.value = false
        }
        launchSafely(onError = { _isSpeaking.value = false }) {
            RobotSDK.speech.speak(text, SpeakOptions(language = LANGUAGE_ENGLISH))
                .onSuccess { log("Speak: request accepted") }
                .onFailure {
                    _isSpeaking.value = false
                    log("Speak failed: ${it.message}")
                }
        }
    }

    fun rotateLeft() = rotate(ROTATION_STEP, "left")

    fun rotateRight() = rotate(-ROTATION_STEP, "right")

    /** Only on an explicit tap: a voice or a rotation must never release an emergency stop. */
    fun releaseEmergencyStop() {
        launchSafely {
            RobotSDK.chassis.releaseEmergency()
                .onSuccess { log("Emergency stop: release sent") }
                .onFailure { log("Emergency stop: release failed: ${it.message}") }
        }
    }

    fun toggleListening(recordingDir: String) {
        if (_isListening.value) stopListening() else startListening(recordingDir)
    }

    fun onMicrophoneDenied() = log("Listening: microphone permission denied")

    private fun startListening(recordingDir: String) {
        _isListening.value = true
        listenerJobs = listOf(
            observe("Wake-up", { RobotSDK.asr.onWakeupDetail() }) { detail ->
                log("Wake-up event: \"${detail.keyword}\", speaker at ${detail.angle}°")
                val angle = detail.angle % FULL_TURN
                rotate(if (angle > FULL_TURN / 2) angle - FULL_TURN else angle, "towards the speaker")
            },
            observe("Speech", { RobotSDK.asr.onSpeechResult() }) { result ->
                when {
                    result.error != null -> log("Speech error: ${result.error}")
                    !result.isFinal -> {
                        log("User is saying: ${result.text}")
                        lastPartial = if (_isSpeaking.value) "" else result.text
                    }
                    else -> {
                        // The words can arrive only as partial results, with "？" alone as the final one
                        val said = "$lastPartial ${result.text}".trim()
                        lastPartial = ""
                        if (said.isNotEmpty()) onUserSaid(said)
                    }
                }
            },
            observe("Speech engine", { RobotSDK.asr.onEngineStatus() }) { log("Speech engine: $it") },
            observeMicrophoneLevel()
        )
        log("Listening: wake-up and speech listeners registered")

        launchSafely(onError = ::stopListening) {
            startMicrophone(recordingDir)
            log("Listening: backend ${RobotSDK.asr.currentBackend()}")
            RobotSDK.asr.setLanguage(LANGUAGE_ENGLISH)
                .onSuccess { log("Listening: language set to $LANGUAGE_ENGLISH") }
                .onFailure { log("Listening: could not set language: ${it.message}") }
            // With wake-up on, no audio arrives until the wake word is heard (see speech_config.json)
            RobotSDK.asr.setWakeupEnabled(false)
                .onSuccess { log("Listening: wake-up disabled, audio streams directly") }
                .onFailure { log("Listening: could not disable wake-up: ${it.message}") }
            RobotSDK.asr.startListening()
                .onSuccess { log("Listening: started, say \"Hi Obot\"") }
                .onFailure {
                    log("Listening: failed to start: ${it.message}")
                    stopListening()
                }
        }
    }

    private fun stopListening() {
        listenerJobs.forEach { it.cancel() }
        listenerJobs = emptyList()
        _isListening.value = false
        lastPartial = ""
        _levels.value = List(LEVEL_BARS) { 0f }
        launchSafely {
            RobotSDK.asr.stopListening()
                .onSuccess { log("Listening: stopped, listeners removed") }
                .onFailure { log("Listening: failed to stop: ${it.message}") }
            stopMicrophone()
        }
    }

    /** Turns the microphone on through the SDK and saves what it hears as WAV files. */
    private suspend fun startMicrophone(recordingDir: String) {
        try {
            val devices = RobotSDK.audioCapture.availableDevices().joinToString { "${it.name} (${it.type})" }
            log("Microphone: available $devices")
            log("Microphone: using ${RobotSDK.audioCapture.currentDevice().name}")
        } catch (e: Exception) {
            logCrash("Microphone devices", e)
        }
        RobotSDK.audioCapture.startCapture()
            .onSuccess { log("Microphone: capture started") }
            .onFailure { log("Microphone: capture failed: ${it.message}") }
        RobotSDK.audioCapture.startRecordToFile(AudioRecordConfig(outputDir = recordingDir))
            .onSuccess { log("Microphone: recording to $it") }
            .onFailure { log("Microphone: recording failed: ${it.message}") }
    }

    private suspend fun stopMicrophone() {
        RobotSDK.audioCapture.stopRecordToFile()
            .onFailure { log("Microphone: could not stop recording: ${it.message}") }
        RobotSDK.audioCapture.stopCapture()
            .onSuccess { log("Microphone: capture stopped") }
            .onFailure { log("Microphone: could not stop capture: ${it.message}") }
    }

    /** Logs the loudest sample about once a second: 0% while speaking means a silent microphone. */
    private fun observeMicrophoneLevel(): Job {
        var peak = 0
        var barPeak = 0
        var reportedAt = 0L
        var barAt = 0L
        return observe("Microphone", { RobotSDK.audioCapture.audioStream() }) { pcm ->
            // 16-bit little-endian PCM
            for (i in 0 until pcm.size - 1 step 2) {
                val sample = (pcm[i].toInt() and 0xFF) or (pcm[i + 1].toInt() shl 8)
                peak = maxOf(peak, abs(sample))
                barPeak = maxOf(barPeak, abs(sample))
            }
            val now = System.currentTimeMillis()
            if (now - barAt >= BAR_INTERVAL_MS) {
                val level = (barPeak.toFloat() / Short.MAX_VALUE).coerceAtMost(1f)
                _levels.update { it.drop(1) + level }
                barPeak = 0
                barAt = now
            }
            if (now - reportedAt >= LEVEL_INTERVAL_MS) {
                log("Microphone: level ${peak * 100 / Short.MAX_VALUE}%")
                peak = 0
                reportedAt = now
            }
        }
    }

    private fun onUserSaid(text: String) {
        if (_isSpeaking.value) {
            log("Ignored while the robot is speaking: $text")
            return
        }
        // The microphone hears the robot too, and results can arrive after it stops talking
        if (System.currentTimeMillis() - spokeUntil < ECHO_GUARD_MS) {
            log("Ignored just after the robot spoke: $text")
            return
        }
        log("User said: $text")
        // Chinese characters stuck to a word ("好how are you") would hide where the word starts
        val words = text.replace(CHINESE, " ")
        val replies = PHRASES.filter { (heard, _) -> heard.containsMatchIn(words) }.map { it.second }
        if (replies.isEmpty()) {
            log("No known phrase in the recognized text")
        } else {
            speak(replies.joinToString(" "))
        }
    }

    /**
     * Turns by watching the heading, because the vendor reports that rotateBy/rotateTo are not
     * verified in 0.9.102.beta.2. Positive degrees turn left.
     */
    private fun rotate(degrees: Int, label: String) {
        if (rotationJob?.isActive == true) {
            log("Rotation skipped: already turning")
            return
        }
        if (degrees == 0) return

        rotationJob = launchSafely {
            try {
                val state = RobotSDK.robotState.value
                if (state.isCharging) {
                    log("Rotation skipped: the robot is charging")
                    return@launchSafely
                }
                if (_isEmergencyStopped.value) {
                    log("Rotation skipped: emergency stop is active")
                    return@launchSafely
                }
                RobotSDK.navigation.cancel()
                    .onFailure { log("Rotation: could not cancel navigation: ${it.message}") }
                delay(SETTLE_MS)
                turn(degrees, label)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                logCrash("Rotation", e)
            }
        }
    }

    private suspend fun turn(degrees: Int, label: String) {
        var heading = currentHeading()
        if (heading == null) {
            log("Rotation skipped: no heading from the robot")
            return
        }
        log("Rotation: turning $label ($degrees°)")

        val speed = if (degrees > 0) TURN_SPEED else -TURN_SPEED
        var turned = 0.0
        var elapsed = 0L
        try {
            while (abs(turned) < abs(degrees) && elapsed < MAX_TURN_MS) {
                val result = RobotSDK.chassis.setSpeed(0f, speed)
                if (result.isFailure) {
                    log("Rotation failed: ${result.exceptionOrNull()?.message}")
                    break
                }
                delay(STEP_MS)
                elapsed += STEP_MS
                val next = currentHeading() ?: break
                // Shortest difference, so crossing ±180° does not count as a full turn
                turned += Math.toDegrees(Math.IEEEremainder(next - heading!!, 2 * PI))
                heading = next
                if (elapsed >= NO_MOVEMENT_MS && abs(turned) < MIN_MOVEMENT_DEGREES) {
                    log("Rotation: the heading is not changing, stopping")
                    break
                }
            }
        } finally {
            // Also runs when the screen closes mid-turn
            withContext(NonCancellable) {
                RobotSDK.chassis.setSpeed(0f, 0f)
                    .onFailure { log("Rotation: STOP FAILED: ${it.message}") }
            }
            log("Rotation: stopped after ${turned.roundToInt()}°")
        }
    }

    private suspend fun currentHeading(): Double? =
        withTimeoutOrNull(HEADING_TIMEOUT_MS) { RobotSDK.chassis.currentPose().first().theta }

    private fun <T> observe(name: String, flow: () -> Flow<T>, onEach: (T) -> Unit): Job =
        launchSafely {
            try {
                flow()
                    .catch { logCrash("$name listener", it) }
                    .collect {
                        // One bad event must not end the listener
                        try {
                            onEach(it)
                        } catch (e: Exception) {
                            logCrash("$name event", e)
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                logCrash("$name listener", e)
            }
        }

    private fun launchSafely(onError: () -> Unit = {}, block: suspend () -> Unit): Job =
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                logCrash("Demo screen", e)
                onError()
            }
        }

    private fun logCrash(source: String, e: Throwable) {
        Log.e(TAG, "$source crashed", e)
        log("$source error: ${e.javaClass.simpleName}: ${e.message}")
    }

    private fun log(message: String) {
        Log.d(TAG, message)
        val time = SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(Date())
        _logs.update { (it + "$time  $message").takeLast(MAX_LOGS) }
    }

    private companion object {
        const val TAG = "SdkDemo"
        const val ROTATION_STEP = 60
        const val LEVEL_INTERVAL_MS = 1_000L
        const val BAR_INTERVAL_MS = 100L
        const val LEVEL_BARS = 48
        const val SPEAK_TIMEOUT_MS = 30_000L
        const val GREETING = "Hello, I am the Ooredoo robot."
        const val FULL_TURN = 360
        const val LANGUAGE_ENGLISH = "en-US"
        const val MAX_LOGS = 200

        const val TURN_SPEED = 0.5f
        const val SETTLE_MS = 300L
        const val STEP_MS = 100L
        const val MAX_TURN_MS = 6_000L
        const val NO_MOVEMENT_MS = 2_500L
        const val MIN_MOVEMENT_DEGREES = 3.0
        const val HEADING_TIMEOUT_MS = 2_000L

        const val ECHO_GUARD_MS = 2_000L

        val CHINESE = Regex("[\\u3000-\\u303F\\u4E00-\\u9FFF\\uFF00-\\uFFEF]")

        // What the robot hears, paired with what it says back. Recognizers often misspell "Obot".
        val PHRASES = listOf(
            Regex(
                "\\b(hi|hey|hello)\\W+(o[\\s-]?bot|oh[\\s-]?bot|ubot|abot|abort|hobot|robot)\\b",
                RegexOption.IGNORE_CASE
            ) to "Hi Obot.",
            Regex(
                "\\bhow(\\s+are|['’]re|\\s+r)\\s+(you|ya|u)\\b|\\bhow\\s+you\\s+doing\\b",
                RegexOption.IGNORE_CASE
            ) to "How are you?"
        )
    }
}
