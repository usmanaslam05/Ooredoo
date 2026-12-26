package com.ooredoo_robot_app.ui.sdk_demo

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.csjbot.coshandler.core.CsjRobot
import com.csjbot.coshandler.core.Speech
import com.csjbot.coshandler.core.State
import com.csjbot.coshandler.listener.OnConnectListener
import com.csjbot.coshandler.listener.OnGoRotationListener
import com.csjbot.coshandler.listener.OnSpeechErrorListener
import com.csjbot.coshandler.listener.OnSpeechListener
import com.csjbot.coshandler.listener.OnWakeupListener
import com.ooredoo_robot_app.OoredooApp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject

/** Temporary: drives the CSJ SDK demo screen (rotation, wake-up, speech recognition). */
class SdkDemoViewModel : ViewModel() {

    private val robot = CsjRobot.getInstance()

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs = _logs.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening = _isListening.asStateFlow()

    // The SDK calls all listeners on background threads; StateFlow updates are thread safe
    private val connectListener = object : OnConnectListener {
        override fun success() = log("Robot: connected")
        override fun faild() = log("Robot: connection failed")
        override fun timeout() = log("Robot: connection timed out")
        override fun disconnect() = log("Robot: disconnected")
    }

    /** The angle is the direction of the speaker, 0..360 counted to the robot's left. */
    private val wakeupListener = OnWakeupListener { angle ->
        log("Wake-up event: speaker at $angle°, robot is awake")
        val turn = if (angle <= 180) angle else angle - 360
        rotate(turn, "towards the speaker")
    }

    private val speechListener = object : OnSpeechListener {
        override fun speechInfo(json: String, type: Int) = onSpeech(json, type)

        // Raw audio stream, not needed here
        override fun onAudio(audioData: ByteArray?) = Unit
    }

    private val speechErrorListener = OnSpeechErrorListener { error -> log("Speech error: $error") }

    init {
        viewModelScope.launch {
            OoredooApp.authStatus.collect { log("SDK: $it") }
        }
        robot.registerConnectListener(connectListener)
        log(if (robot.state?.isConnect == true) "Robot: connected" else "Robot: not connected")
    }

    fun rotateLeft() = rotate(ROTATION_STEP, "left")

    fun rotateRight() = rotate(-ROTATION_STEP, "right")

    fun toggleListening() {
        if (_isListening.value) stopListening() else startListening()
    }

    private fun startListening() {
        robot.registerWakeupListener(wakeupListener)
        robot.registerSpeechListener(speechListener)
        robot.registerSpeechErrorListener(speechErrorListener)
        log("Listening: wake-up and speech listeners registered")

        robot.speech.setLanguage(LANGUAGE_ENGLISH)
        robot.speech.startSpeechService()
        robot.speech.startIsr()
        _isListening.value = true
        log("Listening: started (English), say \"Hi Obot\"")
    }

    private fun stopListening() {
        robot.speech.stopIsr()
        robot.speech.closeSpeechService()
        unregisterSpeechListeners()
        _isListening.value = false
        log("Listening: stopped, listeners removed")
    }

    private fun onSpeech(json: String, type: Int) {
        val data = runCatching { JSONObject(json) }.getOrNull()
        val text = data?.optString("text").orEmpty()
        if (text.isBlank()) {
            log("Speech result (type $type): $json")
            return
        }

        val isFinal = type != Speech.SPEECH_RECOGNITION_RESULT || data?.optBoolean("isLast", true) == true
        if (!isFinal) {
            log("User is saying: $text")
            return
        }

        log("User said: $text")
        if (KEYWORD.containsMatchIn(text)) {
            // Recognized text has no direction: the turn comes from the wake-up event above
            log("Keyword recognized: \"Hi Obot\", robot is awake")
        } else {
            log("Keyword not found in the recognized text")
        }
    }

    private fun rotate(angle: Int, label: String) {
        if (robot.state.chargeState != State.NOT_CHARGING) {
            log("Rotation skipped: the robot is charging")
            return
        }
        log("Rotation: turning $label ($angle°)")
        robot.action.moveAngle(angle, OnGoRotationListener { code ->
            log("Rotation: robot replied with code $code")
        })
    }

    private fun log(message: String) {
        Log.d(TAG, message)
        val time = SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(Date())
        _logs.update { (it + "$time  $message").takeLast(MAX_LOGS) }
    }

    private fun unregisterSpeechListeners() {
        robot.unRegisterWakeupListener(wakeupListener)
        robot.unRegisterSpeechListener(speechListener)
        robot.registerSpeechErrorListener(null)
    }

    override fun onCleared() {
        if (_isListening.value) stopListening()
        robot.unRegisterConnectListener(connectListener)
    }

    private companion object {
        const val TAG = "SdkDemo"
        const val ROTATION_STEP = 60
        const val LANGUAGE_ENGLISH = "en_us"
        const val MAX_LOGS = 200

        // Recognizers often write "obot" as "o bot" or "robot"
        val KEYWORD = Regex("\\b(hi|hey)\\W+(o[\\s-]?bot|robot)\\b", RegexOption.IGNORE_CASE)
    }
}
