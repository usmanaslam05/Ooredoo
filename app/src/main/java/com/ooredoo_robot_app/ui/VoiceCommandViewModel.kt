package com.ooredoo_robot_app.ui

import com.ooredoo_robot_app.logging.AppLog
import com.ooredoo_robot_app.R
import android.Manifest
import android.content.Context
import android.content.Intent
//import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Handler
import android.os.Looper
//import android.os.Bundle
//import android.speech.RecognitionListener
//import android.speech.RecognizerIntent
//import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.csjbot.sdk.core.RobotSDK
import com.csjbot.sdk.core.AudioConfig
import com.ooredoo_robot_app.OoredooApp
import com.ooredoo_robot_app.SdkState
import com.ooredoo_robot_app.utils.SpeechMode
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext
//import com.csjbot.coshandler.core.CsjRobot
//import com.csjbot.coshandler.listener.OnAuthenticationListener
//import com.csjbot.coshandler.core.CsjRobot
//import com.csjbot.coshandler.listener.OnAuthenticationListener
import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.base.BaseViewModel
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.VoiceCommandDestination
import com.ooredoo_robot_app.domain.remote.http.usecase.GetVoiceCommandDestinationUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.VoiceCommandAction
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.WebSocketMessage
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.ConnectUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.DisconnectUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.ObserveConnectionStateUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.ObserveMessagesUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.SendAudioUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.SendAudioUseCase.*
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.SendMessageUseCase
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result
import com.ooredoo_robot_app.navigation.Screen
import com.ooredoo_robot_app.ui.components.AppLanguages
import com.ooredoo_robot_app.ui.components.ChatActionButton
import com.ooredoo_robot_app.ui.components.ChatMessage
import com.ooredoo_robot_app.ui.components.ChatPlanCard
import com.ooredoo_robot_app.utils.LanguageManager
import com.ooredoo_robot_app.utils.OoredooAppConstants
import com.ooredoo_robot_app.utils.OoredooAppConstants.ACTION
import com.ooredoo_robot_app.utils.OoredooAppConstants.ALL_SERVICES
import com.ooredoo_robot_app.utils.OoredooAppConstants.CHANGE_LANGUAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_ACTION
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_I_DONT_KNOW
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_NAVIGATE
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_SENDING_MESSAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_SERVER_MESSAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_SERVER_STATUS
import com.ooredoo_robot_app.utils.OoredooAppConstants.STATUS
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.UtteranceProgressListener
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_REPEATED_SPEECH
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import com.ooredoo_robot_app.utils.OoredooAppConstants.HOME
import com.ooredoo_robot_app.utils.OoredooAppConstants.LANGUAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.PLAN
import com.ooredoo_robot_app.utils.OoredooAppConstants.PLANS
import com.ooredoo_robot_app.utils.OoredooAppConstants.SCREEN
import com.ooredoo_robot_app.utils.OoredooAppConstants.SILENCE_DETECTED
import com.ooredoo_robot_app.utils.OoredooAppConstants.PLAN_PRODUCT_DATA
import com.ooredoo_robot_app.data.remote.http.mapper.plans.planOfferFromJson
import com.ooredoo_robot_app.data.remote.http.mapper.plans.planRequestFromJson
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_AUDIO_DELTA
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_ACK
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_ASSIST
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_OPEN_SECTION
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_SHOW_DESTINATIONS
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_ROUTE
import com.ooredoo_robot_app.utils.OoredooAppConstants.BOOTH_SECTION
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothAlert
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothRouteCommand
import com.ooredoo_robot_app.ui.components.booth_navigation.GuidanceScenario
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_DISMISS
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_FALLBACK
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_FEEDBACK
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_INPUT
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_NAVIGATION
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_RECOMMENDATIONS
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_TOOL_COMMAND
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_TOUR
import com.ooredoo_robot_app.utils.OoredooAppConstants.BOOTHS_RECOMMEND
import com.ooredoo_robot_app.utils.OoredooAppConstants.NAVIGATION_CANCELLED
import com.ooredoo_robot_app.utils.OoredooAppConstants.NAVIGATION_ARRIVED
import com.ooredoo_robot_app.utils.OoredooAppConstants.NAVIGATION_FAILED
import com.ooredoo_robot_app.utils.OoredooAppConstants.NAVIGATION_REQUESTED
import com.ooredoo_robot_app.utils.OoredooAppConstants.NAVIGATION_STARTED
import com.ooredoo_robot_app.utils.OoredooAppConstants.SCREEN_SECTION_OPENED
import com.ooredoo_robot_app.utils.OoredooAppConstants.TOOL_RESULT
import com.ooredoo_robot_app.utils.OoredooAppConstants.TOUR_CANCELLED
import com.ooredoo_robot_app.utils.OoredooAppConstants.TOUR_STARTED
import com.ooredoo_robot_app.utils.OoredooAppConstants.TOUR_STOP_REACHED
import com.ooredoo_robot_app.data.remote.http.mapper.agent.boothRecommendationsFromJson
import com.ooredoo_robot_app.data.remote.http.mapper.agent.toolCommandFromJson
import com.ooredoo_robot_app.data.remote.http.mapper.agent.tourUpdateFromJson
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.ToolCommand
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.TourUpdate
import com.ooredoo_robot_app.ui.robot.DriveResult
import com.ooredoo_robot_app.ui.robot.TOUR_STOPS
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothCatalog
import com.ooredoo_robot_app.ui.robot.DriveStatus
import com.ooredoo_robot_app.ui.robot.GuidanceState
import com.ooredoo_robot_app.ui.robot.robotNavigator
import com.ooredoo_robot_app.utils.OoredooAppConstants.NAVIGATION_BLOCKED
import com.ooredoo_robot_app.utils.OoredooAppConstants.NAVIGATION_RESUMED
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_SESSION
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_SHOW_PLANS
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_OPEN_SECTION
import com.ooredoo_robot_app.utils.OoredooAppConstants.SECTION_ALL_SERVICES
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_ERROR
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_INACTIVITY
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_INTERRUPT
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_LANGUAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_PHRASE
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_STATE
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_SUGGESTIONS
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_TRANSCRIPT
import com.ooredoo_robot_app.utils.OoredooAppConstants.SEND_AUDIO
import com.ooredoo_robot_app.utils.OoredooAppConstants.SEND_BUTTON_PRESS
import com.ooredoo_robot_app.utils.OoredooAppConstants.SEND_CHAT_MESSAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.SCREEN_BOOTH_TOUCH
import com.ooredoo_robot_app.utils.OoredooAppConstants.SCREEN_PLAN_SELECTED
import com.ooredoo_robot_app.utils.OoredooAppConstants.SUGGESTION_SELECTED
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_COMPARE_SUMMARY
import com.ooredoo_robot_app.utils.OoredooAppConstants.SCREEN_PLANS_COMPARED
import com.ooredoo_robot_app.data.remote.http.mapper.plans.comparePlanSummaryFromJson
import com.ooredoo_robot_app.domain.remote.http.model.plans.ComparePlanSummary
import com.ooredoo_robot_app.data.remote.http.mapper.plans.suggestionsFromJson
import com.ooredoo_robot_app.domain.remote.http.model.chat.ChatSuggestion
import com.ooredoo_robot_app.utils.OoredooAppConstants.SESSION_END_REQUEST
import android.util.Base64
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanOffer
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanRequest
import com.ooredoo_robot_app.utils.OoredooAppConstants.CONFIRM_END
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_ASK_QUESTION
import com.ooredoo_robot_app.utils.OoredooAppConstants.STATUS_FAILED
import com.ooredoo_robot_app.utils.OoredooAppConstants.STATUS_OK
import com.ooredoo_robot_app.utils.SpeechToTextUtils
import com.ooredoo_robot_app.utils.extensions.toPcmByteArray
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.sqrt

private const val COMPARISON_TIMEOUT_MS = 20_000L
private const val MIC_RELEASE_TIMEOUT_MS = 2_000L
// the agent gives up on tool.command after 180 s
private const val VOICE_DRIVE_TIMEOUT_MS = 175_000L

/* Blocked way: how often the screen checks again, and the SDK code of a blocked path */
private const val BLOCKED_ATTEMPTS = 3
private const val BLOCKED_CHECK_SECONDS = 5
private const val CLEARED_STEPS = 30
private const val CLEARED_SHOWN_MS = 3_000L
private const val PATH_BLOCKED_ERROR = 30030004
// a tour drive can be paused on the way
private const val TOUR_DRIVE_TIMEOUT_MS = 600_000L
private const val SHOWCASES_SECTION = "showcases"

/* The booth lines of the hidden log screen */
private const val BOOTH_LOG = "Booth"
private val BOOTH_EVENTS = setOf(
    AGENT_OPEN_SECTION, AGENT_SHOW_DESTINATIONS, AGENT_ROUTE, AGENT_RECOMMENDATIONS, AGENT_TOUR,
    "tool.command", "ui.navigation", "ack"
)
/* sections whose screen already lists the plans, so the cards of the answer do not replace it */
private val PLAN_LIST_SECTIONS = setOf("postpaid", "home_internet")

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

    private val _sessionEndReason = MutableStateFlow<String?>(null)
    val sessionEndReason = _sessionEndReason.asStateFlow()

    private val _agentInputState = MutableStateFlow<AgentInputState?>(null)
    val agentInputState = _agentInputState.asStateFlow()

    private val _inactivityState = MutableStateFlow<AgentInactivityState?>(null)
    val inactivityState = _inactivityState.asStateFlow()

    private val _feedbackPrompt = MutableStateFlow<AgentFeedbackPrompt?>(null)
    val feedbackPrompt = _feedbackPrompt.asStateFlow()

    private val _lastAcknowledgement = MutableStateFlow<AgentAcknowledgement?>(null)
    val lastAcknowledgement = _lastAcknowledgement.asStateFlow()

    private val _confirmEndButtons = MutableStateFlow<List<ChatActionButton>>(emptyList())
    val confirmEndButtons = _confirmEndButtons.asStateFlow()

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

    private val _isSoundEnabled = MutableStateFlow(true)
    val isSoundEnabled = _isSoundEnabled.asStateFlow()

    /* Web socket, shared by every screen through this activity-scoped ViewModel. */

    private val _connectionState =
        MutableStateFlow<WebSocketConnectionState>(WebSocketConnectionState.Disconnected)

    /** Live web socket connection state, also reflects drops after connecting. */
    val connectionState: StateFlow<WebSocketConnectionState> = _connectionState.asStateFlow()

    /** Voice failures the screen shows to the user (connect failed, microphone could not start). */
    /* PLAN_PRODUCT_DATA: offers to append to the plans on the Services screen */
    private val _planOffers = MutableSharedFlow<List<PlanOffer>>(extraBufferCapacity = 8)
    val planOffers: SharedFlow<List<PlanOffer>> = _planOffers.asSharedFlow()

    /* ui.show_plans: kept as state so it survives navigating to the Services screen */
    private val _planRequest = MutableStateFlow<PlanRequest?>(null)
    val planRequest: StateFlow<PlanRequest?> = _planRequest.asStateFlow()
    private var planRequestCount = 0L

    fun clearPlanRequest() {
        clearPlanComparison()
        _planRequest.value = null
    }

    /* ui.open_section: one-time request to show a screen */
    private val _openSection = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val openSection: SharedFlow<String> = _openSection.asSharedFlow()

    private fun handleOpenSection(data: JSONObject) {
        val section = data.optString("section")
        if (section == SECTION_ALL_SERVICES) {
            // the visitor asked for the full list, not the plans shown before
            clearPlanRequest()
            _openSection.tryEmit(section)
        } else if (section == BOOTH_SECTION) {
            _destinationChannel.trySend(VoiceCommandDestination.BOOTHS)
        } else {
            Log.w(TAG, "Unknown ui.open_section: $section")
        }
    }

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

    private val _suggestions = MutableStateFlow<List<ChatSuggestion>>(emptyList())
    val suggestions: StateFlow<List<ChatSuggestion>> = _suggestions.asStateFlow()

    private val _planComparison = MutableStateFlow<PlanComparison?>(null)
    val planComparison: StateFlow<PlanComparison?> = _planComparison.asStateFlow()
    private var comparisonTimeoutJob: Job? = null

    private var messagesJob: Job? = null

    /* Voice navigation and tours */
    private val navigator = robotNavigator()
    /* Chosen on the screen before Start, metres per second */
    private var driveSpeed: Float? = null
    private var driveJob: Job? = null
    private var stopDrivingJob: Job? = null
    private val _guidance = MutableStateFlow(GuidanceState())
    val guidance: StateFlow<GuidanceState> = _guidance.asStateFlow()

    /* Places the robot arrived at in this session, by name; kept after the tour or drive ends */
    private val _visitedBooths = MutableStateFlow<Set<String>>(emptySet())
    val visitedBooths: StateFlow<Set<String>> = _visitedBooths.asStateFlow()

    /* Where the robot is known to stand: set by an arrival, unknown again once it drives */
    private val _robotAt = MutableStateFlow<String?>(null)
    val robotAt: StateFlow<String?> = _robotAt.asStateFlow()

    /* ui.show_destinations: kept until the booth screen has shown them */
    private val _shownDestinations = MutableStateFlow<List<String>>(emptyList())
    val shownDestinations: StateFlow<List<String>> = _shownDestinations.asStateFlow()

    /* A solution's "Navigate to booth": the map opens with its preview, the robot does not move */
    fun showBooth(name: String) {
        sendBoothTouch("navigate_to_booth", name)
        _shownDestinations.value = listOf(name)
        _destinationChannel.trySend(VoiceCommandDestination.BOOTHS)
    }

    fun onDestinationsShown() {
        _shownDestinations.value = emptyList()
    }

    /* ui.route: the visitor changed the route by voice; kept until the booth screen applied them */
    private val _routeCommands = MutableStateFlow<List<BoothRouteCommand>>(emptyList())
    val routeCommands: StateFlow<List<BoothRouteCommand>> = _routeCommands.asStateFlow()

    fun onRouteCommandsApplied(applied: List<BoothRouteCommand>) {
        _routeCommands.update { it.drop(applied.size) }
    }

    private fun handleRoute(data: JSONObject) {
        val action = data.optString("action")
        val array = data.optJSONArray("destinations")
        val names = List(array?.length() ?: 0) { array?.optString(it).orEmpty() }.filter { it.isNotBlank() }
        if (action !in BoothRouteCommand.ACTIONS) {
            Log.w(TAG, "ui.route with unknown action: '$action'")
            return
        }
        val isAllStops = action == BoothRouteCommand.FULL_TOUR || action == BoothRouteCommand.CONFIRM_REPLACE
        showRoute(action, if (isAllStops) TOUR_STOPS else names)
    }

    /* The booth screen opens and applies the change */
    private fun showRoute(action: String, names: List<String>) {
        AppLog.d(BOOTH_LOG, "Route change: $action $names")
        // a route asked for replaces the "guidance stopped" screen
        if (_boothAlert.value?.scenario == GuidanceScenario.Ended) dismissBoothAlert()
        _routeCommands.update { it + BoothRouteCommand(action, names) }
        _destinationChannel.trySend(VoiceCommandDestination.BOOTHS)
    }

    /* booths.recommend -> ui.recommendations */
    private val _recommendedBooths = MutableStateFlow<List<String>>(emptyList())
    val recommendedBooths: StateFlow<List<String>> = _recommendedBooths.asStateFlow()
    private val _recommendationReasons = MutableStateFlow<Map<String, String>>(emptyMap())
    val recommendationReasons: StateFlow<Map<String, String>> = _recommendationReasons.asStateFlow()

    /* A recommendation nobody requested answers a spoken request: the booth screen shows it */
    private val _isTourOffered = MutableStateFlow(false)
    val isTourOffered: StateFlow<Boolean> = _isTourOffered.asStateFlow()

    fun onTourOfferShown() {
        _isTourOffered.value = false
    }
    private var boothRequestId: String? = null

    private var skipSectionCards = false


    // =====================================================================
    // Text to speech state
    // =====================================================================

    /* Text to speech */

    var isTtsInit = false
    private var isTtsInitializing = false
    private var pendingMessage: String? = null
    private var pendingSpeechLanguage: String? = null
    private lateinit var textToSpeech: TextToSpeech
    private val ttsAudioPlayer = TtsAudioPlayer()
    private val ttsHandler = Handler(Looper.getMainLooper())
    private val ttsSynthesisFiles = mutableMapOf<String, File>()
    private var activeTtsUtteranceId: String? = null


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
    /** The recording job being stopped; it releases the AudioRecord when it finishes. */
    private var stoppingJob: Job? = null
    private var lastVoiceTime = 0L

    private val sampleRate = 24_000 // the agent expects PCM16, 24 kHz, mono
    private val bufferSize = 2048
    private val voiceThreshold = 900.0
    private val ROBOT_CHUNK_BYTES = 4_800 // 100 ms of PCM16, 24 kHz, mono
    private val MIC_RATE_LOG_MS = 5_000L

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

    /** Two plans were compared on the screen: ask the server for its one line about them. */
    fun comparePlans(first: String, second: String) {
        comparisonTimeoutJob?.cancel()
        val requestId = UUID.randomUUID().toString()
        val plans = listOf(first, second)
        val isConnected = _connectionState.value is WebSocketConnectionState.Connected
        _planComparison.value = PlanComparison(plans, requestId, isLoading = isConnected, isShown = true)
        if (!isConnected) return

        sendAgentRequest(
            WebSocketMessage(
                event = SCREEN_PLANS_COMPARED,
                payload = JSONObject()
                    .put("plans", JSONArray(plans))
                    .put("category", "plans")
                    .toString(),
                requestId = requestId
            )
        )
        comparisonTimeoutJob = viewModelScope.launch {
            delay(COMPARISON_TIMEOUT_MS)
            _planComparison.update { if (it?.requestId == requestId) it.copy(isLoading = false) else it }
        }
    }

    fun onComparisonShown() {
        _planComparison.update { it?.copy(isShown = true) }
    }

    fun clearPlanComparison() {
        comparisonTimeoutJob?.cancel()
        _planComparison.value = null
    }

    private fun handleComparisonSummary(result: ComparePlanSummary) {
        if (!result.isVoice) {
            // an answer to an older request is ignored
            _planComparison.update {
                if (it != null && it.requestId == result.requestId) {
                    it.copy(summary = result.summary, isLoading = false)
                } else it
            }
            return
        }
        if (result.summary == null || result.plans.size != 2) return
        comparisonTimeoutJob?.cancel()
        _planComparison.value = PlanComparison(result.plans, summary = result.summary)
        // dropped when the two plans never reach the screen, so the sheet does not pop up later
        comparisonTimeoutJob = viewModelScope.launch {
            delay(COMPARISON_TIMEOUT_MS)
            _planComparison.update { if (it?.isShown == false) null else it }
        }
    }

    /** screen.section_opened: sent every time a section is opened, with its key (not its label). */
    fun openSection(section: String) {
        skipSectionCards = false
        if (_connectionState.value !is WebSocketConnectionState.Connected) return
        skipSectionCards = section in PLAN_LIST_SECTIONS
        sendAgentRequest(
            WebSocketMessage(
                event = SCREEN_SECTION_OPENED,
                payload = JSONObject().put("section", section).toString(),
                requestId = UUID.randomUUID().toString()
            )
        )
    }

    fun openShowcasesSection() = openSection(SHOWCASES_SECTION)

    fun requestBoothRecommendations() {
        _recommendedBooths.value = emptyList()
        _recommendationReasons.value = emptyMap()
        if (_connectionState.value !is WebSocketConnectionState.Connected) return
        val requestId = UUID.randomUUID().toString()
        boothRequestId = requestId
        sendAgentRequest(WebSocketMessage(event = BOOTHS_RECOMMEND, payload = "{}", requestId = requestId))
    }

    /* The Start button. One booth is a navigation, several are a tour: the agent answers a tour with
       the stops to drive (ui.tour "started"). False = nothing was started. */
    fun startGuidance(stops: List<String>, isFullTour: Boolean, speed: Float): Boolean {
        if (stops.isEmpty()) return false
        if (_connectionState.value !is WebSocketConnectionState.Connected) {
            AppLog.d(BOOTH_LOG, "Start ignored, not connected")
            _voiceError.tryEmit(context.getString(R.string.voice_connection_lost))
            return false
        }
        endGuidance()
        driveSpeed = speed
        val name = stops.singleOrNull()
        if (name == null) {
            AppLog.d(BOOTH_LOG, "Tour requested, waiting for ui.tour started: $stops")
            sendRobotEvent(
                TOUR_STARTED,
                JSONObject().put("mode", if (isFullTour) "full" else "custom").put("stops", JSONArray(stops))
            )
        } else {
            val destination = JSONObject().put("destination", name)
            AppLog.d(BOOTH_LOG, "Navigation to $name")
            sendRobotEvent(NAVIGATION_REQUESTED, destination)
            _guidance.value = GuidanceState(stops = stops, status = DriveStatus.Moving)
            sendRobotEvent(NAVIGATION_STARTED, destination)
            drive(name, VOICE_DRIVE_TIMEOUT_MS) { result ->
                when (result) {
                    DriveResult.Arrived -> sendRobotEvent(NAVIGATION_ARRIVED, destination)
                    DriveResult.Cancelled -> sendRobotEvent(NAVIGATION_CANCELLED, destination)
                    is DriveResult.Failed -> sendRobotEvent(
                        NAVIGATION_FAILED,
                        destination.apply { result.errorCode?.let { put("error_code", it) } }
                    )
                }
            }
        }
        return true
    }

    /* The screen shown while something stops the robot */
    private val _boothAlert = MutableStateFlow<BoothAlert?>(null)
    val boothAlert: StateFlow<BoothAlert?> = _boothAlert.asStateFlow()
    private var alertJob: Job? = null

    private fun showAlert(scenario: GuidanceScenario) {
        val guidance = _guidance.value
        val previous = _boothAlert.value
        // an ended drive has no stops left, they are kept from the alert before
        _boothAlert.value = when {
            guidance.isActive -> BoothAlert(scenario, guidance.stops, guidance.visitedCount)
            previous != null -> previous.copy(scenario = scenario)
            else -> return
        }
    }

    /* The robot is checked on three times, then the visitor is asked to get help */
    private fun showBlocked() {
        alertJob?.cancel()
        AppLog.d(BOOTH_LOG, "Path blocked")
        alertJob = viewModelScope.launch {
            for (attempt in 1..BLOCKED_ATTEMPTS) {
                for (seconds in BLOCKED_CHECK_SECONDS downTo 1) {
                    showAlert(GuidanceScenario.Blocked(seconds, attempt, BLOCKED_ATTEMPTS))
                    delay(1_000)
                }
            }
            AppLog.d(BOOTH_LOG, "Still blocked after $BLOCKED_ATTEMPTS attempts")
            showAlert(GuidanceScenario.NeedsHelp)
        }
    }

    /* The robot drives on by itself, the screen only says so for a moment */
    private fun showCleared() {
        alertJob?.cancel()
        AppLog.d(BOOTH_LOG, "Path cleared")
        alertJob = viewModelScope.launch {
            for (step in 0..CLEARED_STEPS) {
                showAlert(GuidanceScenario.Cleared(step / CLEARED_STEPS.toFloat()))
                delay(CLEARED_SHOWN_MS / CLEARED_STEPS)
            }
            _boothAlert.value = null
        }
    }

    private val isBlockedShown
        get() = _boothAlert.value?.scenario.let {
            it is GuidanceScenario.Blocked || it == GuidanceScenario.NeedsHelp
        }

    /* Blocked for good: guidance stops and the screen says why */
    private fun endAsBlocked() {
        alertJob?.cancel()
        AppLog.d(BOOTH_LOG, "Guidance ended, the way stayed blocked")
        showAlert(GuidanceScenario.Ended)
        endGuidance()
    }

    private fun clearAlert() {
        alertJob?.cancel()
        _boothAlert.value = null
    }

    /* "Explore destinations" and "Resume now" */
    fun dismissBoothAlert() {
        val wasEnded = _boothAlert.value?.scenario == GuidanceScenario.Ended
        clearAlert()
        if (wasEnded) endGuidance()
    }

    fun requestBoothAssistance() {
        alertJob?.cancel()
        AppLog.d(BOOTH_LOG, "Assistance requested")
        showAlert(GuidanceScenario.NeedsHelp)
    }

    /* "Continue navigation": back to waiting when the way is still blocked */
    fun continueGuidance() {
        if (_guidance.value.status == DriveStatus.Blocked) showBlocked() else clearAlert()
    }

    /* ui.navigation and ui.assist about the drive that is going on */
    private fun handleDriveStatus(status: String, reason: String) {
        when {
            status == "cancelled" || status == "timeout" -> endGuidance()
            !_guidance.value.isUnderway -> Unit
            status == "blocked" && !isBlockedShown -> {
                _guidance.update { it.blocked(true) }
                showBlocked()
            }
            status == "cleared" && isBlockedShown -> {
                _guidance.update { it.blocked(false) }
                showCleared()
            }
            status == "failed" && reason == "blocked" -> endAsBlocked()
        }
    }

    private fun handleAssist(reason: String) {
        if (!_guidance.value.isUnderway) return
        when (reason) {
            "path_blocked" -> requestBoothAssistance()
            "blocked_timeout" -> endAsBlocked()
        }
    }

    /* "End guidance" on the screen: the robot stops and the route can be changed again */
    fun cancelGuidance() {
        val current = _guidance.value
        if (!current.isActive) return
        AppLog.d(BOOTH_LOG, "Guidance ended on the screen")
        endGuidance()
        if (current.isTour) sendRobotEvent(TOUR_CANCELLED, JSONObject())
        else sendRobotEvent(NAVIGATION_CANCELLED, JSONObject().put("destination", current.destination))
    }

    private fun handleToolCommand(command: ToolCommand) {
        if (command.name != "navigate_to" || command.destination.isBlank()) {
            Log.w(TAG, "Unsupported tool.command '${command.name}'")
            sendToolResult(command.callId, DriveResult.Failed(null))
            return
        }
        driveSpeed = null // asked by voice: the robot's own speed
        _guidance.value = GuidanceState(stops = listOf(command.destination), status = DriveStatus.Moving)
        drive(command.destination, VOICE_DRIVE_TIMEOUT_MS) { sendToolResult(command.callId, it) }
    }

    private fun sendToolResult(callId: String, result: DriveResult) {
        val output = JSONObject()
        when (result) {
            DriveResult.Arrived -> output.put("status", "ARRIVED")
            DriveResult.Cancelled -> output.put("status", "CANCELLED")
            is DriveResult.Failed -> {
                output.put("status", "ERROR")
                result.errorCode?.let { output.put("error_code", it) }
            }
        }
        sendRobotEvent(TOOL_RESULT, JSONObject().put("call_id", callId).put("output", output))
    }

    private fun handleTour(tour: TourUpdate) {
        // a tour asked by voice drives at the robot's own speed
        if (tour.status == "requested") driveSpeed = null
        when (tour.status) {
            // nothing moves yet: the visitor reviews the stops on the safety screen first, and
            // tour.started is sent when Start is pressed
            "requested" -> showRoute(
                if (tour.mode == "custom") BoothRouteCommand.REVIEW else BoothRouteCommand.FULL_TOUR,
                TOUR_STOPS
            )
            // only these stops are driven, the other robot's are already left out
            "started" -> {
                _guidance.value = GuidanceState(stops = tour.stops, isTour = true)
                tour.stops.firstOrNull()?.let { driveToStop(1, it) }
            }
            "continue" -> tour.next?.let { driveToStop(tour.stop, it) }
            "paused" -> {
                _guidance.update { it.paused() }
                viewModelScope.launch { navigator.pause() }
            }
            "resumed" -> {
                _guidance.update { it.resumed() }
                viewModelScope.launch { navigator.resume() }
            }
            "ended" -> endGuidance()
        }
    }

    private fun driveToStop(stop: Int, name: String) {
        val stops = _guidance.value.stops
        _guidance.update { it.movingTo(stop) }
        drive(name, TOUR_DRIVE_TIMEOUT_MS) { result ->
            val destination = JSONObject().put("destination", name)
            when (result) {
                DriveResult.Arrived -> {
                    val reached = JSONObject().put("stop", stop).put("of", stops.size).put("name", name)
                    stops.getOrNull(stop)?.let { reached.put("next", it) }
                    sendRobotEvent(TOUR_STOP_REACHED, reached)
                }
                DriveResult.Cancelled -> sendRobotEvent(NAVIGATION_CANCELLED, destination)
                is DriveResult.Failed -> sendRobotEvent(
                    NAVIGATION_FAILED,
                    destination.apply { result.errorCode?.let { put("error_code", it) } }
                )
            }
        }
    }

    /** One drive at a time: a new destination replaces the one being driven to. */
    private fun drive(destination: String, timeoutMs: Long, onResult: (DriveResult) -> Unit) {
        stopDriving()
        clearAlert()
        // already there: no movement is needed
        if (destination.equals(_robotAt.value, ignoreCase = true)) {
            _guidance.update { it.finished(DriveResult.Arrived) }
            _visitedBooths.update { it + destination }
            onResult(DriveResult.Arrived)
            return
        }
        _robotAt.value = null
        driveJob = viewModelScope.launch {
            stopDrivingJob?.join()
            val result = navigator.driveTo(destination, timeoutMs, driveSpeed) { onBlocked(destination, it) }
            // the robot gave up on a blocked way, or the drive is over
            if (result is DriveResult.Failed && result.errorCode == PATH_BLOCKED_ERROR) {
                alertJob?.cancel()
                showAlert(GuidanceScenario.Ended)
            } else {
                clearAlert()
            }
            _guidance.update { it.finished(result) }
            if (result == DriveResult.Arrived) {
                _visitedBooths.update { it + destination }
                _robotAt.value = destination
            }
            onResult(result)
        }
    }

    private fun onBlocked(destination: String, isBlocked: Boolean) {
        _guidance.update { it.blocked(isBlocked) }
        if (isBlocked) showBlocked() else if (isBlockedShown) showCleared()
        if (isBlocked) sendRobotEvent(NAVIGATION_BLOCKED, JSONObject().put("destination", destination))
        else sendRobotEvent(NAVIGATION_RESUMED, JSONObject())
    }

    private fun endGuidance() {
        stopDriving()
        // "guidance stopped" stays until the visitor has read it
        if (_boothAlert.value?.scenario != GuidanceScenario.Ended) clearAlert()
        _guidance.value = GuidanceState()
    }

    private fun stopDriving() {
        val job = driveJob?.takeIf { it.isActive } ?: return
        driveJob = null
        job.cancel()
        stopDrivingJob = viewModelScope.launch {
            job.join()
            navigator.stop()
        }
    }

    private fun sendRobotEvent(event: String, payload: JSONObject) {
        sendAgentRequest(
            WebSocketMessage(
                event = event,
                payload = payload.toString(),
                requestId = UUID.randomUUID().toString()
            )
        )
    }

    /**
     * A suggestion was tapped: only its id is sent, so the robot keeps the visitor's spoken language.
     * The buttons are removed and the label is shown as the visitor's line.
     */
    fun selectSuggestion(suggestion: ChatSuggestion) {
        val shown = _suggestions.value
        if (suggestion !in shown) return
        skipSectionCards = false
        if (_connectionState.value !is WebSocketConnectionState.Connected) {
            _voiceError.tryEmit(context.getString(R.string.voice_connection_lost))
            return
        }
        _suggestions.value = emptyList()
        viewModelScope.launch {
            val request = WebSocketMessage(
                event = SUGGESTION_SELECTED,
                payload = JSONObject().put("id", suggestion.id).toString(),
                requestId = UUID.randomUUID().toString()
            )
            val result = sendMessageUseCase(SendMessageUseCase.Params(request))
            if (result is Result.Success && result.data) {
                lastUserText = suggestion.text
                // the server's echo of this line has channel "chat", which is not added again
                setChatMessages(suggestion.text, isUser = true)
            } else {
                // not sent: give the buttons back unless the server has replaced them
                _suggestions.compareAndSet(emptyList(), shown)
                if (result is Result.Error) showError(result.error)
                else _voiceError.tryEmit(context.getString(R.string.voice_connection_lost))
            }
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
            AppLog.e(TAG, "Speech recognition is unavailable")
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

                    AppLog.d(TAG, "Recognized text: $text")

                    _isRecognizing.value = false
                    scheduleIdleRecognitionRestart()
                }

                override fun onError(error: Int) {
                    _isRecognizing.value = false
                    AppLog.e(TAG, "Speech recognition error: $error")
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

                    AppLog.d(TAG, "Partial text: $text")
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

    private var wakeupJob: Job? = null
    private var speechJob: Job? = null

    fun startRobotListening(){

        // 1. Listen for visitor direction
        wakeupJob = viewModelScope.launch {
            RobotSDK.asr.onWakeupDetail().collect { detail ->

                Log.d("Robot", "Voice angle: ${detail.angle}")

                rotateTowardsVisitor(detail.angle)
            }
        }

        // 2. Listen for recognized speech
        speechJob = viewModelScope.launch {
            RobotSDK.asr.onSpeechResult().collect { result ->

                if (result.isFinal && result.error == null) {
                    handleVisitorSpeech(result.text)
                }
            }
        }

        // 3. Enable wake-up and start ASR
        viewModelScope.launch {

            RobotSDK.asr.setWakeupEnabled(true)
                .onFailure {
                    Log.e("Robot", "Wakeup failed", it)
                }

            RobotSDK.asr.startListening()
                .onFailure {
                    Log.e("Robot", "ASR failed", it)
                }
        }


//        viewModelScope.launch {
//            RobotSDK.asr.startListening()
//                .onFailure { Log.e("ASR", "Start listening failed: ${it.message}") }
//        }
    }

    private fun rotateTowardsVisitor(angle: Int) {
        viewModelScope.launch {
            val radians =
                Math.toRadians(angle.toDouble()).toFloat()

            RobotSDK.navigation.rotateTo(radians)
        }
    }

    private fun handleVisitorSpeech(text: String) {
        // Process visitor request.
        viewModelScope.launch {
            Log.d(TAG,"Visitor Speech $text")
        }
    }

    fun stopRobotListening(){
        wakeupJob?.cancel()
        speechJob?.cancel()

        viewModelScope.launch {
            RobotSDK.asr.stopListening()
        }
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
                    AppLog.d(TAG, "Web socket connected")
//                    _uiState.value = BaseUiState.Success(STATUS_OK, "Connected", state)
                    // Start listening only once the connection is established.

//                    sendHelloMessage()
                    onResult(true)
                    return true
                }
                is WebSocketConnectionState.Failed -> {
                    AppLog.e(TAG, "Web socket failed: ${state.message}")
                    _uiState.value = BaseUiState.Error(STATUS_FAILED, state.message, state)
                }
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
        skipSectionCards = false
        viewModelScope.launch {
            if (_connectionState.value !is WebSocketConnectionState.Connected && !connectWebSocket()) {
                Log.w(TAG, "Typed message not sent, could not connect to the web socket")
                return@launch
            }
            val request = WebSocketMessage(
                event = SEND_CHAT_MESSAGE,
                // JSONObject escapes quotes and new lines in the typed text
                payload = JSONObject().put("text", message).toString(),
                requestId = UUID.randomUUID().toString()
            )
            when (val result = sendMessageUseCase(SendMessageUseCase.Params(request))) {
                is Result.Error -> showError(result.error)
                is Result.Success -> {
                    _uiState.value = if (result.data) {
                        lastUserText = message
                        setChatMessages(
                            message,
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
                        val transcriptMessages = _chatMessages.value.filter { it.text.isNotBlank() }
                        if (transcriptMessages.isNotEmpty()) {
                            lastTranscript = transcriptMessages.joinToString("\n") {
                                (if (it.isUser) "User: " else "Obot: ") + it.text
                            }
                        }
                        _chatMessages.value = emptyList()
                        _suggestions.value = emptyList()
                        clearPlanComparison()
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
                            if (message.event in BOOTH_EVENTS) {
                                AppLog.d(BOOTH_LOG, "Received ${message.event}: ${message.payload.orEmpty()}")
                            }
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
                                        "booth", "booths" -> VoiceCommandDestination.BOOTHS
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

                                /* ui.session: ending stops capture but keeps playback/socket alive for the goodbye. */
                                message.event.equals(AGENT_SESSION, ignoreCase = true) -> {
                                    val data = runCatching { JSONObject(message.payload.orEmpty()) }.getOrNull()
                                    when (data?.optString("status")) {
                                        "started" -> {
                                            sessionId = data.optString("session_id")
                                            lastTranscript = ""
                                            lastUserText = ""
                                            _chatMessages.value = emptyList()
                                            _suggestions.value = emptyList()
                                            _fallbackQuestion.value = null
                                            _isRepeatedSpeech.value = false
                                            _isSilenceDetected.value = false
                                            _isFeedbackOpen.value = false
                                            _feedbackPrompt.value = null
                                            _inactivityState.value = null
                                            _agentInputState.value = null
                                            _confirmEndButtons.value = emptyList()
                                            _planRequest.value = null
                                            clearPlanComparison()
                                            // nothing of the previous visitor is recommended
                                            _recommendedBooths.value = emptyList()
                                            _recommendationReasons.value = emptyMap()
                                            boothRequestId = null
                                            onTourOfferShown()
                                            _routeCommands.value = emptyList()
                                            endGuidance()
                                            clearAlert()
                                            onDestinationsShown()
                                            _visitedBooths.value = emptySet()
                                            _robotAt.value = null
                                            skipSectionCards = false
                                            _isSessionEndDetected.value = ""
                                            _sessionEndReason.value = null
                                        }
                                        "ending" -> {
                                            _agentInputState.value = AgentInputState(
                                                voiceEnabled = false,
                                                textEnabled = false,
                                                reason = "ending"
                                            )
                                            stopMicrophone()
                                            stopDriving()
                                        }
                                        "ended" -> {
                                            _sessionEndReason.value = data.optString("reason")
                                                .takeIf(String::isNotBlank)
                                            _isSessionEndDetected.value = "ended"
                                        }
                                    }
                                }

                                message.event.equals(AGENT_INPUT, ignoreCase = true) -> {
                                    runCatching { JSONObject(message.payload.orEmpty()) }
                                        .onSuccess(::handleAgentInput)
                                        .onFailure { Log.e(TAG, "Invalid ui.input payload", it) }
                                }

                                /* ui.feedback open provides the text/options for the post-session rating form. */
                                message.event.equals(AGENT_FEEDBACK, ignoreCase = true) -> {
                                    runCatching { JSONObject(message.payload.orEmpty()) }
                                        .onSuccess(::handleAgentFeedback)
                                        .onFailure { Log.e(TAG, "Invalid ui.feedback payload", it) }
                                }

                                /* ui.show_plans may contain minimal showcase cards or full catalog product data. */
                                message.event.equals(AGENT_SHOW_PLANS, ignoreCase = true) -> {
                                    runCatching {
                                        val data = JSONObject(message.payload.orEmpty())
                                        val plans = data.optJSONArray("plans") ?: JSONArray()
                                        val source = data.optString("source")
                                        val cards = (0 until plans.length()).mapNotNull { index ->
                                            val plan = plans.optJSONObject(index) ?: return@mapNotNull null
                                            val name = plan.optString("name").trim()
                                            if (name.isBlank()) return@mapNotNull null
                                            ChatPlanCard(
                                                name = name,
                                                source = plan.optString("source").ifBlank { source }
                                            )
                                        }
                                        if (cards.isNotEmpty()) {
                                            // a "View more" list replaces the cards on screen
                                            val replace = data.optString("origin") == "more"
                                            _chatMessages.update { current ->
                                                val kept = if (replace) current.filter { it.planCards.isEmpty() } else current
                                                kept + ChatMessage(
                                                    text = context.getString(R.string.plans_and_services),
                                                    isUser = false,
                                                    planCards = cards
                                                )
                                            }
                                        }

                                        val products = JSONArray()
                                        for (index in 0 until plans.length()) {
                                            plans.optJSONObject(index)
                                                ?.takeIf { it.has("pricing") }
                                                ?.let(products::put)
                                        }
                                        if (products.length() > 0) {
                                            _planOffers.tryEmit(planOfferFromJson(products.toString()))
                                        }

                                        val answersSection = skipSectionCards && data.optString("origin") != "more"
                                        skipSectionCards = false

                                        planRequestFromJson(message.payload.orEmpty(), ++planRequestCount)
                                            ?.takeUnless { answersSection }
                                            ?.let { request ->
                                                // the open comparison already shows these plans: keep it
                                                val compared = _planComparison.value
                                                if (compared?.isShown != true || !compared.isAbout(request.names)) {
                                                    clearPlanComparison()
                                                    _planRequest.value = request
                                                }
                                            }
                                    }.onFailure { Log.e(TAG, "Invalid ui.show_plans: ${it.message}") }
                                }

                                message.event.equals(AGENT_OPEN_SECTION, ignoreCase = true) -> {
                                    runCatching { JSONObject(message.payload.orEmpty()) }
                                        .onSuccess(::handleOpenSection)
                                        .onFailure { Log.e(TAG, "Invalid ui.open_section payload", it) }
                                }

                                message.event.equals(AGENT_DISMISS, ignoreCase = true) -> {
                                    runCatching { JSONObject(message.payload.orEmpty()) }
                                        .onSuccess(::handleAgentDismiss)
                                        .onFailure { Log.e(TAG, "Invalid ui.dismiss payload", it) }
                                }

                                message.event.equals(AGENT_FALLBACK, ignoreCase = true) -> {
                                    runCatching { JSONObject(message.payload.orEmpty()) }
                                        .onSuccess(::handleAgentFallback)
                                        .onFailure { Log.e(TAG, "Invalid ui.fallback payload", it) }
                                }

                                message.event.equals(AGENT_ACK, ignoreCase = true) ->
                                    handleAgentAcknowledgement(message)

                                /* ui.assist: the Ooredoo team is called */
                                message.event.equals(AGENT_ASSIST, ignoreCase = true) -> {
                                    _voiceError.tryEmit(context.getString(R.string.agent_assist_requested))
                                    handleAssist(
                                        runCatching { JSONObject(message.payload.orEmpty()).optString("reason") }
                                            .getOrDefault("")
                                    )
                                }

                                message.event.equals(AGENT_COMPARE_SUMMARY, ignoreCase = true) -> {
                                    runCatching { comparePlanSummaryFromJson(message.payload.orEmpty()) }
                                        .onSuccess(::handleComparisonSummary)
                                        .onFailure { Log.e(TAG, "Invalid ui.compare_plan_summary payload", it) }
                                }

                                message.event.equals(AGENT_SUGGESTIONS, ignoreCase = true) -> {
                                    runCatching { suggestionsFromJson(message.payload.orEmpty()) }
                                        .onSuccess { _suggestions.value = it }
                                        .onFailure {
                                            Log.e(TAG, "Invalid ui.suggestions payload", it)
                                        }
                                }

                                /* Voice navigation: drive, then answer with tool.result */
                                message.event.equals(AGENT_TOOL_COMMAND, ignoreCase = true) -> {
                                    runCatching { toolCommandFromJson(message.payload.orEmpty()) }
                                        .onSuccess(::handleToolCommand)
                                        .onFailure { Log.e(TAG, "Invalid tool.command payload", it) }
                                }

                                /* The robot speaks the phrase for each status; only a stop by the agent needs action.
                                   A refusal (failed: out_of_area / no_places) comes without a tool.command. */
                                message.event.equals(AGENT_NAVIGATION, ignoreCase = true) -> {
                                    val data = runCatching { JSONObject(message.payload.orEmpty()) }
                                        .getOrDefault(JSONObject())
                                    handleDriveStatus(data.optString("status"), data.optString("reason"))
                                }

                                /* The visitor asked by voice to see a section of the app */
                                message.event.equals(AGENT_ROUTE, ignoreCase = true) -> {
                                    runCatching { JSONObject(message.payload.orEmpty()) }
                                        .onSuccess(::handleRoute)
                                        .onFailure { Log.e(TAG, "Invalid ui.route payload", it) }
                                }

                                /* The visitor asked about places by voice: show them, nothing is driven.
                                   Names that are not booths of ours are left out. */
                                message.event.equals(AGENT_SHOW_DESTINATIONS, ignoreCase = true) -> {
                                    val names = runCatching {
                                        val array = JSONObject(message.payload.orEmpty()).getJSONArray("destinations")
                                        List(array.length()) { array.optString(it) }
                                    }.getOrDefault(emptyList())
                                    val known = names.filter { BoothCatalog.findByName(it) != null }
                                    if (known.isEmpty()) {
                                        Log.w(TAG, "ui.show_destinations without a known booth: $names")
                                    } else {
                                        _shownDestinations.value = known
                                        _destinationChannel.send(VoiceCommandDestination.BOOTHS)
                                    }
                                }

                                message.event.equals(AGENT_TOUR, ignoreCase = true) -> {
                                    runCatching { tourUpdateFromJson(message.payload.orEmpty()) }
                                        .onSuccess { tour ->
                                            val reason = runCatching {
                                                JSONObject(message.payload.orEmpty()).optString("reason")
                                            }.getOrDefault("")
                                            if (tour.status == "ended" && reason == "blocked" &&
                                                _guidance.value.isUnderway
                                            ) endAsBlocked() else handleTour(tour)
                                        }
                                        .onFailure { Log.e(TAG, "Invalid ui.tour payload", it) }
                                }

                                message.event.equals(AGENT_RECOMMENDATIONS, ignoreCase = true) -> {
                                    runCatching { boothRecommendationsFromJson(message.payload.orEmpty()) }
                                        .onSuccess {
                                            val isOffer = it.requestId == null
                                            if (isOffer || it.requestId == boothRequestId) {
                                                _recommendationReasons.value = it.reasons
                                                _recommendedBooths.value = it.booths
                                            }
                                            if (isOffer) {
                                                _isTourOffered.value = true
                                                _destinationChannel.trySend(VoiceCommandDestination.BOOTHS)
                                            }
                                        }
                                        .onFailure { Log.e(TAG, "Invalid ui.recommendations payload", it) }
                                }

                                /* The robot's voice: play the chunk */
                                message.event.equals(AGENT_AUDIO_DELTA, ignoreCase = true) -> {
                                    runCatching { JSONObject(message.payload.orEmpty()).optString("delta") }
                                        .getOrNull()?.let(agentPlayer::play)
                                }

                                /* Stop playback now */
                                message.event.equals(AGENT_INTERRUPT, ignoreCase = true) -> {
                                    agentPlayer.interrupt()
                                    interruptSpeechPlayback()
                                }

                                /* listening | thinking | speaking */
                                message.event.equals(AGENT_STATE, ignoreCase = true) -> {
                                    val value = runCatching { JSONObject(message.payload.orEmpty()).optString("value") }
                                        .getOrDefault("")
                                    _serverStatus.value = BotStatus.fromServer(value)
                                }

                                /* Transcript lines can be updated by id until final=true. */
                                message.event.equals(AGENT_TRANSCRIPT, ignoreCase = true) -> {
                                    val data = runCatching { JSONObject(message.payload.orEmpty()) }.getOrNull()
                                    val text = data?.optString("text").orEmpty()
                                    if (data != null && text.isNotBlank()) {
                                        if (data.optString("role") == "user") {
                                            lastUserText = text
                                            // typed messages are already in the chat (see sendTypedMessage)
                                            if (data.optString("channel") != "chat") {
                                                skipSectionCards = false
                                                upsertTranscript(data)
                                            }
                                        } else if (!data.has("phrase")) {
                                            // approved phrases are shown by their ui.phrase event
                                            upsertTranscript(data)
                                        }
                                    }
                                }

                                /* Approved phrases are displayed with their server-provided button ids. */
                                message.event.equals(AGENT_PHRASE, ignoreCase = true) -> {
                                    val data = runCatching { JSONObject(message.payload.orEmpty()) }.getOrNull()
                                    val key = data?.optString("key").orEmpty()
                                    val language = data?.optString("language").orEmpty()
                                    val displayText = data?.let { phraseData ->
                                        val text = readLines(
                                            phraseData.opt("lines"),
                                            language
                                        ).joinToString("\n").ifBlank { phraseData.optString("text") }
                                        interpolatePhrase(text, phraseData)
                                    }.orEmpty()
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
                                    }
                                    if (data != null && displayText.isNotBlank()) {
                                        _chatMessages.update { current ->
                                            current + ChatMessage(
                                                text = displayText,
                                                isUser = false,
                                                eventKey = key.takeIf(String::isNotBlank),
                                                actions = parsePhraseButtons(data)
                                            )
                                        }
                                        if (data.optBoolean("spoken", false)) {
                                            val spokenText = readLines(
                                                data.opt("spoken_lines"),
                                                data.optString("spoken_language")
                                            ).joinToString("\n").ifBlank { displayText }
                                                .let { interpolatePhrase(it, data) }
                                        }
                                    } else if (data == null) {
                                        Log.e(TAG, "Invalid ui.phrase payload")
                                    }
                                }

                                /* Inactivity transitions are server-owned; the UI mirrors the provided countdown. */
                                message.event.equals(AGENT_INACTIVITY, ignoreCase = true) -> {
                                    runCatching {
                                        val data = JSONObject(message.payload.orEmpty())
                                        val status = data.optString("status")
                                        val buttons = data.optJSONArray("buttons")
                                        val parsedButtons = (0 until (buttons?.length() ?: 0)).mapNotNull { index ->
                                            val button = buttons?.opt(index)
                                            when (button) {
                                                is JSONObject -> {
                                                    val id = button.optString("id").trim()
                                                    if (id.isBlank()) null else AgentEventButton(
                                                        id = id,
                                                        label = button.optString("label").ifBlank { id }
                                                    )
                                                }
                                                is String -> button.takeIf(String::isNotBlank)
                                                    ?.let { AgentEventButton(it, it) }
                                                else -> null
                                            }
                                        }
                                        when (status) {
                                            "warning", "countdown" -> _isSilenceDetected.value = true
                                            "cancelled", "expired" -> _isSilenceDetected.value = false
                                            else -> Log.w(TAG, "Ignoring ui.inactivity status '$status'")
                                        }
                                        _inactivityState.value = AgentInactivityState(
                                            status = status,
                                            seconds = data.optInt("seconds").takeIf { data.has("seconds") },
                                            buttons = parsedButtons
                                        )
                                    }.onFailure { Log.e(TAG, "Invalid ui.inactivity payload", it) }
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
                                    runCatching {
                                        val data = JSONObject(message.payload.orEmpty())
                                        _isSessionEndDetected.value = data.optString("status")
                                        _confirmEndButtons.value = parsePhraseButtons(data)
                                    }.onFailure { Log.e(TAG, "Invalid ui.confirm_end payload", it) }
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
        stopDriving()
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
                    // without the agent nobody can stop or follow a drive
                    if (it is WebSocketConnectionState.Failed || it is WebSocketConnectionState.Disconnected) {
                        stopDriving()
                    }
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
        AppLog.e(TAG, "Error: ${error.msg}")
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

    private fun upsertTranscript(data: JSONObject) {
        val text = data.optString("text").trim()
        if (text.isEmpty()) return

        val isUser = data.optString("role") == "user"
        val eventId = data.optString("id").takeIf(String::isNotBlank)
            ?: data.optString("turn").takeIf(String::isNotBlank)
                ?.let { "$it:${data.optString("role")}" }
        val message = ChatMessage(text = text, isUser = isUser, eventId = eventId)
        _chatMessages.update { current ->
            val existingIndex = eventId?.let { id ->
                current.indexOfFirst { it.eventId == id }
            } ?: -1
            if (existingIndex < 0) {
                current + message
            } else {
                current.toMutableList().apply { set(existingIndex, message) }
            }
        }
    }

    private fun readLines(value: Any?, language: String): List<String> = when (value) {
        is JSONArray -> (0 until value.length()).mapNotNull { index ->
            value.optString(index).takeIf(String::isNotBlank)
        }
        is JSONObject -> {
            val languageKey = language.substringBefore('-').lowercase(Locale.ROOT)
            val localized = value.opt(languageKey)
                ?: value.opt("en")
                ?: value.opt("ar")
            readLines(localized, language)
        }
        is String -> value.lines().filter(String::isNotBlank)
        else -> emptyList()
    }

    private fun interpolatePhrase(text: String, data: JSONObject): String {
        val values = data.optJSONObject("values") ?: return text
        var result = text
        val keys = values.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            result = result.replace("{$key}", values.optString(key))
        }
        return result
    }

    private fun parsePhraseButtons(data: JSONObject): List<ChatActionButton> {
        val buttons = data.optJSONArray("buttons") ?: return emptyList()
        return (0 until buttons.length()).mapNotNull { index ->
            val button = buttons.optJSONObject(index) ?: return@mapNotNull null
            val id = button.optString("id").trim()
            val label = button.optString("label")
                .ifBlank { button.optString("text") }
                .ifBlank { id }
                .trim()
            if (id.isBlank() || label.isBlank()) null else ChatActionButton(id, label)
        }
    }

    private fun handleAgentInput(data: JSONObject) {
        val previous = _agentInputState.value
        val voiceEnabled = data.optBoolean("voice", previous?.voiceEnabled ?: true)
        val textEnabled = data.optBoolean("text", previous?.textEnabled ?: false)
        val reason = data.optString("reason").takeIf(String::isNotBlank)
        _agentInputState.value = AgentInputState(voiceEnabled, textEnabled, reason)

        if (!voiceEnabled) {
            stopMicrophone()
        } else if ((reason == "start" || reason == "mic_back") && !_isListening.value) {
            startAudioListening()
        }
    }

    private fun handleAgentFeedback(data: JSONObject) {
        when (data.optString("status")) {
            "open" -> {
                val options = data.optJSONArray("options")
                val parsedOptions = (0 until (options?.length() ?: 0)).mapNotNull { index ->
                    val option = options?.optJSONObject(index) ?: return@mapNotNull null
                    val value = option.opt("value")?.toString()?.takeIf { it.isNotBlank() && it != "null" }
                        ?: return@mapNotNull null
                    val label = option.optString("label").ifBlank { value }
                    AgentFeedbackOption(value, label)
                }
                val show = data.optString("show").ifBlank { "after_session" }
                _feedbackPrompt.value = AgentFeedbackPrompt(
                    sessionId = data.optString("session_id").ifBlank { sessionId },
                    language = data.optString("language"),
                    show = show,
                    question = readLines(data.opt("question"), data.optString("language")),
                    options = parsedOptions,
                    acknowledgement = readLines(data.opt("ack"), data.optString("language"))
                )
                _isFeedbackOpen.value = show == "after_session"
            }
            "closed" -> {
                _feedbackPrompt.value = null
                _isFeedbackOpen.value = false
            }
            else -> Log.w(TAG, "Ignoring ui.feedback with unknown status '${data.optString("status")}'")
        }
    }

    private fun handleAgentDismiss(data: JSONObject) {
        val key = data.optString("key")
        if (key.isBlank()) {
            Log.w(TAG, "Ignoring ui.dismiss without a key")
            return
        }
        _chatMessages.update { messages -> messages.filterNot { it.eventKey == key } }
        when (key) {
            "fallback", "no_info", "not_understood", "out_of_scope", "repeated_failure",
            "product_unavailable" -> dismissFallback()
            "inactivity" -> {
                _inactivityState.value = null
                dismissSilence()
            }
        }
    }

    private fun handleAgentFallback(data: JSONObject) {
        val reason = data.optString("reason")
        when (reason) {
            "not_found", "out_of_scope" -> {
                _isRepeatedSpeech.value = false
                _fallbackQuestion.value = lastUserText
            }
            "error" -> {
                val code = data.optString("code").takeIf(String::isNotBlank)
                Log.e(TAG, "Agent fallback error${code?.let { " ($it)" }.orEmpty()}")
                if (code != "connection") {
                    _isRepeatedSpeech.value = false
                    _fallbackQuestion.value = lastUserText
                }
            }
            else -> Log.w(TAG, "Ignoring ui.fallback with unknown reason '$reason'")
        }
    }

    private fun handleAgentAcknowledgement(message: WebSocketMessage) {
        val data = runCatching { JSONObject(message.payload.orEmpty()) }.getOrNull()
        if (data == null) {
            Log.e(TAG, "Invalid ack payload")
            return
        }
        val acknowledgement = AgentAcknowledgement(
            requestId = data.optString("request_id").ifBlank { message.requestId.orEmpty() },
            status = data.optString("status"),
            event = data.optString("event")
        )
        _lastAcknowledgement.value = acknowledgement
        if (acknowledgement.status != "ok") {
            val request = acknowledgement.event.ifBlank { "request" }
            _voiceError.tryEmit("$request was not accepted (${acknowledgement.status.ifBlank { "unknown status" }})")
        } else {
            Log.d(TAG, "Request ${acknowledgement.requestId} acknowledged for ${acknowledgement.event}")
        }
    }


    // =====================================================================
    // Text to speech
    // =====================================================================

    private fun initTts(){
        if (isTtsInit || isTtsInitializing) return
        isTtsInitializing = true
        textToSpeech = TextToSpeech(context.applicationContext) { status ->
            isTtsInitializing = false
            if (status == TextToSpeech.SUCCESS) {
                val result = textToSpeech.setLanguage(Locale.US)

                isTtsInit =
                    result != TextToSpeech.LANG_MISSING_DATA &&
                            result != TextToSpeech.LANG_NOT_SUPPORTED

                if (isTtsInit) {
                    textToSpeech.setOnUtteranceProgressListener(
                        object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                Log.d(TAG, "Speech synthesis started $utteranceId")
                            }

                            override fun onDone(utteranceId: String?) {
                                utteranceId?.let { id ->
                                    ttsHandler.post { onSpeechSynthesisCompleted(id) }
                                }
                            }

                            override fun onError(utteranceId: String?) {
                                utteranceId?.let { id ->
                                    ttsHandler.post { onSpeechSynthesisFailed(id) }
                                }
                            }

                            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                                utteranceId?.let { id ->
                                    ttsHandler.post { discardSpeechSynthesis(id) }
                                }
                            }
                        }
                    )

                    pendingMessage?.let {
                        pendingMessage = null
                        val language = pendingSpeechLanguage
                        pendingSpeechLanguage = null
                        speak(it, language = language)
                    }
                } else {
                    Log.e(TAG, "English speech is not available on this device.")
                    pendingMessage = null
                }
            } else {
                Log.e(TAG, "Text-to-speech initialization failed.")
                pendingMessage = null
            }
        }
    }

    fun speak(
        message: String,
        onCompleted: () -> Unit = {},
        language: String? = null
    ) {
        if (!isTtsInit) {
            pendingMessage = message
            pendingSpeechLanguage = language
            initTts()
            return
        }

        if (!language.isNullOrBlank()) {
            val result = textToSpeech.setLanguage(Locale.forLanguageTag(language))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e(TAG, "Text-to-speech language '$language' is unavailable.")
                _voiceError.tryEmit("Speech language '$language' is unavailable on this device")
                return
            }
        }

        stopActiveTts()
        onSpeechCompleted = onCompleted
        val utteranceId = UUID.randomUUID().toString()
        val outputFile = try {
            File.createTempFile("obot-tts-", ".wav", context.cacheDir)
        } catch (exception: Exception) {
            Log.e(TAG, "Unable to create synthesized speech output file.", exception)
            onSpeakingError()
            return
        }

        activeTtsUtteranceId = utteranceId
        ttsSynthesisFiles[utteranceId] = outputFile
        val result = try {
            textToSpeech.synthesizeToFile(message, Bundle(), outputFile, utteranceId)
        } catch (exception: Exception) {
            Log.e(TAG, "Unable to synthesize speech.", exception)
            onSpeechSynthesisFailed(utteranceId)
            return
        }
        if (result == TextToSpeech.ERROR) {
            onSpeechSynthesisFailed(utteranceId)
        }
    }

    fun toggleSound() {
        val soundEnabled = !_isSoundEnabled.value
        _isSoundEnabled.value = soundEnabled
        agentPlayer.setMuted(!soundEnabled)
        ttsAudioPlayer.setMuted(!soundEnabled)
    }

    private fun onSpeechSynthesisCompleted(utteranceId: String) {
        val outputFile = ttsSynthesisFiles.remove(utteranceId) ?: return
        if (utteranceId != activeTtsUtteranceId) {
            outputFile.delete()
            return
        }

        ttsAudioPlayer.play(
            file = outputFile,
            onCompleted = {
                if (activeTtsUtteranceId == utteranceId) {
                    activeTtsUtteranceId = null
                    onSpeakingCompleted()
                }
            },
            onError = { exception ->
                if (activeTtsUtteranceId == utteranceId) {
                    activeTtsUtteranceId = null
                    Log.e(TAG, "Unable to play synthesized speech.", exception)
                    onSpeakingError()
                }
            }
        )
    }

    private fun onSpeechSynthesisFailed(utteranceId: String) {
        ttsSynthesisFiles.remove(utteranceId)?.delete()
        if (activeTtsUtteranceId == utteranceId) {
            activeTtsUtteranceId = null
            Log.e(TAG, "Speech synthesis failed for utterance $utteranceId.")
            onSpeakingError()
        }
    }

    private fun discardSpeechSynthesis(utteranceId: String) {
        ttsSynthesisFiles.remove(utteranceId)?.delete()
        if (activeTtsUtteranceId == utteranceId) activeTtsUtteranceId = null
    }

    private fun stopActiveTts() {
        activeTtsUtteranceId = null
        if (::textToSpeech.isInitialized) textToSpeech.stop()
        ttsSynthesisFiles.values.forEach { it.delete() }
        ttsSynthesisFiles.clear()
        ttsAudioPlayer.stop()
    }

    private fun interruptSpeechPlayback() {
        onSpeechCompleted = null
        pendingMessage = null
        pendingSpeechLanguage = null
        stopActiveTts()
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

        val previousJob = stoppingJob
        listeningJob = viewModelScope.launch(SupervisorJob() + Dispatchers.IO) {

            if (SpeechMode.useRobotSdk) {
                // a capture that is still stopping must not stop the new one
                withContext(NonCancellable) { previousJob?.join() }
                ensureActive()
                recordFromRobot()
                return@launch
            }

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
                while (isActive) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    Log.d(TAG,"buffer: $buffer")
                    if (read > 0) {
                        handleMicrophoneChunk(buffer, read)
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

    /** Level, "Listening" status and streaming for one chunk of either microphone. */
    private suspend fun handleMicrophoneChunk(buffer: ShortArray, read: Int) {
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

    /**
     * The robot's microphone (Robot SDK), feeding the same handling as Android's AudioRecord.
     * Returns only when listening is stopped or the capture fails.
     */
    private suspend fun recordFromRobot() {
        try {
            OoredooApp.sdkState.first { it == SdkState.Ready }
            coroutineScope {
                // collecting starts before the capture, so the first words are not missed
                launch(start = CoroutineStart.UNDISPATCHED) {
                    val pending = ByteArrayOutputStream()
                    var receivedBytes = 0
                    var countedSince = SystemClock.elapsedRealtime()

                    RobotSDK.audioCapture.audioStream().collect { pcm ->
                        pending.write(pcm)
                        receivedBytes += pcm.size

                        // about 48000 bytes per second = 24 kHz, 32000 = 16 kHz (wrong for the server)
                        val elapsed = SystemClock.elapsedRealtime() - countedSince
                        if (elapsed >= MIC_RATE_LOG_MS) {
                            AppLog.d(TAG, "Robot microphone: ${receivedBytes * 1000L / elapsed} bytes per second")
                            receivedBytes = 0
                            countedSince += elapsed
                        }

                        if (pending.size() >= ROBOT_CHUNK_BYTES) {
                            // 16-bit little-endian PCM
                            val samples = ShortArray(pending.size() / 2)
                            ByteBuffer.wrap(pending.toByteArray()).order(ByteOrder.LITTLE_ENDIAN)
                                .asShortBuffer().get(samples)
                            pending.reset()
                            handleMicrophoneChunk(samples, samples.size)
                        }
                    }
                }

                RobotSDK.audioCapture.startCapture(AudioConfig(sampleRate = sampleRate)).getOrThrow()
                _isListening.value = true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            AppLog.e(TAG, "Robot microphone failed", e)
            _voiceError.tryEmit(context.getString(R.string.voice_mic_start_failed))
        } finally {
            withContext(NonCancellable) {
                runCatching { RobotSDK.audioCapture.stopCapture().getOrThrow() }
                    .onFailure { AppLog.e(TAG, "Could not stop the robot microphone", it) }
            }
            // only reset when a newer recording has not been started in the meantime
            if (listeningJob === currentCoroutineContext().job) {
                _isListening.value = false
                _audioLevel.value = 0f
                _isVoiceDetected.value = false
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
        listeningJob?.let {
            it.cancel()
            stoppingJob = it
        }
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

    /**
     * Stops speech recognition and recording, and returns once the recorder is released.
     * False when that did not happen in time. Android does not confirm the recognizer's release,
     * it runs in another process; it is created again when next needed.
     */
    suspend fun releaseMicrophone(): Boolean {
        stopIdleSpeechRecognition()
        speechRecognizer?.destroy()
        speechRecognizer = null
        stopMicrophone()
        val released = withTimeoutOrNull(MIC_RELEASE_TIMEOUT_MS) {
            stoppingJob?.join()
            true
        } ?: false
        return released && audioRecord == null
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

    /** A button of a server phrase / dialog was pressed (continue, keep_chatting, end_session ...). */
    fun sendButton(id: String, event: String = "") {
        sendAgentRequest(
            WebSocketMessage(
                event = event.ifEmpty { SEND_BUTTON_PRESS },
                payload = JSONObject().put("id", id).toString(),
                requestId = UUID.randomUUID().toString()
            )
        )
    }

    /* Every touch on the booth is reported, so the agent knows what the visitor did by hand.
       [route] is the route after the touch. */
    fun sendBoothTouch(action: String, destination: String? = null, route: List<String>? = null) {
        val payload = JSONObject().put("action", action)
        destination?.let { payload.put("destination", it) }
        route?.let { payload.put("route", JSONArray(it)) }
        if (_connectionState.value !is WebSocketConnectionState.Connected) {
            // no connection error for the visitor: the screen works without it
            AppLog.d(BOOTH_LOG, "Touch not sent, not connected: $payload")
            return
        }
        AppLog.d(BOOTH_LOG, "Touch sent: $payload")
        sendAgentRequest(
            WebSocketMessage(
                event = SCREEN_BOOTH_TOUCH,
                payload = payload.toString(),
                requestId = UUID.randomUUID().toString()
            )
        )
    }

    fun sendPlanSelected(name: String, source: String) {
        skipSectionCards = false
        sendAgentRequest(
            WebSocketMessage(
                event = SCREEN_PLAN_SELECTED,
                payload = JSONObject()
                    .put("name", name)
                    .put("source", source)
                    .toString(),
                requestId = UUID.randomUUID().toString()
            )
        )
    }

    fun requestSessionEnd() {
        sendAgentRequest(
            WebSocketMessage(
                event = SESSION_END_REQUEST,
                payload = JSONObject().put("confirmed", false).toString(),
                requestId = UUID.randomUUID().toString()
            )
        )
    }

    private fun sendAgentRequest(message: WebSocketMessage) {
        if (_connectionState.value !is WebSocketConnectionState.Connected) {
            _voiceError.tryEmit(context.getString(R.string.voice_connection_lost))
            return
        }
        viewModelScope.launch {
            when (val result = sendMessageUseCase(SendMessageUseCase.Params(message))) {
                is Result.Error -> showError(result.error)
                is Result.Success -> if (!result.data) {
                    Log.w(TAG, "WebSocket request ${message.event} was not sent")
                    _voiceError.tryEmit(context.getString(R.string.voice_connection_lost))
                }
            }
        }
    }

    override fun onCleared() {
        LanguageManager.onLanguageChanged = null
        agentPlayer.release()
        stopActiveTts()
        if (::textToSpeech.isInitialized) textToSpeech.shutdown()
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
//                    AppLog.e(TAG, "Speech recognition is unavailable")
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
