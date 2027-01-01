package com.ooredoo_robot_app.ui.booths

import androidx.activity.ComponentActivity
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.core.content.ContextCompat
import com.ooredoo_robot_app.ui.components.booth_navigation.MapLocation
import com.ooredoo_robot_app.ui.robot.BoothMapCalibration
import com.ooredoo_robot_app.ui.robot.positionSource
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.ui.VoiceCommandViewModel
import com.ooredoo_robot_app.ui.components.ProductServicesEnquiries
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothCatalog
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothMapHeight
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothMapWidth
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothChatSheet
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothExploreContent
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothRouteState
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothStep
import com.ooredoo_robot_app.ui.components.booth_navigation.DestinationDetailsSheet
import com.ooredoo_robot_app.ui.components.booth_navigation.ReadyToFollowContent
import com.ooredoo_robot_app.ui.components.booth_navigation.ReplaceRouteDialog
import com.ooredoo_robot_app.ui.components.booth_navigation.ResumeGuidanceDialog
import com.ooredoo_robot_app.ui.components.booth_navigation.SafetyTipsRow
import com.ooredoo_robot_app.ui.rememberAudioListening
import com.ooredoo_robot_app.ui.robot.DriveStatus
import com.ooredoo_robot_app.utils.PreviewDimen
import com.ooredoo_robot_app.utils.SpeechMode

/**
 * Journey 2, booth navigation: planning the tour ("Explore our booth", then "Ready to follow me?")
 * inside the same header, chat and voice footer as the Services screen.
 * The chat does not expand here, "View chat" opens it in a sheet.
 */
@Composable
fun BoothNavigationScreen(
    onBack: () -> Unit,
    onHomeClick: () -> Unit,
    onEndConversation: () -> Unit,
    // Activity-scoped: the route is kept when the visitor leaves the screen
    boothViewModel: BoothNavigationViewModel =
        viewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity),
    // Activity-scoped: the same instance (socket + listening state) Home uses.
    voiceCommandViewModel: VoiceCommandViewModel =
        hiltViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)
) {
    val state by boothViewModel.uiState.collectAsStateWithLifecycle()

    /* Voice and chat */
    val connectionState by voiceCommandViewModel.connectionState.collectAsStateWithLifecycle()
    val isListening by voiceCommandViewModel.isListening.collectAsStateWithLifecycle()
    val isSoundEnabled by voiceCommandViewModel.isSoundEnabled.collectAsStateWithLifecycle()
    val agentInputState by voiceCommandViewModel.agentInputState.collectAsStateWithLifecycle()
    // read lazily so only the waveform redraws when the level changes
    val audioLevel = voiceCommandViewModel.audioLevel.collectAsStateWithLifecycle()
    val botStatus by voiceCommandViewModel.botStatus.collectAsStateWithLifecycle()
    val chatMessages by voiceCommandViewModel.chatMessages.collectAsStateWithLifecycle()
    val suggestions by voiceCommandViewModel.suggestions.collectAsStateWithLifecycle()
    val recognizedText by voiceCommandViewModel.recognizedText.collectAsStateWithLifecycle()
    val startAudioListening = rememberAudioListening(voiceCommandViewModel, connectOnStart = true)

    var localShowInputText by rememberSaveable { mutableStateOf(false) }
    var inputModeOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(agentInputState) { inputModeOverride = null }
    val showInputText = inputModeOverride ?: agentInputState?.textEnabled ?: localShowInputText

    var showChat by rememberSaveable { mutableStateOf(false) }

    /* Robot guidance, also when it was asked for by voice */
    val guidance by voiceCommandViewModel.guidance.collectAsStateWithLifecycle()
    val robotAt by voiceCommandViewModel.robotAt.collectAsStateWithLifecycle()
    val visitedBooths by voiceCommandViewModel.visitedBooths.collectAsStateWithLifecycle()
    LaunchedEffect(guidance.stops) {
        val ids = guidance.stops.mapNotNull { BoothCatalog.findByName(it)?.id }
        if (ids.isNotEmpty()) boothViewModel.update { follow(ids) }
    }

    /* Places asked about by voice. Declared after the two effects above, so it wins on arrival. */
    val shownDestinations by voiceCommandViewModel.shownDestinations.collectAsStateWithLifecycle()
    LaunchedEffect(shownDestinations) {
        if (shownDestinations.isNotEmpty()) {
            val ids = shownDestinations.mapNotNull { BoothCatalog.findByName(it)?.id }
            boothViewModel.update { show(ids) }
            voiceCommandViewModel.onDestinationsShown()
        }
    }

    // once per visit: a route left from earlier is offered again
    var isReturnChecked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!isReturnChecked) {
            // nothing to resume while the robot is guiding
            if (!guidance.isActive) boothViewModel.update { onReturn() }
            // it counts as a tap for the agent, which would cut off its answer to a voice request
            if (voiceCommandViewModel.shownDestinations.value.isEmpty()) {
                voiceCommandViewModel.requestBoothRecommendations()
            }
            isReturnChecked = true
        }
    }

    BackHandler(enabled = state.canGoBack) { boothViewModel.update { back() } }
    // declared last, so Back closes the chat first
    BackHandler(enabled = showChat) { showChat = false }

    Box(modifier = Modifier.fillMaxSize()) {
        ProductServicesEnquiries(
            title = boothTitle(state.step),
            subtitle = boothSubtitle(state.step),
            showBack = false,
            chatExpandable = false,
            onViewChat = { showChat = true },
            isObotExpanded = false,
            footerTitle = if (isListening) stringResource(botStatus.labelRes) else stringResource(R.string.footer_tap_to_speak),
            footerSubtitle = if (isListening) stringResource(R.string.footer_tap_to_stop)
            else stringResource(R.string.footer_speak_subtitle),
            connectionState = connectionState,
            isListening = isListening,
            isSoundEnabled = isSoundEnabled,
            isVoiceInputEnabled = agentInputState?.voiceEnabled ?: true,
            showInputText = showInputText,
            audioLevel = { audioLevel.value },
            botStatus = botStatus,
            chatMessages = chatMessages,
            watchOnPhone = false,
            recognizedText = recognizedText,
            onSpeakClick = startAudioListening,
            onStopClick = { voiceCommandViewModel.stopAudioListening(closeWebSocketCOnnection = false, onResult = {}) },
            onSoundClick = voiceCommandViewModel::toggleSound,
            onTypeClick = {
                val enableText = !showInputText
                localShowInputText = enableText
                inputModeOverride = enableText
                if (enableText) voiceCommandViewModel.sendButton("type_instead")
            },
            onMessageSend = voiceCommandViewModel::sendTypedMessage,
            onPhraseButtonClick = { id -> voiceCommandViewModel.sendButton(id) },
            onEndConversation = onEndConversation,
            onStartSpeechRecognition = {
                /* Android speech recognition (dev and qa only) */
                if (!SpeechMode.useRobotSdk) voiceCommandViewModel.startSpeechRecognition()
            },
            onVideoQrClick = {},
            onBack = onBack,
            onHomeClick = onHomeClick
        ) {
            BoothNavigationBody(
                state = state,
                onChange = boothViewModel::update,
                location = rememberMapLocation(),
                visitedIds = visitedBooths.mapNotNull { BoothCatalog.findByName(it)?.id },
                blockedId = guidance.destination
                    ?.takeIf { guidance.status == DriveStatus.Blocked }
                    ?.let { BoothCatalog.findByName(it)?.id },
                hereId = robotAt?.let { BoothCatalog.findByName(it)?.id }
            )
        }

        if (showChat) {
            BoothChatSheet(
                title = stringResource(R.string.booth_chat_with_obot),
                messages = chatMessages,
                suggestions = suggestions.map { it.text },
                onSuggestionClick = { text ->
                    suggestions.firstOrNull { it.text == text }?.let(voiceCommandViewModel::selectSuggestion)
                },
                onSpeakClick = startAudioListening,
                onClose = { showChat = false }
            )
        }
    }

    BoothCatalog.find(state.detailsId)?.let { destination ->
        DestinationDetailsSheet(
            destination = destination,
            onDismiss = { boothViewModel.update { copy(detailsId = null) } }
        )
    }

    if (state.confirmFullTour) {
        ReplaceRouteDialog(
            onReplace = { boothViewModel.update { startFullTour(allBoothIds) } },
            onKeep = { boothViewModel.update { copy(confirmFullTour = false) } }
        )
    }

    if (state.showResumePrompt) {
        ResumeGuidanceDialog(
            onContinue = { boothViewModel.update { continueTour() } },
            onStartNewTour = { boothViewModel.update { startNewTour() } }
        )
    }
}

/**
 * Robot marker of the map. On dev builds the tester taps "Set my position", then where they
 * stand, then something they are facing.
 */
@Composable
private fun rememberMapLocation(): MapLocation {
    val context = LocalContext.current
    val source = remember { positionSource(context) }
    // the step sensor only reports when listened to after the permission was given
    var permissionAnswers by remember { mutableIntStateOf(0) }
    val positions = remember(source, permissionAnswers) { source.positions() }
    val position by positions.collectAsStateWithLifecycle(initialValue = null)
    // a position outside the map is no known place on it
    val pixel = position?.let(BoothMapCalibration::toPixel)
        ?.takeIf { it.x in 0f..BoothMapWidth && it.y in 0f..BoothMapHeight }
    if (!source.needsCalibration) return MapLocation(position = pixel)

    var isSetting by remember { mutableStateOf(false) }
    var here by remember { mutableStateOf<Offset?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        isSetting = it
        permissionAnswers++
    }
    val start = {
        here = null
        val permission = source.permission
        if (permission == null ||
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        ) {
            isSetting = true
        } else {
            permissionLauncher.launch(permission)
        }
    }
    return MapLocation(
        position = here ?: pixel,
        buttonLabel = stringResource(
            when {
                !source.isSupported -> R.string.booth_locate_unsupported
                !isSetting -> R.string.booth_locate_set
                here == null -> R.string.booth_locate_here
                else -> R.string.booth_locate_facing
            }
        ),
        onButtonClick = { if (source.isSupported) start() },
        moveLabel = if (source.canMoveByHand) stringResource(R.string.booth_locate_move) else null,
        onMoveClick = {
            here = null
            isSetting = false
            source.moveToNextSpot()
        },
        onMapPoint = if (!isSetting) null else { point ->
            val first = here
            if (first == null) {
                here = point
            } else {
                source.calibrate(
                    BoothMapCalibration.toMetres(first),
                    BoothMapCalibration.toMetres(point)
                )
                here = null
                isSetting = false
            }
        }
    )
}

private val allBoothIds get() = BoothCatalog.destinations.map { it.id }

@Composable
private fun boothTitle(step: BoothStep) = stringResource(
    if (step == BoothStep.Explore) R.string.booth_explore_title else R.string.booth_ready_title
).uppercase()

@Composable
private fun boothSubtitle(step: BoothStep) =
    if (step == BoothStep.Explore) stringResource(R.string.booth_explore_subtitle) else ""

/** What is shown between the title and the chat, for the current step. */
@Composable
private fun BoothNavigationBody(
    state: BoothRouteState,
    onChange: (BoothRouteState.() -> BoothRouteState) -> Unit,
    location: MapLocation = MapLocation(),
    visitedIds: List<String> = emptyList(),
    blockedId: String? = null,
    hereId: String? = null
) {
    when (state.step) {
        BoothStep.Explore -> BoothExploreContent(
            state = state,
            destinations = BoothCatalog.destinations,
            onDestinationClick = { id -> onChange { preview(id) } },
            onListToggle = { show -> onChange { copy(showList = show, previewId = null) } },
            onAddClick = { id -> onChange { addToRoute(id) } },
            onRemoveClick = { id -> onChange { removeFromRoute(id) } },
            onDetailsClick = { id -> onChange { copy(detailsId = id) } },
            onClosePreview = { onChange { closePreview() } },
            onCloseRoutePanel = { onChange { closeRoutePanel() } },
            onStartNavigation = { onChange { reviewRoute() } },
            onFullTourClick = { onChange { requestFullTour(allBoothIds) } },
            onRecommendedClick = { onChange { openRecommended() } },
            onCloseRecommended = { onChange { closeRecommended() } },
            onStartRecommended = { onChange { startRecommended(BoothCatalog.recommendedIds) } },
            location = location,
            visitedIds = visitedIds,
            blockedId = blockedId,
            hereId = hereId
        )

        BoothStep.Ready -> Column(verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.lg)) {
            SafetyTipsRow()
            ReadyToFollowContent(
                stops = state.route.mapNotNull(BoothCatalog::find),
                speed = state.speed,
                videoUrl = null, // FIXME: the approved safety video is not supplied yet
                onMove = { from, to -> onChange { moveStop(from, to) } },
                onSpeedChange = { speed -> onChange { copy(speed = speed) } },
                onStartClick = {}, // FIXME: robot guidance is the next step
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BoothNavigationSample(state: BoothRouteState) {
    Ooredoo_Robot_AppTheme {
        ProductServicesEnquiries(
            title = boothTitle(state.step),
            subtitle = boothSubtitle(state.step),
            showBack = false,
            chatExpandable = false,
            isObotExpanded = false,
            showInputText = false,
            chatMessages = emptyList(),
            watchOnPhone = false,
            recognizedText = "",
            onStartSpeechRecognition = {},
            onVideoQrClick = {},
            onHomeClick = {}
        ) {
            BoothNavigationBody(state = state, onChange = {})
        }
    }
}

@Preview(name = "Explore our booth", device = PreviewDimen.device)
@Composable
private fun ExploreScreenPreview() = BoothNavigationSample(BoothRouteState())

@Preview(name = "Ready to follow me", device = PreviewDimen.device)
@Composable
private fun ReadyScreenPreview() = BoothNavigationSample(
    BoothRouteState().startRecommended(BoothCatalog.recommendedIds)
)
