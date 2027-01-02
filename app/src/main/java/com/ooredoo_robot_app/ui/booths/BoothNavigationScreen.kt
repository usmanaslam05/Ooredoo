package com.ooredoo_robot_app.ui.booths

import com.ooredoo_robot_app.ui.components.booth_navigation.legPath
import com.ooredoo_robot_app.ui.components.booth_navigation.RobotStart
import com.ooredoo_robot_app.ui.components.booth_navigation.GuidanceScenarioContent
import com.ooredoo_robot_app.ui.components.booth_navigation.GuidanceScenario
import com.ooredoo_robot_app.ui.components.booth_navigation.CancelGuidanceDialog
import com.ooredoo_robot_app.logging.AppLog
import android.widget.Toast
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
import com.ooredoo_robot_app.ui.components.booth_navigation.NoRecommendationDialog
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothDestination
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
    val boothAlert by voiceCommandViewModel.boothAlert.collectAsStateWithLifecycle()
    var showCancel by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    /* No editing in motion: the change is refused and the visitor is told why */
    val refuseEdit = {
        AppLog.d("Booth", "Route change refused, guidance is underway")
        Toast.makeText(context, R.string.booth_guidance_locked, Toast.LENGTH_LONG).show()
    }
    val isRefused: (BoothRouteState.() -> BoothRouteState) -> Boolean = { change ->
        val current = boothViewModel.uiState.value
        voiceCommandViewModel.guidance.value.isUnderway && current.isRouteEdit(current.change())
    }
    LaunchedEffect(guidance.stops) {
        val ids = guidance.stops.mapNotNull { BoothCatalog.findByName(it)?.id }
        if (ids.isNotEmpty()) {
            // a tour can leave out booths of the other robot, the visitor is told
            val left = boothViewModel.uiState.value.route - ids.toSet()
            if (guidance.isTour && left.isNotEmpty()) {
                val names = left.mapNotNull { BoothCatalog.find(it)?.nameRes }.joinToString { context.getString(it) }
                AppLog.d("Booth", "Not on this tour: $left")
                Toast.makeText(context, context.getString(R.string.booth_stops_skipped, names), Toast.LENGTH_LONG).show()
            }
            boothViewModel.update { follow(ids) }
        }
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

    /* Recommended tour: only booths of the map, in the agent's order */
    val recommendedBooths by voiceCommandViewModel.recommendedBooths.collectAsStateWithLifecycle()
    val recommendationReasons by voiceCommandViewModel.recommendationReasons.collectAsStateWithLifecycle()
    val isTourOffered by voiceCommandViewModel.isTourOffered.collectAsStateWithLifecycle()
    val recommended = recommendedBooths.mapNotNull { BoothCatalog.findByName(it) }.distinct()

    // once per visit: a route left from earlier is offered again
    var isReturnChecked by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!isReturnChecked) {
            // nothing to resume while the robot is guiding
            if (!guidance.isActive) boothViewModel.update { onReturn() }
            // it counts as a tap for the agent, which would cut off its answer to a voice request
            if (voiceCommandViewModel.shownDestinations.value.isEmpty() &&
                voiceCommandViewModel.routeCommands.value.isEmpty() &&
                !voiceCommandViewModel.isTourOffered.value
            ) {
                voiceCommandViewModel.requestBoothRecommendations()
            }
            isReturnChecked = true
        }
    }

    /* Asked for by voice. Declared after the effect above, so it wins on arrival. */
    LaunchedEffect(isTourOffered) {
        if (isTourOffered) {
            boothViewModel.update { openRecommended() }
            voiceCommandViewModel.onTourOfferShown()
        }
    }

    /* Route changes asked for by voice, also declared after the return check */
    val routeCommands by voiceCommandViewModel.routeCommands.collectAsStateWithLifecycle()
    LaunchedEffect(routeCommands) {
        if (routeCommands.isNotEmpty()) {
            routeCommands.forEach { command ->
                val ids = command.destinations.mapNotNull { BoothCatalog.findByName(it)?.id }
                val current = boothViewModel.uiState.value
                if (voiceCommandViewModel.guidance.value.isUnderway &&
                    current.isRouteEdit(current.applyVoice(command.action, ids))
                ) {
                    refuseEdit()
                } else {
                    boothViewModel.update { applyVoice(command.action, ids) }
                }
            }
            voiceCommandViewModel.onRouteCommandsApplied(routeCommands)
        }
    }

    /* Called after the change, so the report carries the resulting route */
    val onTouch: (String, String?) -> Unit = { action, id ->
        voiceCommandViewModel.sendBoothTouch(
            action = action,
            destination = id?.let { BoothCatalog.find(it)?.robotName },
            route = boothViewModel.uiState.value.route.mapNotNull { BoothCatalog.find(it)?.robotName }
        )
    }

    BackHandler(enabled = state.canGoBack) {
        boothViewModel.update { back() }
        onTouch("back", null)
    }
    // declared last, so Back closes the chat first
    BackHandler(enabled = showChat) { showChat = false }

    val alertStops = boothAlert?.stops.orEmpty().mapNotNull { BoothCatalog.findByName(it) }

    Box(modifier = Modifier.fillMaxSize()) {
        ProductServicesEnquiries(
            // the movement screens have their own headline
            title = if (alertStops.isEmpty()) boothTitle(state.step) else "",
            subtitle = if (alertStops.isEmpty()) boothSubtitle(state.step) else "",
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
            onBack = {
                onTouch("back", null)
                onBack()
            },
            onHomeClick = {
                onTouch("home", null)
                onHomeClick()
            }
        ) {
            val alert = boothAlert
            if (alert != null && alertStops.isNotEmpty()) {
                val isEnded = alert.scenario == GuidanceScenario.Ended
                val visited = alert.visitedCount.coerceIn(0, alertStops.lastIndex)
                // halfway along the current leg, the map has no live position of the robot yet
                val leg = legPath(alertStops.getOrNull(visited - 1)?.id, alertStops[visited].id)
                GuidanceScenarioContent(
                    scenario = alert.scenario,
                    stops = alertStops,
                    visitedCount = visited,
                    robotPosition = leg.getOrNull(leg.size / 2) ?: RobotStart,
                    onPrimaryClick = {
                        when (alert.scenario) {
                            is GuidanceScenario.Blocked -> {
                                voiceCommandViewModel.requestBoothAssistance()
                                onTouch("request_assistance", null)
                            }
                            is GuidanceScenario.Cleared -> {
                                voiceCommandViewModel.dismissBoothAlert()
                                onTouch("resume_now", null)
                            }
                            GuidanceScenario.NeedsHelp -> {
                                voiceCommandViewModel.continueGuidance()
                                onTouch("continue_guidance", null)
                            }
                            GuidanceScenario.Ended -> {
                                voiceCommandViewModel.dismissBoothAlert()
                                onTouch("explore_destinations", null)
                            }
                        }
                    },
                    // no selfie screen yet, so nothing second once guidance has ended
                    onSecondaryClick = if (isEnded) null else ({ showCancel = true })
                )
            } else BoothNavigationBody(
                // the panel holds "End guidance", it stays while the robot is guiding
                state = if (guidance.isUnderway) state.copy(isRoutePanelVisible = true) else state,
                onChange = { change ->
                    if (isRefused(change)) refuseEdit() else boothViewModel.update(change)
                },
                isRefused = isRefused,
                onEndGuidance = if (!guidance.isUnderway) null else ({ showCancel = true }),
                location = rememberMapLocation(),
                visitedIds = visitedBooths.mapNotNull { BoothCatalog.findByName(it)?.id },
                blockedId = guidance.destination
                    ?.takeIf { guidance.status == DriveStatus.Blocked }
                    ?.let { BoothCatalog.findByName(it)?.id },
                hereId = robotAt?.let { BoothCatalog.findByName(it)?.id },
                recommended = recommended,
                recommendationReasons = recommendationReasons.mapNotNull { (name, reason) ->
                    BoothCatalog.findByName(name)?.let { it.id to reason }
                }.toMap(),
                onRecommendedClick = {
                    // asked again, the answer may have come before anything was talked about
                    if (recommended.isEmpty()) voiceCommandViewModel.requestBoothRecommendations()
                    boothViewModel.update { openRecommended() }
                    onTouch("recommended_opened", null)
                },
                onTouch = onTouch,
                onStartGuidance = {
                    onTouch("guidance_start", null)
                    val route = boothViewModel.uiState.value.route
                    val started = voiceCommandViewModel.startGuidance(
                        stops = route.mapNotNull { BoothCatalog.find(it)?.robotName },
                        isFullTour = route.size == BoothCatalog.destinations.size,
                        speed = NormalSpeed * boothViewModel.uiState.value.speed
                    )
                    // the map shows where the robot is going
                    if (started) boothViewModel.update { copy(step = BoothStep.Explore, isRoutePanelVisible = true) }
                }
            )
        }

        // asked before a touch stops the robot, voice cancels at once
        val destination = guidance.destination?.let { BoothCatalog.findByName(it) }
        if (showCancel && guidance.isUnderway && destination != null) {
            CancelGuidanceDialog(
                destinationName = stringResource(destination.nameRes),
                onKeepWaiting = { showCancel = false },
                onCancel = {
                    showCancel = false
                    voiceCommandViewModel.cancelGuidance()
                    onTouch("guidance_ended", null)
                }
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
            onDismiss = {
                boothViewModel.update { copy(detailsId = null) }
                onTouch("details_closed", destination.id)
            }
        )
    }

    if (state.showRecommended && recommended.isEmpty()) {
        NoRecommendationDialog(onDismiss = {
            boothViewModel.update { closeRecommended() }
            onTouch("recommended_closed", null)
        })
    }

    if (state.confirmFullTour) {
        ReplaceRouteDialog(
            onReplace = {
                boothViewModel.update { startFullTour(allBoothIds) }
                onTouch("full_tour_replace", null)
            },
            onKeep = {
                boothViewModel.update { copy(confirmFullTour = false) }
                onTouch("full_tour_keep", null)
            }
        )
    }

    if (state.showResumePrompt) {
        ResumeGuidanceDialog(
            onContinue = {
                boothViewModel.update { continueTour() }
                onTouch("resume_continued", null)
            },
            onStartNewTour = {
                boothViewModel.update { startNewTour() }
                onTouch("resume_new_tour", null)
            }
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

/* 1x of the speed selector: the SDK's default, in metres per second */
private const val NormalSpeed = 0.5f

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
    hereId: String? = null,
    recommended: List<BoothDestination> = BoothCatalog.recommended,
    recommendationReasons: Map<String, String> = emptyMap(),
    onRecommendedClick: () -> Unit = { onChange { openRecommended() } },
    onTouch: (action: String, id: String?) -> Unit = { _, _ -> },
    onStartGuidance: () -> Unit = {},
    onEndGuidance: (() -> Unit)? = null,
    isRefused: (BoothRouteState.() -> BoothRouteState) -> Boolean = { false }
) {
    /* A touch changes the screen and is then reported */
    fun touched(action: String, id: String? = null, change: BoothRouteState.() -> BoothRouteState) {
        // a refused change is not reported to the agent, onChange only explains why
        val isRefused = isRefused(change)
        onChange(change)
        if (!isRefused) onTouch(action, id)
    }

    when (state.step) {
        BoothStep.Explore -> BoothExploreContent(
            state = state,
            destinations = BoothCatalog.destinations,
            onDestinationClick = { id -> touched("preview", id) { preview(id) } },
            onListToggle = { show ->
                touched(if (show) "list_view" else "map_view") { copy(showList = show, previewId = null) }
            },
            onAddClick = { id -> touched("add", id) { addToRoute(id) } },
            onRemoveClick = { id -> touched("remove", id) { removeFromRoute(id) } },
            onDetailsClick = { id -> touched("view_details", id) { copy(detailsId = id) } },
            onClosePreview = { touched("preview_closed", state.previewId) { closePreview() } },
            onCloseRoutePanel = { touched("route_panel_closed") { closeRoutePanel() } },
            onStartNavigation = { touched("start_navigation") { reviewRoute() } },
            onFullTourClick = { touched("full_tour") { requestFullTour(allBoothIds) } },
            onRecommendedClick = onRecommendedClick,
            onCloseRecommended = { touched("recommended_closed") { closeRecommended() } },
            onStartRecommended = {
                touched("recommended_accepted") { startRecommended(recommended.map { it.id }) }
            },
            location = location,
            visitedIds = visitedIds,
            blockedId = blockedId,
            hereId = hereId,
            recommended = recommended,
            recommendationReasons = recommendationReasons,
            onZoomClick = { zoomIn -> onTouch(if (zoomIn) "zoom_in" else "zoom_out", null) },
            onEndGuidance = onEndGuidance
        )

        BoothStep.Ready -> Column(verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.lg)) {
            SafetyTipsRow()
            ReadyToFollowContent(
                stops = state.route.mapNotNull(BoothCatalog::find),
                speed = state.speed,
                videoUrl = null, // FIXME: the approved safety video is not supplied yet
                onMove = { from, to ->
                    touched("reorder", state.route.getOrNull(from)) { moveStop(from, to) }
                },
                onSpeedChange = { speed -> touched("speed_changed") { copy(speed = speed) } },
                onStartClick = onStartGuidance,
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
