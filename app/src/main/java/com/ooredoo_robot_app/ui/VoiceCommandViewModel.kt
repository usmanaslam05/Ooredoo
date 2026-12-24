package com.ooredoo_robot_app.ui

//import android.content.Intent
//import android.os.Bundle
//import android.speech.RecognitionListener
//import android.speech.RecognizerIntent
//import android.speech.SpeechRecognizer
//import com.csjbot.sdk.core.RobotSDK
//import com.csjbot.coshandler.core.CsjRobot
//import com.csjbot.coshandler.listener.OnAuthenticationListener
//import com.csjbot.coshandler.core.CsjRobot
//import com.csjbot.coshandler.listener.OnAuthenticationListener
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Base64
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewModelScope
import com.csjbot.coshandler.core.CsjRobot
import com.csjbot.coshandler.core.Speech
import com.csjbot.coshandler.listener.OnConnectListener
import com.csjbot.coshandler.listener.OnGoRotationListener
import com.csjbot.coshandler.listener.OnSpeechListener
import com.csjbot.coshandler.listener.OnWakeupListener
import com.csjbot.coshandler.log.Csjlogger
import com.csjbot.coshandler.tts.ISpeechSpeak
import com.csjbot.coshandler.tts.SpeechFactory
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.base.BaseViewModel
import com.ooredoo_robot_app.data.remote.http.mapper.plans.planOfferFromJson
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanOffer
import com.ooredoo_robot_app.domain.remote.http.usecase.GetVoiceCommandDestinationUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.VoiceCommandDestination
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.WebSocketMessage
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.ConnectUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.DisconnectUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.ObserveConnectionStateUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.ObserveMessagesUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.SendAudioUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.SendAudioUseCase.Params
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.SendMessageUseCase
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result
import com.ooredoo_robot_app.ui.components.ChatMessage
import com.ooredoo_robot_app.utils.LanguageManager
import com.ooredoo_robot_app.utils.OoredooAppConstants.ACTION
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_ASSIST
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_AUDIO_DELTA
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_DISMISS
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_ERROR
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_FEEDBACK
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_INACTIVITY
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_INTERRUPT
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_LANGUAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_LOG_ONLY
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_PHRASE
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_SESSION
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_SHOW_PLANS
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_STATE
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_TRANSCRIPT
import com.ooredoo_robot_app.utils.OoredooAppConstants.ALL_SERVICES
import com.ooredoo_robot_app.utils.OoredooAppConstants.CHANGE_LANGUAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.CONFIRM_END
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_ACTION
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_ASK_QUESTION
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_I_DONT_KNOW
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_NAVIGATE
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_REPEATED_SPEECH
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_SENDING_MESSAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_SERVER_MESSAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_SERVER_STATUS
import com.ooredoo_robot_app.utils.OoredooAppConstants.HOME
import com.ooredoo_robot_app.utils.OoredooAppConstants.LANGUAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.PLAN
import com.ooredoo_robot_app.utils.OoredooAppConstants.PLANS
import com.ooredoo_robot_app.utils.OoredooAppConstants.PLAN_PRODUCT_DATA
import com.ooredoo_robot_app.utils.OoredooAppConstants.SCREEN
import com.ooredoo_robot_app.utils.OoredooAppConstants.SEND_AUDIO
import com.ooredoo_robot_app.utils.OoredooAppConstants.SEND_BUTTON_PRESS
import com.ooredoo_robot_app.utils.OoredooAppConstants.SEND_CHAT_MESSAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.SILENCE_DETECTED
import com.ooredoo_robot_app.utils.OoredooAppConstants.STATUS
import com.ooredoo_robot_app.utils.OoredooAppConstants.STATUS_FAILED
import com.ooredoo_robot_app.utils.OoredooAppConstants.STATUS_OK
import com.ooredoo_robot_app.utils.RobotFlowLogger
import com.ooredoo_robot_app.utils.RobotSession
import com.ooredoo_robot_app.utils.extensions.toPcmByteArray
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONException
import org.json.JSONObject
import java.util.Locale
import javax.inject.Inject
import kotlin.math.sqrt

@HiltViewModel
class VoiceCommandViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    private val getVoiceCommandDestination: GetVoiceCommandDestinationUseCase,
    private val connectUseCase: ConnectUseCase,
    private val disconnectUseCase: DisconnectUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val sendAudioUseCase: SendAudioUseCase,
    private val observeConnectionStateUseCase: ObserveConnectionStateUseCase,
    private val observeMessagesUseCase: ObserveMessagesUseCase
) : BaseViewModel<BaseUiState>() {

    // =====================================================================
    // State exposed to the screens
    // =====================================================================

    override fun createInitialState() = BaseUiState.Idle
    private val _destinationChannel = Channel<VoiceCommandDestination>(Channel.BUFFERED)
    val destinations = _destinationChannel.receiveAsFlow()

    /* I_DONT_KNOW: the server could not answer. The text is the visitor's question, null = no fallback card. */
    private val _fallbackQuestion = MutableStateFlow<String?>(null)
    val fallbackQuestion = _fallbackQuestion.asStateFlow()

    /* EVENT_REPEATED_SPEECH: the server could not recognise the speech again and again (same card slot, other content). */
    private val _isRepeatedSpeech = MutableStateFlow(false)
    val isRepeatedSpeech = _isRepeatedSpeech.asStateFlow()

    /* EVENT_REPEATED_SPEECH: the server could not recognise the speech again and again (same card slot, other content). */
    private val _isSilenceDetected = MutableStateFlow(false)
    val isSilenceDetected = _isSilenceDetected.asStateFlow()

    /* ui.feedback open: the rating form follows the end of the session */
    private val _isFeedbackOpen = MutableStateFlow(false)
    val isFeedbackOpen = _isFeedbackOpen.asStateFlow()
    private var sessionId = ""

    private val _isSessionEndDetected = MutableStateFlow("")
    val isSessionEndDetected = _isSessionEndDetected.asStateFlow()

    fun dismissSilence() {
        _isSilenceDetected.value = false
    }

    fun dismissEndSession() {
        _isSessionEndDetected.value = ""
    }

    /* ASK_QUESTION: the server asks the visitor a question, shown in a bottom sheet. The text is the question, null = no sheet. */
    private val _askedQuestion = MutableStateFlow<String?>(null)
    val askedQuestion = _askedQuestion.asStateFlow()

    fun dismissQuestion() {
        _askedQuestion.value = null
    }

    fun dismissFallback() {
        _fallbackQuestion.value = null
        _isRepeatedSpeech.value = false
    }

    /* Audio listening state (microphone service, see "Audio listening service" below) */

    /** True while the microphone service is running. Shared by every screen so the footer stays in sync. */
    private val _isListening = MutableStateFlow(false)
    val isListening = _isListening.asStateFlow()

    /* Web socket, shared by every screen through this activity-scoped ViewModel. */

    private val _connectionState =
        MutableStateFlow<WebSocketConnectionState>(WebSocketConnectionState.Disconnected)

    /** Live web socket connection state, also reflects drops after connecting. */
    val connectionState: StateFlow<WebSocketConnectionState> = _connectionState.asStateFlow()

    /** Voice failures the screen shows to the user (connect failed, microphone could not start). */
    /* PLAN_PRODUCT_DATA: offers to append to the plans on the Services screen */
    private val _planOffers = MutableSharedFlow<List<PlanOffer>>(extraBufferCapacity = 8)
    val planOffers: SharedFlow<List<PlanOffer>> = _planOffers.asSharedFlow()

    /* The robot's voice (response.audio.delta) */
    private val agentPlayer = AgentAudioPlayer()
    /* Last thing the visitor said or typed: shown on the fallback card */
    private var lastUserText = ""

    private val _voiceError = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val voiceError: SharedFlow<String> = _voiceError.asSharedFlow()
    private var connectJob: Job? = null

    private val _uiState = MutableStateFlow<BaseUiState>(BaseUiState.Idle)

    /** Outcome of the last connect/disconnect/send action, for button feedback. */
//    val uiState: StateFlow<BaseUiState> = _uiState.asStateFlow()


    private val _latestMessage = MutableStateFlow<WebSocketMessage?>(null)

    /** Most recent message received from the server, null until one arrives. */
    val latestMessage: StateFlow<WebSocketMessage?> = _latestMessage.asStateFlow()


    /** The last conversation, kept after the chat is cleared on disconnect. */
    var lastTranscript: String = ""
        private set

    private var _isFromIdleScreen = MutableStateFlow<Boolean>(false)

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages = _chatMessages

    private var messagesJob: Job? = null


    // =====================================================================
    // Text to speech state
    // =====================================================================

    /* Text to speech */

    var isTtsInit = false
    private var pendingMessage: String? = null

    private lateinit var textToSpeech: TextToSpeech


    // =====================================================================
    // Audio listening state (microphone service)
    // =====================================================================

    private var audioRecord: AudioRecord? = null
    private var listeningOwner: Any? = null

    /** Status the server last sent (SERVER_STATUS), Ready when none / after a disconnect. */
    private val _serverStatus = MutableStateFlow(BotStatus.Ready)

    /** True while the microphone hears a voice, stays on shortly after the voice stops. */
    private val _isVoiceDetected = MutableStateFlow(false)

    /**
     * What the chat screen shows: Listening while a voice is heard, otherwise the status the server
     * sent (Ready, Thinking, Speaking ...).
     */
    val botStatus = combine(_isVoiceDetected, _serverStatus) { voice, server ->
        if (voice) BotStatus.Listening else server
    }.stateIn(viewModelScope, SharingStarted.Eagerly, BotStatus.Ready)

    /** Microphone loudness from 0 (silence) to 1 (loud), drives the footer waveform. */
    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel = _audioLevel.asStateFlow()
    private var listeningJob: Job? = null

    private val sampleRate = 24_000 // the agent expects PCM16, 24 kHz, mono
    private val bufferSize = 2048
    private val voiceThreshold = 900.0

    // =====================================================================
    // Speech Recognition Work
    // =====================================================================

    private var speechRecognizer: SpeechRecognizer? = null

    private val _recognizedText = MutableStateFlow("")
    val recognizedText = _recognizedText.asStateFlow()

    private val _isRecognizing = MutableStateFlow(false)
    val isRecognizing = _isRecognizing.asStateFlow()
    private var isIdleSpeechRecognitionActive = false
    private var idleRecognitionRestartJob: Job? = null

    private var onSpeechCompleted: (() -> Unit)? = null


    // =====================================================================
    // Init
    // =====================================================================

    init {
        initTts()
        observeConnectionState()
        initSpeechRecognizer()
        // the visitor changed the language in the app: tell the agent (screen.language)
        LanguageManager.onLanguageChanged = ::sendScreenLanguage
    }

    /** screen.language: the screen's own language button, so the agent follows the screen. */
    private fun sendScreenLanguage(language: String) {
        if (_connectionState.value !is WebSocketConnectionState.Connected) return
        viewModelScope.launch {
            sendMessageUseCase(
                SendMessageUseCase.Params(
                    WebSocketMessage(
                        event = "screen.language",
                        payload = JSONObject().put("language", language).toString()
                    )
                )
            )
        }
    }

//    init {
//        observeConnectionState()
//    }

    // =====================================================================
    // Speech Recognition Work
    // =====================================================================

    private fun initSpeechRecognizer() {

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            Log.e(TAG, "Speech recognition is unavailable")
            return
        }

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)

        speechRecognizer?.setRecognitionListener(
            object : RecognitionListener {

                override fun onReadyForSpeech(params: Bundle?) {
                    _isRecognizing.value = true
                    Log.d(TAG, "Ready for speech")
                }

                override fun onBeginningOfSpeech() {
                    Log.d(TAG, "Speech started")
                }

                override fun onEndOfSpeech() {
                    _isRecognizing.value = false
                    Log.d(TAG, "Speech ended")
                }

                override fun onResults(results: Bundle?) {

                    val text = results
                        ?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )
                        ?.firstOrNull()
                        .orEmpty()

                    _recognizedText.value = text

                    Log.d(TAG, "Recognized text: $text")

                    _isRecognizing.value = false
                    scheduleIdleRecognitionRestart()
                }

                override fun onError(error: Int) {
                    _isRecognizing.value = false
                    Log.e(TAG, "Speech recognition error: $error")
                    if (error != SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                        scheduleIdleRecognitionRestart()
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val text = partialResults
                        ?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )
                        ?.firstOrNull()
                        .orEmpty()

                    Log.d(TAG, "Partial text: $text")
                }

                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            }
        )
    }

    fun startSpeechRecognition() {
        startSpeechRecognition(Locale.US.toLanguageTag())
    }

    private fun startSpeechRecognition(languageTag: String) {
        if (_isRecognizing.value) return

        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            _voiceError.tryEmit(
                context.getString(R.string.voice_mic_permission)
            )
            return
        }

        if (speechRecognizer == null) {
            initSpeechRecognizer()
        }
        val recognizer = speechRecognizer ?: run {
            Log.e(TAG, "Cannot start speech recognition: recognizer is unavailable")
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                languageTag
            )

            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }

        try {
            _recognizedText.value = ""
            _isRecognizing.value = true
            recognizer.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Could not start speech recognition", e)
            _isRecognizing.value = false
            scheduleIdleRecognitionRestart()
        }
    }

    fun startIdleSpeechRecognition() {
        isIdleSpeechRecognitionActive = true
        startSpeechRecognition(Locale.US.toLanguageTag())
    }

    fun stopIdleSpeechRecognition() {
        isIdleSpeechRecognitionActive = false
        idleRecognitionRestartJob?.cancel()
        idleRecognitionRestartJob = null
        cancelSpeechRecognition()
    }

    private fun scheduleIdleRecognitionRestart() {
        if (!isIdleSpeechRecognitionActive) return

        idleRecognitionRestartJob?.cancel()
        idleRecognitionRestartJob = viewModelScope.launch {
            delay(IDLE_RECOGNITION_RESTART_DELAY_MS)
            if (isIdleSpeechRecognitionActive) {
                startSpeechRecognition(Locale.US.toLanguageTag())
            }
        }
    }

    fun stopSpeechRecognition() {
        isIdleSpeechRecognitionActive = false
        idleRecognitionRestartJob?.cancel()
        idleRecognitionRestartJob = null
        speechRecognizer?.stopListening()
        _isRecognizing.value = false
    }

    fun cancelSpeechRecognition() {
        isIdleSpeechRecognitionActive = false
        idleRecognitionRestartJob?.cancel()
        idleRecognitionRestartJob = null
        speechRecognizer?.cancel()
        _isRecognizing.value = false
        _recognizedText.value = ""
    }


    // =====================================================================
    // Robot SDK Methods Starts
    // =====================================================================

    @Volatile
    private var isRobotListening = false
    @Volatile
    private var isRobotSpeechStarted = false
    @Volatile
    private var hasLoggedRobotAudio = false
    private var robotInstance: CsjRobot? = null
    private var robotConnectListener: OnConnectListener? = null
    private var robotSpeechListener: OnSpeechListener? = null
    private var robotWakeupListener: OnWakeupListener? = null
    var speechSpeak: ISpeechSpeak? = null

    @Synchronized
    fun startRobotListening() {
        if (isRobotListening) {
            RobotFlowLogger.log(context, "Ignoring duplicate robot-listening start request.")
            return
        }

        /* Implementation for waking up the robot starts */
        RobotFlowLogger.log(context, "Initializing robot connection.")
        val robot = try {
            obtainRobot()
        } catch (exception: RuntimeException) {
            RobotFlowLogger.log(context, "Robot SDK initialization failed.", exception)
            throw exception
        }
        robotInstance = robot
        RobotFlowLogger.log(context, "Robot SDK initialized.")

        speechSpeak = try {
            SpeechFactory.createSpeech(context, SpeechFactory.SpeechType.GOOGLE)
        } catch (exception: RuntimeException) {
            robotInstance = null
            RobotFlowLogger.log(context, "Robot speech output initialization failed.", exception)
            throw exception
        }
        isRobotListening = true

        val wakeupListener = OnWakeupListener { angle ->
            RobotFlowLogger.log(context, "Wake event detected; CAE angle=$angle.")
            rotateTowardsVisitor(angle)
        }
        robotWakeupListener = wakeupListener
        robot.registerWakeupListener(wakeupListener)

        val speechListener = object : OnSpeechListener {
            override fun speechInfo(s: String, i: Int) {
                Csjlogger.debug("speechInfo: type = $i")
                RobotFlowLogger.log(context, "Speech event received; type=$i.")

                when (i) {
                    Speech.SPEECH_RECOGNITION_RESULT -> {
                        try {
                            val json = JSONObject(s)
                            val text = json.getString("text")
                            val isLast = json.getBoolean("isLast")

                            if (isLast) {
                                RobotFlowLogger.log(
                                    context,
                                    "Final speech result received; character count=${text.length}."
                                )
                            }
                        } catch (e: JSONException) {
                            Log.e("Robot", "Speech parsing failed", e)
                            RobotFlowLogger.log(context, "Speech result parsing failed.", e)
                        }
                    }

                    Speech.SPEECH_RECOGNITION_AND_ANSWER_RESULT -> {
                        try {
                            val say = JSONObject(s)
                                .getJSONObject("result")
                                .getJSONObject("data")
                                .getString("say")

                            RobotFlowLogger.log(context, "Recognized answer received; starting TTS.")
                            speechSpeak?.startSpeaking(say, null)
                        } catch (e: JSONException) {
                            Log.e("Robot", "Answer parsing failed", e)
                            RobotFlowLogger.log(context, "Speech answer parsing failed.", e)
                        }
                    }
                }
            }

            override fun onAudio(audioData: ByteArray?) {
                if (!hasLoggedRobotAudio && audioData != null && audioData.isNotEmpty()) {
                    hasLoggedRobotAudio = true
                    RobotFlowLogger.log(context, "Robot audio stream is active.")
                }
            }
        }
        robotSpeechListener = speechListener
        robot.registerSpeechListener(speechListener)
        RobotFlowLogger.log(context, "Robot wake and speech listeners registered.")

        val connectListener = object : OnConnectListener {
            override fun success() {
                RobotFlowLogger.log(context, "Robot connection established.")
                startRobotSpeech(robot)
            }

            override fun faild() {
                Log.e(TAG, "Robot connection failed; wake-word listening was not started.")
                RobotFlowLogger.log(context, "Robot connection failed; listening was not started.")
            }

            override fun timeout() {
                Log.e(TAG, "Robot connection timed out; wake-word listening was not started.")
                RobotFlowLogger.log(context, "Robot connection timed out; listening was not started.")
            }

            override fun disconnect() {
                isRobotSpeechStarted = false
                Log.w(TAG, "Robot disconnected; wake-word listening stopped.")
                RobotFlowLogger.log(context, "Robot disconnected; wake-word listening stopped.")
            }
        }
        robotConnectListener = connectListener
        robot.registerConnectListener(connectListener)
        RobotFlowLogger.log(context, "Robot connection listener registered.")

        if (robot.getState()?.isConnect() == true) {
            RobotFlowLogger.log(context, "Robot was already connected.")
            startRobotSpeech(robot)
        } else {
            RobotFlowLogger.log(context, "Waiting for robot connection before starting listening.")
        }

        /* Implementation for waking up the robot ends */
    }

    @Synchronized
    private fun startRobotSpeech(robot: CsjRobot) {
        if (!isRobotListening || isRobotSpeechStarted) return

        try {
            RobotFlowLogger.log(context, "Starting robot speech service and wake-word recognition.")
            robot.getSpeech().startSpeechService()
            robot.getSpeech().startIsr()
            isRobotSpeechStarted = true
            RobotFlowLogger.log(context, "Robot speech service and wake-word recognition started.")
        } catch (exception: RuntimeException) {
            Log.e(TAG, "Could not start robot wake-word listening.", exception)
            RobotFlowLogger.log(context, "Could not start robot wake-word listening.", exception)
        }
    }

    private fun rotateTowardsVisitor(angle: Int) {
        if (!isRobotListening) {
            RobotFlowLogger.log(context, "Ignoring wake angle because robot listening is stopped.")
            return
        }
        val robot = robotInstance
        if (robot == null) {
            RobotFlowLogger.log(context, "Cannot rotate: robot instance is unavailable.")
            return
        }
        val rotation = normalizeRobotRotation(angle)
        if (rotation == 0) {
            RobotFlowLogger.log(context, "Visitor direction is forward; no rotation required.")
            return
        }

        RobotFlowLogger.log(context, "Sending chassis rotation; wake angle=$angle, relative rotation=$rotation.")
        try {
            robot.getAction().moveAngle(rotation, OnGoRotationListener { code ->
                Log.d(TAG, "Robot rotation response: $code")
                RobotFlowLogger.log(context, "Chassis rotation response code=$code.")
            })
        } catch (exception: RuntimeException) {
            Log.e(TAG, "Could not send chassis rotation command.", exception)
            RobotFlowLogger.log(context, "Could not send chassis rotation command.", exception)
        }
    }

    /** The SDK instance, initialised once (like the demo's Application.onCreate does). */
    @Synchronized
    private fun obtainRobot(): CsjRobot {
        val robot = CsjRobot.getInstance()
        if (!RobotSession.isInitialized) {
            robot.init(context.applicationContext)
            RobotSession.isInitialized = true
            RobotFlowLogger.log(context, "Robot SDK initialized.")
        }
        return robot
    }

    /* Rotation asked before the robot is connected: it runs when the connection is established (latest tap only) */
    private var pendingRobotAction: ((CsjRobot) -> Unit)? = null
    private val waitForConnectionListener = object : OnConnectListener {
        override fun success() {
            RobotFlowLogger.log(context, "Robot connection established; running the waiting command.")
            val robot = CsjRobot.getInstance()
            robot.unRegisterConnectListener(this)
            pendingRobotAction?.invoke(robot)
            pendingRobotAction = null
        }

        override fun faild() {
            RobotFlowLogger.log(context, "Robot connection failed; the waiting command was not sent.")
        }

        override fun timeout() {
            RobotFlowLogger.log(context, "Robot connection timed out; the waiting command was not sent.")
        }

        override fun disconnect() {
            RobotFlowLogger.log(context, "Robot disconnected.")
        }
    }

    /**
     * Same order as the SDK demo: authenticated (MainActivity) -> init (once) -> robot connected -> then the command.
     * When the robot is not connected yet, the command waits for the connection.
     */
    private fun withConnectedRobot(purpose: String, action: (CsjRobot) -> Unit) {
        if (!RobotSession.isAuthenticated) {
            RobotFlowLogger.log(context, "Cannot $purpose: the robot is not authenticated yet.")
            return
        }
        val robot = try {
            obtainRobot()
        } catch (exception: RuntimeException) {
            RobotFlowLogger.log(context, "Cannot $purpose: robot SDK initialization failed.", exception)
            return
        }
        if (robot.getState()?.isConnect() == true) {
            action(robot)
        } else {
            RobotFlowLogger.log(context, "Robot not connected; '$purpose' waits for the connection.")
            pendingRobotAction = action
            robot.unRegisterConnectListener(waitForConnectionListener)
            robot.registerConnectListener(waitForConnectionListener)
        }
    }

    fun rotateRobotByDegrees(degrees: Int) {
        withConnectedRobot("rotate manually by $degrees degrees") { robot -> sendManualRotation(robot, degrees) }
    }

    private fun sendManualRotation(robot: CsjRobot, degrees: Int) {
        RobotFlowLogger.log(context, "Sending manual chassis rotation: $degrees degrees.")
        try {
            robot.getAction().moveAngle(degrees, OnGoRotationListener { code ->
                Log.d(TAG, "Manual robot rotation response: $code")
                RobotFlowLogger.log(context, "Manual chassis rotation response code=$code.")
            })
        } catch (exception: RuntimeException) {
            Log.e(TAG, "Could not send manual chassis rotation.", exception)
            RobotFlowLogger.log(context, "Could not send manual chassis rotation.", exception)
        }
    }

    private fun normalizeRobotRotation(angle: Int): Int {
        val wrappedAngle = Math.floorMod(angle, 360)
        return if (wrappedAngle > 180) wrappedAngle - 360 else wrappedAngle
    }

    private fun handleVisitorSpeech(text: String) {
        viewModelScope.launch {
            RobotFlowLogger.log(
                context,
                "Visitor speech received; character count=${text.length}."
            )
        }
    }

    @Synchronized
    fun stopRobotListening() {
        isRobotListening = false
        val robot = robotInstance
        if (robot == null) {
            RobotFlowLogger.log(context, "Robot listening stop requested; no active robot instance.")
            return
        }

        RobotFlowLogger.log(context, "Stopping robot wake-word listening.")
        robotConnectListener?.let(robot::unRegisterConnectListener)
        robotWakeupListener?.let(robot::unRegisterWakeupListener)
        robotSpeechListener?.let(robot::unRegisterSpeechListener)
        if (isRobotSpeechStarted) {
            try {
                robot.getSpeech().stopIsr()
            } catch (exception: RuntimeException) {
                Log.e(TAG, "Could not stop robot wake-word listening.", exception)
                RobotFlowLogger.log(context, "Could not stop robot wake-word listening.", exception)
            }
        }

        robotConnectListener = null
        robotWakeupListener = null
        robotSpeechListener = null
        robotInstance = null
        isRobotSpeechStarted = false
        hasLoggedRobotAudio = false
        speechSpeak = null
        RobotFlowLogger.log(context, "Robot listeners unregistered.")
    }


    // =====================================================================
    // Robot SDK Methods Ends
    // =====================================================================



    // =====================================================================
    // Web socket: connect, send, disconnect
    // =====================================================================

    /** Connect button: disconnects when connected, otherwise connects. */
    fun onConnectionButtonClicked() {
//        if (_uiState.value is BaseUiState.Loading) return
//        if (_connectionState.value is WebSocketConnectionState.Connected) {
//            disconnectWebSocket()
//        } else {
//            establishWebSocketConnection()
//        }

        /* New Scene SDK */







            // Overlay permission already granted
//            CsjRobot.authentication(
//                context,
//                "d4a61373-b07e-4de9-bc8e-e7d983d6a905",
//                "5113A3B3F36144D0FFC5AA835F824FCB",
//                object : OnAuthenticationListener {
//                    override fun success() {
//                        val robotInstance =  CsjRobot.getInstance()
//                        robotInstance?.let {
//                            Log.d("TAG", "Authorization succeeded!")
////                            robotInstance.
//                        }
//                    }
//
//                    override fun error() {
//                        Log.d("TAG", "privilege grant failed!")
//                    }
//                }
//            )





        /* New Scene SDK */
    }

    fun clearError() {
        _uiState.value = BaseUiState.Idle
    }

    fun establishWebSocketConnection() {
        viewModelScope.launch { connectWebSocket() }
    }

    /** Connects and starts collecting server messages. Returns true when the socket is connected. */
    private suspend fun connectWebSocket(
        onResult: (Boolean) -> Unit = {}
    ): Boolean {
//        _uiState.value = BaseUiState.Loading

        startCollectingMessages()
        when (val result = connectUseCase(ConnectUseCase.Params())) {
            is Result.Error -> showError(result.error)
            is Result.Success -> when (val state = result.data) {
                WebSocketConnectionState.Connected -> {
//                    _uiState.value = BaseUiState.Success(STATUS_OK, "Connected", state)
                    // Start listening only once the connection is established.

//                    sendHelloMessage()
                    onResult(true)
                    return true
                }
                is WebSocketConnectionState.Failed ->
                    _uiState.value = BaseUiState.Error(STATUS_FAILED, state.message, state)
                WebSocketConnectionState.Connecting,
                WebSocketConnectionState.Disconnected,
                is WebSocketConnectionState.Disconnecting ->
                    _uiState.value = BaseUiState.Error(
                        STATUS_FAILED, "Could not connect, state: $state", state
                    )
            }
        }
        return false
    }

    /**
     * Typed chat message: connects first when the socket is not connected, then sends the text.
     * Nothing is sent when the connection fails.
     */
    fun sendTypedMessage(text: String) {
        val message = text.trim()
        if (message.isEmpty()) return
        viewModelScope.launch {
            if (_connectionState.value !is WebSocketConnectionState.Connected && !connectWebSocket()) {
                Log.w(TAG, "Typed message not sent, could not connect to the web socket")
                return@launch
            }
            val request = WebSocketMessage(
                event = SEND_CHAT_MESSAGE,
                // JSONObject escapes quotes and new lines in the typed text
                payload = JSONObject().put("text", message).toString()
            )
            when (val result = sendMessageUseCase(SendMessageUseCase.Params(request))) {
                is Result.Error -> showError(result.error)
                is Result.Success -> {
                    _uiState.value = if (result.data) {
                        lastUserText = message
                        setChatMessages(
                            text, //FIXME by dealing with null and empty
                            isUser = true
                        )
                        BaseUiState.Success(STATUS_OK, "Message sent", result.data)
                    } else {
                        BaseUiState.Error(
                            STATUS_FAILED,
                            "Message not sent, the web socket is not connected",
                            result.data
                        )
                    }
                }
            }
        }
    }

    fun disconnectWebSocket(
        disconnectCallBack: (
            status: Int,
            msg: String
        ) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = BaseUiState.Loading
            stopCollectingMessages()

            when (val result = disconnectUseCase(DisconnectUseCase.Params())) {
                is Result.Error -> showError(result.error)
                is Result.Success -> when (val state = result.data) {
                    WebSocketConnectionState.Disconnected -> {
                        // the feedback at the end of the session sends this conversation
                        if (_chatMessages.value.isNotEmpty()) {
                            lastTranscript = _chatMessages.value.joinToString("\n") {
                                (if (it.isUser) "User: " else "Obot: ") + it.text
                            }
                        }
                        _chatMessages.value = emptyList()
                        disconnectCallBack(
                            STATUS_OK,
                            "Disconnected"
                        )
                        _uiState.value = BaseUiState.Success(STATUS_OK, "Disconnected", state)
                    }
                    is WebSocketConnectionState.Failed ->
                        _uiState.value = BaseUiState.Error(STATUS_FAILED, state.message, state)
                    WebSocketConnectionState.Connecting,
                    WebSocketConnectionState.Connected,
                    is WebSocketConnectionState.Disconnecting ->
                        _uiState.value = BaseUiState.Error(
                            STATUS_FAILED, "Could not disconnect, state: $state", state
                        )
                }
            }
        }
    }

    private suspend fun sendHelloMessage() {
        val message = WebSocketMessage(
            event = EVENT_SENDING_MESSAGE,
            // The payload must be valid JSON, it is parsed before sending.
            payload = """{"message":"Hello From Android Application"}"""
        )
        when (val result = sendMessageUseCase(SendMessageUseCase.Params(message))) {
            is Result.Error -> showError(result.error)
            is Result.Success ->
                _uiState.value = if (result.data) {
                    BaseUiState.Success(STATUS_OK, "Message sent", result.data)
                } else {
                    BaseUiState.Error(
                        STATUS_FAILED,
                        "Message not sent, the web socket is not connected",
                        result.data
                    )
                }
        }
    }

    private suspend fun startCollectingMessages() {
        if (messagesJob?.isActive == true) return

        when (val result = observeMessagesUseCase(ObserveMessagesUseCase.Params())) {
            is Result.Success -> {
                messagesJob = viewModelScope.launch(
                    start = CoroutineStart.UNDISPATCHED
                ) {
                    result.data
                        .catch { Log.e(TAG, "Message stream failed", it) }
                        .collect { message ->
                            // voice chunks are large and frequent, they are not logged
                            if (message.event != AGENT_AUDIO_DELTA) Log.d(TAG, "Message received: $message")
                            _latestMessage.value = message
                            /* Here when message is recieved we will check if it is out of the following
                            * 1. Screen Navigation
                            * 2. Just Simple Message to speak.
                            * 3. Do any action.
                            *  */



                            when{
                                /* Status of the server: {"event":"SERVER_STATUS","data":{"status":"THINKING"}} */
                                message.event.equals(EVENT_SERVER_STATUS, ignoreCase = true) -> {
                                    val status = runCatching {
                                        JSONObject(message.payload.orEmpty()).optString(STATUS)
                                    }.getOrDefault("")
                                    _serverStatus.value = BotStatus.fromServer(status)
                                }

                                /* Case 1: Screen Navigation */
                                message.event.equals(EVENT_NAVIGATE,ignoreCase = true) -> {
                                    /* Here we will extract payload and check for screen */
                                    if(!isTtsInit){
                                        pendingMessage = message.msg ?: ""
                                        initTts()
                                    } else {
                                        speak(message.msg?:"")
                                    }
                                    val screen = runCatching { JSONObject(message.payload.orEmpty()).optString(
                                        SCREEN) }
                                        .getOrDefault("")
                                    val dest = when (screen.lowercase(Locale.ROOT)) {
                                        HOME -> {
                                            // The microphone service is shared by Idle, Home and All services,
                                            // so navigating no longer stops it.
//                                        stopIdleListening()

                                            // If flow is from Idle screen, then we will close by default, else we will close explicitly on tapping
                                            if(_isFromIdleScreen.value){
                                                setIsFromIdle(false)
                                                stopAudioListening(
                                                    closeWebSocketCOnnection = true,
                                                    onResult = { isStopped ->
                                                        if(isStopped) _destinationChannel.trySend(
                                                            VoiceCommandDestination.HOME
                                                        )
                                                    }
                                                )
                                            }
                                            VoiceCommandDestination.HOME
                                        }
//                                    "booth", "booths" -> VoiceCommandDestination.BOOTHS
//                                    "schedule" -> VoiceCommandDestination.SCHEDULE
                                        ALL_SERVICES -> VoiceCommandDestination.ALL_SERVICES
                                        PLAN, PLANS -> VoiceCommandDestination.SERVICE_PLANS
//                                    "welcome" -> VoiceCommandDestination.WELCOME
                                        else -> {
                                            Log.w(TAG, "NAVIGATE message with unknown screen: '$screen'")
                                            null
                                        }
                                    }
                                    dest?.let {
                                        _destinationChannel.send(it)
                                    }
                                }

                                /* Case 2: Simple Message */

                                message.event.equals(EVENT_SERVER_MESSAGE,ignoreCase = true) -> {
                                    /* Here we will simply send the message on speaker */
                                    setChatMessages(
                                        msg = message.msg ?: "",
                                        isUser = false
                                    )

                                    if(!isTtsInit){
                                        /* Init first and then speak. */
                                        pendingMessage = message.msg ?: ""
                                        initTts()

                                    } else {
                                        speak(message.msg?:"")
                                    }
                                }

                                /* Case 2b: the server does not know the answer, show the fallback card */

                                message.event.equals(EVENT_I_DONT_KNOW, ignoreCase = true) -> {
                                    _isRepeatedSpeech.value = false
                                    _fallbackQuestion.value = message.msg.orEmpty()
                                }

                                message.event.equals(EVENT_REPEATED_SPEECH, ignoreCase = true) -> {
                                    _isRepeatedSpeech.value = true
                                    _fallbackQuestion.value = message.msg.orEmpty()
                                }

                                message.event.equals(EVENT_ASK_QUESTION, ignoreCase = true) -> {
                                    _askedQuestion.value = message.msg.orEmpty()
                                }

                                message.event.equals(SILENCE_DETECTED, ignoreCase = true) -> {
                                    _isSilenceDetected.value = true
                                }

                                /* A product / service sent by the server: same data as the product plans API */
                                message.event.equals(PLAN_PRODUCT_DATA, ignoreCase = true) -> {
                                    runCatching { planOfferFromJson(message.payload.orEmpty()) }
                                        .onSuccess { _planOffers.tryEmit(it) }
                                        .onFailure { Log.e(TAG, "Invalid PLAN_PRODUCT_DATA: ${it.message}") }
                                }

                                /* ---- Agent events (envelope format, content in message.payload) ---- */

                                /* ui.session: started keeps the id, ended closes the session (the server closes the socket next) */
                                message.event.equals(AGENT_SESSION, ignoreCase = true) -> {
                                    val data = runCatching { JSONObject(message.payload.orEmpty()) }.getOrNull()
                                    when (data?.optString("status")) {
                                        "started" -> {
                                            sessionId = data.optString("session_id")
                                            _isFeedbackOpen.value = false
                                        }
                                        "ended" -> _isSessionEndDetected.value = "ended"
                                    }
                                }

                                /* ui.feedback open: the rating form is shown after the session ended */
                                message.event.equals(AGENT_FEEDBACK, ignoreCase = true) -> {
                                    val status = runCatching { JSONObject(message.payload.orEmpty()).optString("status") }
                                        .getOrDefault("")
                                    if (status == "open") _isFeedbackOpen.value = true
                                }

                                /* ui.show_plans: plans that come with their full product data are added to the plans screen.
                                   FIXME: cards that only have {name, source} are ignored until there is an API to load them. */
                                message.event.equals(AGENT_SHOW_PLANS, ignoreCase = true) -> {
                                    runCatching {
                                        val products = org.json.JSONArray()
                                        val plans = JSONObject(message.payload.orEmpty()).optJSONArray("plans")
                                        for (i in 0 until (plans?.length() ?: 0)) {
                                            plans?.optJSONObject(i)?.takeIf { it.has("pricing") }?.let(products::put)
                                        }
                                        if (products.length() > 0) _planOffers.tryEmit(planOfferFromJson(products.toString()))
                                    }.onFailure { Log.e(TAG, "Invalid ui.show_plans: ${it.message}") }
                                }

                                /* ui.dismiss: the phrase on screen no longer applies */
                                message.event.equals(AGENT_DISMISS, ignoreCase = true) -> dismissFallback()

                                /* ui.assist: the Ooredoo team is called */
                                message.event.equals(AGENT_ASSIST, ignoreCase = true) ->
                                    _voiceError.tryEmit(context.getString(R.string.agent_assist_requested))

                                /* FIXME: no robot navigation, tour, keyboard or ack handling yet, these only show in the log:
                                   tool.command (navigate_to, needs tool.result), ui.navigation, ui.tour, ui.input, ui.fallback, ack */
                                message.event in AGENT_LOG_ONLY -> Log.d(TAG, "Not handled yet: ${message.event}")

                                /* The robot's voice: play the chunk */
                                message.event.equals(AGENT_AUDIO_DELTA, ignoreCase = true) -> {
                                    runCatching { JSONObject(message.payload.orEmpty()).optString("delta") }
                                        .getOrNull()?.let(agentPlayer::play)
                                }

                                /* Stop playback now */
                                message.event.equals(AGENT_INTERRUPT, ignoreCase = true) -> agentPlayer.interrupt()

                                /* listening | thinking | speaking */
                                message.event.equals(AGENT_STATE, ignoreCase = true) -> {
                                    val value = runCatching { JSONObject(message.payload.orEmpty()).optString("value") }
                                        .getOrDefault("")
                                    _serverStatus.value = BotStatus.fromServer(value)
                                }

                                /* One final line per visitor message and per robot answer */
                                message.event.equals(AGENT_TRANSCRIPT, ignoreCase = true) -> {
                                    val data = runCatching { JSONObject(message.payload.orEmpty()) }.getOrNull()
                                    val text = data?.optString("text").orEmpty()
                                    if (data != null && text.isNotBlank()) {
                                        if (data.optString("role") == "user") {
                                            lastUserText = text
                                            // typed messages are already in the chat (see sendTypedMessage)
                                            if (data.optString("channel") != "chat") setChatMessages(text, isUser = true)
                                        } else if (!data.has("phrase")) {
                                            // approved phrases are shown by their ui.phrase event
                                            setChatMessages(text, isUser = false)
                                        }
                                    }
                                }

                                /* An approved phrase: fallback keys open the fallback card, the others go to the chat */
                                message.event.equals(AGENT_PHRASE, ignoreCase = true) -> {
                                    val data = runCatching { JSONObject(message.payload.orEmpty()) }.getOrNull()
                                    val key = data?.optString("key").orEmpty()
                                    when (key) {
                                        "repeated_failure" -> {
                                            stopAudioListening(
                                                onResult = {},
                                                closeWebSocketCOnnection = false
                                            )
                                            _isRepeatedSpeech.value = true
                                            _fallbackQuestion.value = lastUserText
                                        }
                                        "not_understood", "no_info", "out_of_scope", "product_unavailable" -> {
                                            _isRepeatedSpeech.value = false
                                            _fallbackQuestion.value = lastUserText
                                        }
                                        else -> data?.optString("text").orEmpty().takeIf { it.isNotBlank() }
                                            ?.let { setChatMessages(it, isUser = false) }
                                    }
                                }

                                /* "Still there?": the same dialog as SILENCE_DETECTED */
                                message.event.equals(AGENT_INACTIVITY, ignoreCase = true) -> {
                                    val status = runCatching { JSONObject(message.payload.orEmpty()).optString("status") }
                                        .getOrDefault("")
                                    if (status == "warning") _isSilenceDetected.value = true
                                }

                                /* The visitor asked to change the language by voice */
                                /* ui.language {language, mode, source}: the screen language. "frontend" is the answer to our own
                                   screen.language, so only opening / visitor_request change the app (and only when it differs). */
                                message.event.equals(AGENT_LANGUAGE, ignoreCase = true) -> {
                                    val data = runCatching { JSONObject(message.payload.orEmpty()) }.getOrNull()
                                    val language = data?.optString("language").orEmpty().lowercase(Locale.ROOT)
                                    val current = context.resources.configuration.locales[0].language
                                    if (data?.optString("source") != "frontend" &&
                                        (language == "en" || language == "ar") && language != current
                                    ) {
                                        // notify = false: the server already knows, do not send screen.language back
                                        LanguageManager.changeLanguage(context, language, notify = false)
                                    }
                                }

                                /* The agent cannot reach its voice service */
                                message.event.equals(AGENT_ERROR, ignoreCase = true) ->
                                    _voiceError.tryEmit(message.msg ?: message.error ?: context.getString(R.string.voice_connection_lost))


                                message.event.equals(CONFIRM_END,ignoreCase = true) -> {
                                    val status = runCatching { JSONObject(message.payload.orEmpty()).optString("status") }
                                        .getOrDefault("")
                                    _isSessionEndDetected.value = status
//                                    when(status){
//                                        "confirmed" -> {
//
//                                        }
//                                        "cancelled" -> {
//                                            _isSessionEndDetected.value = false
//                                        }
//                                        "open" -> {
//                                            _isSessionEndDetected.value = true
//                                        }
//                                    }
                                }

                                /* ---- Agent events (envelope format, content in message.payload) ---- */


                                /* Case 3: Actions  */

                                message.event.equals(EVENT_ACTION,ignoreCase = true) -> {
                                    /* Here we will check for specific action to perform */
                                    Log.d(TAG, "Action Payload: ${message.payload.orEmpty()}")

                                    val action = runCatching {
                                        JSONObject(message.payload.orEmpty()).optString(
                                            ACTION)
                                    }.getOrDefault("")

                                    Log.d(TAG,"ACTION: $action")
                                    when (action.uppercase(Locale.ROOT)) {
                                        CHANGE_LANGUAGE -> {
                                            /* Here we will check for specific language to change. */
                                            val language = runCatching {
                                                JSONObject(message.payload.orEmpty()).optString(LANGUAGE)
                                            }.getOrDefault("")

                                            Log.d(TAG,"$CHANGE_LANGUAGE: $action")

                                            if(!isTtsInit){
                                                pendingMessage = message.msg ?: ""
                                                initTts()
                                            } else {
                                                speak(message.msg?:"")
                                            }
                                            LanguageManager.changeLanguage(
                                                context, language.lowercase(Locale.ROOT)
                                            )
//                                        when(language.lowercase(Locale.ROOT)){
//                                            "en" -> {
//                                                LanguageManager.changeLanguage(
//                                                    context, AppLanguages.English.languageTag
//                                                )
//                                            }
//                                            "ar" -> {
//                                                LanguageManager.changeLanguage(
//                                                    context, AppLanguages.Arabic.languageTag
//                                                )
//                                            }
//
//                                            else -> {
//                                                speak("I cannot convert that language.")
//                                            }
//                                        }
//                                        VoiceCommandAction.CHANGE_LANGUAGE
                                        }

                                        else -> {
                                            if(!isTtsInit){
                                                pendingMessage = "Sorry, I cannot respond on this $action"
                                                initTts()
                                            } else {
                                                speak(
                                                    "Sorry, I cannot respond on this $action"
                                                )
                                            }
                                            Log.w(TAG, "Unknown server action: '$action'")
//                                        VoiceCommandAction.UNKNOWN
                                        }
                                    }
                                }

                            }



//                        message.toDestination()?.let {
//                            Log.i(TAG,it.toString())
//                            _destinationChannel.send(it)
//                        }
                        }
                }
                Log.i(TAG, "WebSocket message collection subscribed")
            }
            is Result.Error -> Log.e(TAG, "Could not observe messages: ${result.error.msg}")
        }
    }

    private fun stopCollectingMessages() {
        agentPlayer.interrupt()
        messagesJob?.cancel()
        messagesJob = null
        _latestMessage.value = null
        _serverStatus.value = BotStatus.Ready
    }

    private fun observeConnectionState() {
        viewModelScope.launch {
            when (val result = observeConnectionStateUseCase(ObserveConnectionStateUseCase.Params())) {
                is Result.Success -> result.data.collect {
                    _connectionState.value = it
                    // The microphone service keeps running when the socket drops, it reconnects
                    // when the next voice is detected.
//                    // socket dropped: stop listening on whatever screen is open
//                    if (it is WebSocketConnectionState.Disconnected) stopListening()
                }
                is Result.Error ->
                    Log.e(TAG, "Could not observe the connection state: ${result.error.msg}")
            }
        }
    }

    /**
     * Resolves a screen from a server message:
     * - SERVER_MESSAGE: the typed text in data.message is matched with the same keyword matcher
     *   as voice commands, e.g. "home", "booths" or "open schedule".
     * - NAVIGATE: {"event":"NAVIGATE","data":{"screen":"home"}} with home, booths or schedule.
     * Anything else is ignored.
     */
//    private suspend fun WebSocketMessage.toDestination(): VoiceCommandDestination? = when {
//        event.equals(EVENT_SERVER_MESSAGE, ignoreCase = true) -> msg?.let { resolveFromText(it) }
//        event.equals(EVENT_NAVIGATE, ignoreCase = true) -> resolveFromScreenField(payload)
//        else -> {
//            Log.d(TAG, "Not a navigation message, event='$event'")
//            null
//        }
//    }
//
//    private suspend fun resolveFromText(text: String): VoiceCommandDestination? =
//        when (val result = getVoiceCommandDestination(recognizedText = text, isPartial = false)) {
//            is Result.Success -> result.data.takeIf { it != VoiceCommandDestination.UNKNOWN }
//                .also { if (it == null) Log.d(TAG, "No screen matched in server message '$text'") }
//            is Result.Error -> {
//                Log.e(TAG, "Could not resolve server message '$text': ${result.error.msg}")
//                null
//            }
//        }
//
//    private fun resolveFromScreenField(payload: String?): VoiceCommandDestination? {
//        Log.d(TAG,"Payload: ${payload.toString()}")
//        val screen = runCatching { JSONObject(payload.orEmpty()).optString("screen") }
//            .getOrDefault("")
//        return when (screen.lowercase(Locale.ROOT)) {
//            "home" -> VoiceCommandDestination.HOME
//            "booth", "booths" -> VoiceCommandDestination.BOOTHS
//            "schedule" -> VoiceCommandDestination.SCHEDULE
//            "all_services" -> VoiceCommandDestination.ALL_SERVICES
//            "plans","plan" -> VoiceCommandDestination.SERVICE_PLANS
//            "welcome" -> VoiceCommandDestination.WELCOME
//            else -> {
//                Log.w(TAG, "NAVIGATE message with unknown screen: '$screen'")
//                null
//            }
//        }
//    }

    private fun showError(error: Errors) {
        _uiState.value = BaseUiState.Error(
            status = (error as? Errors.RemoteError)?.code ?: STATUS_FAILED,
            msg = error.msg,
            response = error
        )
    }


    // =====================================================================
    // Chat messages
    // =====================================================================

    fun setChatMessages(msg: String, isUser: Boolean){
        _chatMessages.update { currentMsg ->
            currentMsg + ChatMessage(
                text = msg,
                isUser = isUser
            )
        }
    }


    // =====================================================================
    // Text to speech
    // =====================================================================

    private fun initTts(){
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = textToSpeech.setLanguage(Locale.US)

                isTtsInit =
                    result != TextToSpeech.LANG_MISSING_DATA &&
                            result != TextToSpeech.LANG_NOT_SUPPORTED

                if (isTtsInit) {

                    textToSpeech.setOnUtteranceProgressListener(
                        object : UtteranceProgressListener() {

                            override fun onStart(utteranceId: String?) {
                                // Speaking started
                                Log.d(TAG,"Speech started $utteranceId")
                            }

                            override fun onDone(utteranceId: String?) {
                                if (utteranceId == "TTS_MESSAGE") {
                                    Handler(Looper.getMainLooper()).post {
                                        Log.d(TAG,"Speech completed $utteranceId")
                                        onSpeakingCompleted()
                                    }
                                }
                            }

                            override fun onError(utteranceId: String?) {
                                if (utteranceId == "TTS_MESSAGE") {
                                    Handler(Looper.getMainLooper()).post {
                                        Log.d(TAG,"Speech started $utteranceId")
                                        onSpeakingError()
                                    }
                                }
                            }
                        }
                    )



                    pendingMessage?.let {
                        speak(it)
                        pendingMessage = null
                    }
                }
            }
        }
    }

    fun speak(
        message: String,
        onCompleted: () -> Unit = {}
    ) {
        onSpeechCompleted = onCompleted

        if (!isTtsInit) {
            pendingMessage = message
            return
        }
        textToSpeech.speak(
            message,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "TTS_MESSAGE"
        )
    }


    private fun onSpeakingCompleted() {
        // TTS finished speaking.
        // Example: Update your bot status to Ready.
        val callback = onSpeechCompleted
        onSpeechCompleted = null
        callback?.invoke()

    }

    private fun onSpeakingError() {
        // Handle TTS error.
    }

    // =====================================================================
    // Audio listening service (Idle, Home, All services)
    // Records the microphone, opens the web socket when a voice is detected and streams the audio.
    // =====================================================================

    /**
     * @param owner the screen starting the service. A screen leaving later only stops the microphone
     * when it is still the owner, so it cannot stop the one the next screen has just started.
     */
    fun startAudioListening(owner: Any? = null) {
        listeningOwner = owner
        /* 1. Recording will be started */
        /* 2. if voice detected, then open web socket connection */
        /* 3. If already connected, then just send audio stream */

        // Already listening (for example started on Idle and now Home is open): nothing to do.
        if (listeningJob?.isActive == true) return

        listeningJob = viewModelScope.launch(SupervisorJob() + Dispatchers.IO) {

            val minBuffer = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )

            if (minBuffer <= 0) {
                _voiceError.tryEmit(context.getString(R.string.voice_mic_unavailable))
                return@launch
            }

            val recorder = if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                // If permission is there, then only we record audio.
                AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    maxOf(bufferSize, minBuffer)
                )
            } else {
                _voiceError.tryEmit(context.getString(R.string.voice_mic_permission))
                return@launch
            }


            audioRecord = recorder

            try {
                recorder.startRecording()
                _isListening.value = true

                val buffer = ShortArray(bufferSize)
                var lastVoiceTime = 0L
                while (isActive) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    Log.d(TAG,"buffer: $buffer")
                    if (read > 0) {
                        val rms = calculateRms(buffer, read)
                        _audioLevel.value = rmsToLevel(rms)

                        // voice detected -> Listening; back to the server status a moment after it stops
                        if (rms > voiceThreshold) {
                            lastVoiceTime = SystemClock.elapsedRealtime()
                            _isVoiceDetected.value = true
                        } else if (SystemClock.elapsedRealtime() - lastVoiceTime > VOICE_HOLD_MS) {
                            _isVoiceDetected.value = false
                        }

                        // The agent detects speech itself, so every chunk is streamed while connected.
                        if (_connectionState.value is WebSocketConnectionState.Connected) {
                            sendAudioStream(buffer.toPcmByteArray(read))
                        } else if (rms > voiceThreshold) {
                            // Voice detected.
                            // Process or send this audio here.
                            Log.d("AudioCapture", "Voice detected: $rms")

                            // Here we check for connection
                            when(_connectionState.value){
                                is WebSocketConnectionState.Connected -> {
                                    // Send audio stream via web socket.
                                    sendAudioStream(buffer.toPcmByteArray(read))
                                }
                                is WebSocketConnectionState.Disconnected -> {
                                    // Open the connection first, then send the audio stream
                                    connectWebSocket(
                                        onResult = { isConnectionOpen ->
                                            if(isConnectionOpen){
                                                sendAudioStream(buffer.toPcmByteArray(read))
                                            }
                                        }
                                    )
                                }
                                else -> {
                                    Log.d(TAG, "Web Socket has some error.")
                                }
                            }
//                            if(_connectionState.value != WebSocketConnectionState.Connected){
//                                connectWebSocket(
//                                    onResult = { status ->
//                                        if(status){
////                                            sendTypedMessage(buffer.toString())
//                                            sendAudioStream(buffer.toPcmByteArray(read))
//                                        }
//                                    }
//                                )
//                            } else {
////                                sendTypedMessage(buffer.toString())
//                                sendAudioStream(buffer.toPcmByteArray(read))
//                            }
                        }
                    }
                }
            } catch (cancelException: CancellationException){
                throw cancelException
            }
            catch (e: Exception) {
                Log.e("AudioCapture", "Recording error", e)
                if (e !is CancellationException) {
                    _voiceError.tryEmit(context.getString(R.string.voice_mic_start_failed))
                }
            } finally {
                if (recorder.state == AudioRecord.STATE_INITIALIZED) {
                    if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                        recorder.stop()
                    }
                    recorder.release()
                }

                // only reset when a newer recorder has not been started in the meantime
                if (audioRecord === recorder) {
                    audioRecord = null
                    _isListening.value = false
                    _audioLevel.value = 0f
                    _isVoiceDetected.value = false
                }
            }
        }
    }

    /**
     * Listening started by the user (tap): opens the web socket first when it is not connected, so the
     * chat also receives the server replies, then starts the microphone. Chat typing does not need this,
     * [sendTypedMessage] connects on its own.
     */
    fun connectAndStartListening(owner: Any? = null) {
        // a second tap while connecting must not open another connection
        if (connectJob?.isActive == true) return
        connectJob = viewModelScope.launch {
            if (_connectionState.value !is WebSocketConnectionState.Connected && !connectWebSocket()) {
                Log.w(TAG, "Listening not started, could not connect to the web socket")
                _voiceError.tryEmit(context.getString(R.string.voice_connect_failed))
                return@launch
            }
            startAudioListening(owner)

            // connection lost while listening: stop the microphone so the UI does not keep "Listening"
            _connectionState.first { it !is WebSocketConnectionState.Connected }
            if (_isListening.value) {
                stopMicrophone()
                _voiceError.tryEmit(context.getString(R.string.voice_connection_lost))
            }
        }
    }

    /**
     * Stops only the microphone, the web socket stays as it is. Used when a screen is left.
     * When [owner] is given, nothing happens if another screen has taken over the service.
     */
    fun stopMicrophone(owner: Any? = null) {
        if (owner != null && owner !== listeningOwner) return
        connectJob?.cancel()
        listeningJob?.cancel()
        listeningJob = null
        _isListening.value = false
        _audioLevel.value = 0f
        _isVoiceDetected.value = false

        // Unblock AudioRecord.read() so the recording coroutine can finish.
        audioRecord?.let { recorder ->
            try {
                if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    recorder.stop()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error stopping recorder", e)
            }
        }
    }

    /** Stops the microphone first (so it never keeps running), then closes the web socket. */
    fun stopAudioListening(
        onResult: (Boolean) -> Unit,
        closeWebSocketCOnnection: Boolean = false
    ) {
        stopMicrophone()
        if(closeWebSocketCOnnection){
            disconnectWebSocket(
                disconnectCallBack = { status, msg ->
                    onResult(status == STATUS_OK)
                }
            )
        }
    }


    /* Set isFromIDle */
    fun setIsFromIdle(state: Boolean){
        _isFromIdleScreen.value = state
    }
    /* Set isFromIDle */

    /* Old version: the microphone was stopped only after the socket was disconnected successfully. */
//    fun stopIdleListening(){
//        /* Stop listening and close web socket connection */

//        disconnectWebSocket(
//            disconnectCallBack = { status, msg ->
//                if(status == STATUS_OK){
//                    listeningJob?.cancel()
//                    listeningJob = null

//                    audioRecord?.let { recorder ->
//                        try {
//                            if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
//                                recorder.stop()

//                            }
//                        } catch (e: Exception) {
//                            Log.e(TAG, "Error stopping recorder", e)
//                        }
//                    }
//                }
//            }
//        )

//    }

    /**
     * RMS (0..32767) to a 0..1 level for the waveform. Normal speech is roughly 500..5000, so 5000 is
     * treated as full scale; the square root makes quiet speech visible too.
     */
    private fun rmsToLevel(rms: Double): Float =
        sqrt((rms / 5000.0).coerceIn(0.0, 1.0)).toFloat()

    private fun calculateRms(buffer: ShortArray, size: Int): Double {
        if (size <= 0) return 0.0

        var sum = 0.0

        for (i in 0 until size) {
            val sample = buffer[i].toDouble()
            sum += sample * sample
        }

        return sqrt(sum / size)
    }

    fun sendAudioStream(bytes: ByteArray){
        val audio = bytes
        if (audio.isEmpty()) return
        viewModelScope.launch {
            when(
                val result = sendAudioUseCase(
                    Params(
                        audio = WebSocketMessage(
                            event = SEND_AUDIO,
                            // PCM16, 24 kHz, mono as base64
                            payload = JSONObject().put("audio", Base64.encodeToString(bytes, Base64.NO_WRAP)).toString()
                        )
                    )
                )
            ){
                is Result.Error -> {
                    Log.e(TAG,"Some Error: ${result.error}")
                }
                is Result.Success<*> -> {
                    Log.d(TAG,"Success: ${result.data}")
                }
            }
        }
//        viewModelScope.launch {
//            if (_connectionState.value !is WebSocketConnectionState.Connected && !connectWebSocket()) {
//                Log.w(TAG, "Typed message not sent, could not connect to the web socket")
//                return@launch
//            }
//            val request = WebSocketMessage(
//                event = EVENT_SENDING_MESSAGE,
//                // JSONObject escapes quotes and new lines in the typed text
//                payload = JSONObject().put("audio", audio).toString()
//            )
//            when (val result = sendMessageUseCase(SendMessageUseCase.Params(request))) {
//                is Result.Error -> showError(result.error)
//                is Result.Success -> {
//                    _uiState.value = if (result.data) {
//                        setChatMessages(
//                            text, //FIXME by dealing with null and empty
//                            isUser = true
//                        )
//                        BaseUiState.Success(STATUS_OK, "Message sent", result.data)
//                    } else {
//                        BaseUiState.Error(
//                            STATUS_FAILED,
//                            "Message not sent, the web socket is not connected",
//                            result.data
//                        )
//                    }
//                }
//            }
//        }
    }

    // =====================================================================
    // Lifecycle and constants
    // =====================================================================

    /** A button of a server phrase / dialog was pressed (continue, end_chat, keep_chatting, end_session ...). */
    fun sendButton(id: String, event: String = "") {
        if (_connectionState.value !is WebSocketConnectionState.Connected) return
        viewModelScope.launch {
            sendMessageUseCase(
                SendMessageUseCase.Params(
                    WebSocketMessage(
                        event = event.ifEmpty {
                            SEND_BUTTON_PRESS
                        },
                        payload = JSONObject().put("id", id).toString()
                    )
                )
            )
        }
    }

    override fun onCleared() {
        LanguageManager.onLanguageChanged = null
        agentPlayer.release()
        messagesJob?.cancel()
        super.onCleared()
    }

    private companion object {
        const val TAG = "VoiceCommandViewModel"
        const val REQUIRED_STABLE_PARTIALS = 2
        const val VOICE_HOLD_MS = 800L
        const val IDLE_RECOGNITION_RESTART_DELAY_MS = 350L
    }


    // =====================================================================
    // Legacy code, kept for reference (SpeechRecognizer based listening)
    // =====================================================================

    /* ---------------- Old SpeechRecognizer implementation, replaced by the audio service ---------------- */
//    /* Speech Recognition */

//    var keepListening = true

//    /** True while the robot is listening. Shared by every screen so the footer stays in sync. */
//    private val _isListening = MutableStateFlow(false)
//    val isListening = _isListening.asStateFlow()

//    private var speechRecognizer =
//        SpeechRecognizer.createSpeechRecognizer(context)
//    private val _recognizedText = MutableStateFlow("")
//    val recognizedText = _recognizedText.asStateFlow()

//    var isTtsInit = false
//    private var pendingMessage: String? = null

//    private lateinit var textToSpeech: TextToSpeech


//    init{
//        speechRecognizer.setRecognitionListener(object: RecognitionListener{
//            override fun onBeginningOfSpeech() {

//            }

//            override fun onBufferReceived(buffer: ByteArray?) {}

//            override fun onEndOfSpeech() {
//                /* When user stops speaking, then we will send recognized message to server. */

//            }

//            override fun onError(error: Int) {
//                _recognizedText.value = "Error: $error"
//                Log.e(TAG,"$error")
//                if(keepListening){
//                    startListening()
//                }
//            }

//            override fun onEvent(eventType: Int, params: Bundle?) {}

//            override fun onPartialResults(partialResults: Bundle?) {}

//            override fun onReadyForSpeech(params: Bundle?) {}

//            override fun onResults(results: Bundle?) {
//                _recognizedText.value = results
//                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
//                    ?.firstOrNull().orEmpty()
//                Log.d(TAG, _recognizedText.value)

//                if(_recognizedText.value.isNotBlank()){
//                    launch {
//                        when (val result = sendMessageUseCase(SendMessageUseCase.Params(
//                            WebSocketMessage(
//                                event = EVENT_SENDING_MESSAGE,
//                                payload = """{"message": "${_recognizedText.value}"}""",
//                            )
//                        ))) {
//                            is Result.Error -> showError(result.error)
//                            is Result.Success ->
//                                _uiState.value = if (result.data) {
//                                    BaseUiState.Success(STATUS_OK, "Message sent", result.data)
//                                } else {
//                                    BaseUiState.Error(
//                                        STATUS_FAILED,
//                                        "Message not sent, the web socket is not connected",
//                                        result.data
//                                    )
//                                }
//                        }
//                    }
//                }
//                if(keepListening){
//                    startListening()
//                }
//            }

//            override fun onRmsChanged(rmsdB: Float) {}

//        })

//        initTts()
//    }
    /* Speech Recognition */

//    init {
//        viewModelScope.launch {
//            var candidateDestination: VoiceCommandDestination? = null
//            var consecutivePartialMatches = 0
//            var utteranceHandled = false
//
//            SpeechToTextUtils.recognizedText.collect { update ->
//                if (update.isNewUtterance) {
//                    candidateDestination = null
//                    consecutivePartialMatches = 0
//                    utteranceHandled = false
//                    return@collect
//                }
//
//                val recognizedText = update.text ?: return@collect
//                if (utteranceHandled) return@collect
//
//                try {
//                    when (
//                        val result = getVoiceCommandDestination(
//                            recognizedText = recognizedText,
//                            isPartial = !update.isFinal
//                        )
//                    ) {
//                        is Result.Success -> {
//                            if (result.data != VoiceCommandDestination.UNKNOWN) {
//                                if (update.isFinal) {
//                                    _destinationChannel.send(result.data)
//                                    utteranceHandled = true
//                                } else {
//                                    if (candidateDestination == result.data) {
//                                        consecutivePartialMatches++
//                                    } else {
//                                        candidateDestination = result.data
//                                        consecutivePartialMatches = 1
//                                    }
//                                    if (consecutivePartialMatches >= REQUIRED_STABLE_PARTIALS) {
//                                        _destinationChannel.send(result.data)
//                                        utteranceHandled = true
//                                    }
//                                }
//                            } else if (!update.isFinal) {
//                                candidateDestination = null
//                                consecutivePartialMatches = 0
//                            }
//                        }
//                        is Result.Error -> {
//                            if (!update.isFinal) {
//                                candidateDestination = null
//                                consecutivePartialMatches = 0
//                            }
//                            Log.e(TAG, "Could not resolve the voice command: ${result.error.msg}")
//                        }
//                    }
//                } catch (exception: CancellationException) {
//                    throw exception
//                } catch (exception: Exception) {
//                    Log.e(TAG, "Could not process the recognized speech.", exception)
//                }
//            }
//        }
//    }

    /* Old SpeechRecognizer start / stop, replaced by startAudioListening / stopAudioListening */
//    fun startListening(){
//        keepListening = true
//        _isListening.value = true
//        launch {
//            try{
//                if (!SpeechRecognizer.isRecognitionAvailable(context)) {
//                    Log.e(TAG, "Speech recognition is unavailable")
//                    return@launch
//                }
//                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
//                    putExtra(
//                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
//                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
//                    )
//                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
//                }
//                speechRecognizer.startListening(intent)
////                RobotSDK.asr.startListening() //FIXME by uncommenting the code.
////                if(
////                    RobotSDK.speech.isInitialized
////                ) {
////                    RobotSDK.asr.startListening()
////                }else {
////
////                }
//            }catch (e: Exception){
//                Log.e(TAG,"${e.message} ${e.cause}")
//            }
//        }
//    }

//    fun stopListening(){
//        keepListening = false
//        _isListening.value = false
//        launch {
//            try {
//                speechRecognizer.stopListening()
////                keepListening = false
////                RobotSDK.asr.stopListening()//FIXME by uncommenting the code
//            }catch (e: Exception){
//                Log.e(TAG, "${e.message}")
//            }
//        }
//    }
}
