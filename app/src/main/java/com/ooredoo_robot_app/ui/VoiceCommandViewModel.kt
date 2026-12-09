package com.ooredoo_robot_app.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.csjbot.sdk.core.RobotSDK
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
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.SendMessageUseCase
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result
import com.ooredoo_robot_app.navigation.Screen
import com.ooredoo_robot_app.ui.components.AppLanguages
import com.ooredoo_robot_app.ui.components.ChatMessage
import com.ooredoo_robot_app.utils.LanguageManager
import com.ooredoo_robot_app.utils.OoredooAppConstants
import com.ooredoo_robot_app.utils.OoredooAppConstants.ACTION
import com.ooredoo_robot_app.utils.OoredooAppConstants.ALL_SERVICES
import com.ooredoo_robot_app.utils.OoredooAppConstants.CHANGE_LANGUAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_ACTION
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_NAVIGATE
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_SENDING_MESSAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_SERVER_MESSAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.HOME
import com.ooredoo_robot_app.utils.OoredooAppConstants.LANGUAGE
import com.ooredoo_robot_app.utils.OoredooAppConstants.PLAN
import com.ooredoo_robot_app.utils.OoredooAppConstants.PLANS
import com.ooredoo_robot_app.utils.OoredooAppConstants.SCREEN
import com.ooredoo_robot_app.utils.OoredooAppConstants.STATUS_FAILED
import com.ooredoo_robot_app.utils.OoredooAppConstants.STATUS_OK
import com.ooredoo_robot_app.utils.SpeechToTextUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject

@HiltViewModel
class VoiceCommandViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    private val getVoiceCommandDestination: GetVoiceCommandDestinationUseCase,
    private val connectUseCase: ConnectUseCase,
    private val disconnectUseCase: DisconnectUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val observeConnectionStateUseCase: ObserveConnectionStateUseCase,
    private val observeMessagesUseCase: ObserveMessagesUseCase
) : BaseViewModel<BaseUiState>(){


    override fun createInitialState() = BaseUiState.Idle
    private val _destinationChannel = Channel<VoiceCommandDestination>(Channel.BUFFERED)
    val destinations = _destinationChannel.receiveAsFlow()


    /* Speech Recognition */

    var keepListening = true

    /** True while the robot is listening. Shared by every screen so the footer stays in sync. */
    private val _isListening = MutableStateFlow(false)
    val isListening = _isListening.asStateFlow()

    private var speechRecognizer =
        SpeechRecognizer.createSpeechRecognizer(context)
    private val _recognizedText = MutableStateFlow("")
    val recognizedText = _recognizedText.asStateFlow()

    var isTtsInit = false
    private var pendingMessage: String? = null

    private lateinit var textToSpeech: TextToSpeech


    init{
        speechRecognizer.setRecognitionListener(object: RecognitionListener{
            override fun onBeginningOfSpeech() {

            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                /* When user stops speaking, then we will send recognized message to server. */

            }

            override fun onError(error: Int) {
                _recognizedText.value = "Error: $error"
                Log.e(TAG,"$error")
                if(keepListening){
                    startListening()
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}

            override fun onPartialResults(partialResults: Bundle?) {}

            override fun onReadyForSpeech(params: Bundle?) {}

            override fun onResults(results: Bundle?) {
                _recognizedText.value = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull().orEmpty()
                Log.d(TAG, _recognizedText.value)

                if(_recognizedText.value.isNotBlank()){
                    launch {
                        when (val result = sendMessageUseCase(SendMessageUseCase.Params(
                            WebSocketMessage(
                                event = EVENT_SENDING_MESSAGE,
                                payload = """{"message": "${_recognizedText.value}"}""",
                            )
                        ))) {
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
                }
                if(keepListening){
                    startListening()
                }
            }

            override fun onRmsChanged(rmsdB: Float) {}

        })

        initTts()
    }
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

    /* Web socket, shared by every screen through this activity-scoped ViewModel. */

    private val _connectionState =
        MutableStateFlow<WebSocketConnectionState>(WebSocketConnectionState.Disconnected)

    /** Live web socket connection state, also reflects drops after connecting. */
    val connectionState: StateFlow<WebSocketConnectionState> = _connectionState.asStateFlow()

    private val _uiState = MutableStateFlow<BaseUiState>(BaseUiState.Idle)

    /** Outcome of the last connect/disconnect/send action, for button feedback. */
//    val uiState: StateFlow<BaseUiState> = _uiState.asStateFlow()


    private val _latestMessage = MutableStateFlow<WebSocketMessage?>(null)

    /** Most recent message received from the server, null until one arrives. */
    val latestMessage: StateFlow<WebSocketMessage?> = _latestMessage.asStateFlow()


    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages = _chatMessages

    private var messagesJob: Job? = null

    init {
        observeConnectionState()
    }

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
    private suspend fun connectWebSocket(): Boolean {
        _uiState.value = BaseUiState.Loading

        when (val result = connectUseCase(ConnectUseCase.Params())) {
            is Result.Error -> showError(result.error)
            is Result.Success -> when (val state = result.data) {
                WebSocketConnectionState.Connected -> {
                    _uiState.value = BaseUiState.Success(STATUS_OK, "Connected", state)
                    // Start listening only once the connection is established.

                    /* Microphone will be enabled if connection is successfully established. */
                    startCollectingMessages()
                    sendHelloMessage()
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
                event = EVENT_SENDING_MESSAGE,
                // JSONObject escapes quotes and new lines in the typed text
                payload = JSONObject().put("message", message).toString()
            )
            when (val result = sendMessageUseCase(SendMessageUseCase.Params(request))) {
                is Result.Error -> showError(result.error)
                is Result.Success -> {
                    _uiState.value = if (result.data) {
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
        messagesJob?.cancel()
        when (val result = observeMessagesUseCase(ObserveMessagesUseCase.Params())) {
            is Result.Success -> messagesJob = viewModelScope.launch {
                result.data
                    .catch { Log.e(TAG, "Message stream failed", it) }
                    .collect { message ->
                        Log.d(TAG, "Message received: $message")
                        _latestMessage.value = message
                        /* Here when message is recieved we will check if it is out of the following
                        * 1. Screen Navigation
                        * 2. Just Simple Message to speak.
                        * 3. Do any action.
                        *  */



                        when{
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
                                    HOME -> VoiceCommandDestination.HOME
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
            is Result.Error -> Log.e(TAG, "Could not observe messages: ${result.error.msg}")
        }
    }

    private fun stopCollectingMessages() {
        messagesJob?.cancel()
        messagesJob = null
        _latestMessage.value = null
    }

    private fun observeConnectionState() {
        viewModelScope.launch {
            when (val result = observeConnectionStateUseCase(ObserveConnectionStateUseCase.Params())) {
                is Result.Success -> result.data.collect {
                    _connectionState.value = it
                    // socket dropped: stop listening on whatever screen is open
                    if (it is WebSocketConnectionState.Disconnected) stopListening()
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

    override fun onCleared() {
        messagesJob?.cancel()
        super.onCleared()
    }

    private companion object {
        const val TAG = "VoiceCommandViewModel"
        const val REQUIRED_STABLE_PARTIALS = 2
    }




    fun startListening(){
        keepListening = true
        _isListening.value = true
        launch {
            try{
                if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                    Log.e(TAG, "Speech recognition is unavailable")
                    return@launch
                }
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                }
                speechRecognizer.startListening(intent)
//                RobotSDK.asr.startListening() //FIXME by uncommenting the code.
//                if(
//                    RobotSDK.speech.isInitialized
//                ) {
//                    RobotSDK.asr.startListening()
//                }else {
//
//                }
            }catch (e: Exception){
                Log.e(TAG,"${e.message} ${e.cause}")
            }
        }
    }

    fun stopListening(){
        keepListening = false
        _isListening.value = false
        launch {
            try {
                speechRecognizer.stopListening()
//                keepListening = false
//                RobotSDK.asr.stopListening()//FIXME by uncommenting the code
            }catch (e: Exception){
                Log.e(TAG, "${e.message}")
            }
        }
    }

    private fun initTts(){
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = textToSpeech.setLanguage(Locale.US)

                isTtsInit =
                    result != TextToSpeech.LANG_MISSING_DATA &&
                            result != TextToSpeech.LANG_NOT_SUPPORTED

                if (isTtsInit) {
                    pendingMessage?.let {
                        speak(it)
                        pendingMessage = null
                    }
                }
            }
        }
    }

    private fun speak(message: String) {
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

    fun setChatMessages(msg: String, isUser: Boolean){
        _chatMessages.update { currentMsg ->
            currentMsg + ChatMessage(
                text = msg,
                isUser = isUser
            )
        }
    }
}
