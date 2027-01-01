package com.ooredoo_robot_app.ui.services

import com.ooredoo_robot_app.utils.SpeechMode
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothCatalog
import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServiceIcon
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServiceItem
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesContent
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanOffer
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import com.ooredoo_robot_app.ui.VoiceCommandViewModel
import com.ooredoo_robot_app.ui.components.CheckBoxItem
import com.ooredoo_robot_app.ui.components.OoredooCheckBoxGrid
import com.ooredoo_robot_app.ui.components.QuestionContent
import androidx.compose.ui.tooling.preview.Preview
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.ResponsiveScale
import com.ooredoo_robot_app.ui.components.ChatMessage
import com.ooredoo_robot_app.utils.PreviewDimen
import com.ooredoo_robot_app.ui.BotStatus
import com.ooredoo_robot_app.ui.components.AccountType
import com.ooredoo_robot_app.ui.components.CategoryTile
import com.ooredoo_robot_app.ui.components.CategoryTileStyle
import com.ooredoo_robot_app.ui.components.CompareColumn
import com.ooredoo_robot_app.ui.components.ComparePlanOption
import com.ooredoo_robot_app.ui.components.ComparePlansContent
import com.ooredoo_robot_app.ui.PlanComparison
import com.ooredoo_robot_app.ui.components.ComparePlansDetailsContent
import com.ooredoo_robot_app.ui.components.CompareRow
import com.ooredoo_robot_app.ui.components.CompareValue
import com.ooredoo_robot_app.ui.components.CompareValueType
import com.ooredoo_robot_app.ui.components.Loader
import com.ooredoo_robot_app.ui.components.OoredooTabs
import com.ooredoo_robot_app.ui.components.OoredooVideoView
import com.ooredoo_robot_app.ui.components.PlanCardGrid
import com.ooredoo_robot_app.ui.components.PlanDetailsContent
import com.ooredoo_robot_app.ui.components.PlanTab
import com.ooredoo_robot_app.ui.components.ProductServicesEnquiries
import com.ooredoo_robot_app.ui.components.QRCodeScanner
import com.ooredoo_robot_app.ui.components.SheetFeature
import com.ooredoo_robot_app.ui.components.SheetTerm
import com.ooredoo_robot_app.ui.components.UnableToLoad
import com.ooredoo_robot_app.ui.components.QuickExploreContent
import com.ooredoo_robot_app.ui.home.HomeScreenViewModel
import com.ooredoo_robot_app.ui.rememberAudioListening
import com.ooredoo_robot_app.utils.OoredooAppConstants.VIDEO_URL
import com.ooredoo_robot_app.utils.extensions.toQrCode
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.text.orEmpty

/**
 * The one screen behind the "All services" tile. It shows the services list (Personal / Business tabs)
 * and, once a tile is tapped, the plans of that service, inside the same frame, chat and voice footer.
 * [initialServiceId] opens the plans straight away (voice navigation, Home shortcuts).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(
    isQuickExplore: Boolean = false,
    displayMedia: Boolean = false,
    initialServiceId: String? = null,
    onBack: () -> Unit = {},
    onHomeCLick: () -> Unit,
    onOpenBooths: () -> Unit = {},
    onEndConversation: () -> Unit = {},
    allServicesViewModel: AllServicesViewModel = hiltViewModel(),
    plansViewModel: PlansViewModel = hiltViewModel(),
    // quick explore shows the same categories as Home
    homeScreenViewModel: HomeScreenViewModel = hiltViewModel(),
    // Activity-scoped: the same instance (socket + listening state) Home uses.
    voiceCommandViewModel: VoiceCommandViewModel =
        hiltViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)
) {
    /* Voice and chat: Stop only stops the microphone, the socket stays open for the chat. */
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
    val latestMessage by voiceCommandViewModel.latestMessage.collectAsStateWithLifecycle()
    var serverVideoUrl by remember { mutableStateOf<String?>(null) }
    var showVideoQrCode by remember { mutableStateOf<Boolean>(false) }
    val startAudioListening = rememberAudioListening(voiceCommandViewModel, connectOnStart = true)
    val videoQrSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(latestMessage) {

        /* If latest message is not null, then check for video url.
        * If video present, then show video view. */

        latestMessage?.let { message ->
            val receivedUrl = runCatching {
                JSONObject(latestMessage?.payload.orEmpty()).optString(VIDEO_URL)
            }.getOrNull()
            if (!receivedUrl.isNullOrBlank()) {
                serverVideoUrl = receivedUrl
            }
        }
    }

    /* Which content is shown: null = services list, an id = the plans of that service */
    var selectedServiceId by rememberSaveable { mutableStateOf(initialServiceId?.let(::categoryOfServiceId)) }
    // quick explore is the first content; any tile leaves it (back then goes to the services list / previous screen)
    var showQuickExplore by rememberSaveable { mutableStateOf(isQuickExplore) }
    var localShowInputText by rememberSaveable { mutableStateOf(isQuickExplore) }
    var inputModeOverride by rememberSaveable { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(agentInputState) { inputModeOverride = null }
    val showInputText = inputModeOverride ?: agentInputState?.textEnabled ?: localShowInputText
    val homeCategories by homeScreenViewModel.homeCategories.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableStateOf(AccountType.Personal) }
    var isObotExpanded by remember { mutableStateOf(if(isQuickExplore) isQuickExplore else false) }
    val lazyListState = rememberLazyListState()

    val servicesState by allServicesViewModel.uiState.collectAsStateWithLifecycle()
    val personalContent by allServicesViewModel.personalContent.collectAsStateWithLifecycle()
    val businessContent by allServicesViewModel.businessContent.collectAsStateWithLifecycle()
    val plansState by plansViewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    // offers sent by the server are appended to the plans being shown
    LaunchedEffect(Unit) { voiceCommandViewModel.planOffers.collect { plansViewModel.appendOffer(it) } }
    LaunchedEffect(Unit) { if (isQuickExplore) homeScreenViewModel.getAllHomeCategories() }
    // only the selected tab is fetched: on landing and every time another tab is clicked
    val selectedAudience = when (selectedTab) {
        AccountType.Personal -> AllServicesAudience.Personal
        AccountType.Business -> AllServicesAudience.Business
    }
    LaunchedEffect(selectedAudience) { allServicesViewModel.fetchServices(selectedAudience) }
    val planRequest by voiceCommandViewModel.planRequest.collectAsStateWithLifecycle()
    val planComparison by voiceCommandViewModel.planComparison.collectAsStateWithLifecycle()
    // selectedServiceId is the category name; the tab says personal (B2C) or business (B2B).
    // Plans the server asked for are shown instead, until the request is cleared.
    LaunchedEffect(selectedServiceId, planRequest?.id) {
        val request = planRequest
        if (request != null) {
            showQuickExplore = false
            selectedTab = AccountType.Personal
            plansViewModel.loadPlansByName(request.names, request.source == "showcases")
        } else selectedServiceId?.let {
            plansViewModel.loadPlans(
                category = it,
                audience = when (selectedTab) {
                    AccountType.Personal -> AllServicesAudience.Personal
                    AccountType.Business -> AllServicesAudience.Business
                }
            )
        }
    }

    val openedFromList = initialServiceId == null
    // back from the plans goes to the list when the plans were opened from it
    BackHandler(enabled = planRequest != null || (selectedServiceId != null && openedFromList)) {
        if (planRequest != null) voiceCommandViewModel.clearPlanRequest() else selectedServiceId = null
    }

    val servicesUiState = when (selectedTab) {
        AccountType.Personal -> servicesState.personal
        AccountType.Business -> servicesState.business
    }
    val showSwipeForMore by remember(isObotExpanded, selectedServiceId, servicesUiState, lazyListState) {
        derivedStateOf {
            selectedServiceId == null &&
                isObotExpanded &&
                servicesUiState is BaseUiState.Success<*> &&
                lazyListState.canScrollForward
        }
    }

    val catalog = plansState.catalog
    val showPlans = selectedServiceId != null || planRequest != null
    // back and "Browse other options" go to the last loaded screen: plans -> services list, list -> previous screen
    val goBack = {
        if (planRequest != null) voiceCommandViewModel.clearPlanRequest()
        else if (showPlans && openedFromList) selectedServiceId = null
        else onBack()
    }

    ProductServicesEnquiries(
        title = if (showPlans) catalog?.title ?: stringResource(R.string.plans_and_services)
        else if (showQuickExplore) stringResource(R.string.quick_explore_title)
        else stringResource(R.string.all_services_title),
        subtitle = if (showPlans) catalog?.let { stringResource(R.string.plans_catalog_subtitle, it.plans.size) }
            ?: stringResource(R.string.plans_loading_subtitle)
        else if (showQuickExplore) stringResource(R.string.quick_explore_subtitle)
        else stringResource(R.string.all_services_subtitle),
        backLabel = when {
            !showPlans -> stringResource(R.string.header_home)
            openedFromList -> stringResource(R.string.all_categories)
            else -> stringResource(R.string.header_home)
        },
        // same status as the chat: Ready, Listening, Thinking ..., Speaking ...
        footerTitle = if (isListening) stringResource(botStatus.labelRes) else stringResource(R.string.footer_tap_to_speak),
        footerSubtitle = when {
            isListening -> stringResource(R.string.footer_tap_to_stop)
            showPlans -> catalog?.let { stringResource(R.string.plans_footer_ask_about, it.title) }
                ?: stringResource(R.string.plans_footer_default)
            else -> stringResource(R.string.footer_speak_subtitle)
        },
        connectionState = connectionState,
        isListening = isListening,
        isSoundEnabled = isSoundEnabled,
        isVoiceInputEnabled = agentInputState?.voiceEnabled ?: true,
        isObotExpanded = isObotExpanded,
        showInputText = showInputText,
        audioLevel = { audioLevel.value },
        botStatus = botStatus,
        chatMessages = chatMessages,
        suggestions = suggestions,
        watchOnPhone = serverVideoUrl != null,
        onSpeakClick = startAudioListening,
        onSoundClick = voiceCommandViewModel::toggleSound,
        // explicit stop: stops the microphone and closes the web socket
        onStopClick = { voiceCommandViewModel.stopAudioListening(closeWebSocketCOnnection = false, onResult = {}) },
        onMessageSend = voiceCommandViewModel::sendTypedMessage,
        onSuggestionClick = voiceCommandViewModel::selectSuggestion,
        onPhraseButtonClick = { id -> voiceCommandViewModel.sendButton(id) },
        onPlanCardClick = { plan ->
            voiceCommandViewModel.sendPlanSelected(plan.name, plan.source)
        },
        onTypeClick = {
            val enableText = !showInputText
            localShowInputText = enableText
            inputModeOverride = enableText
            if (enableText) voiceCommandViewModel.sendButton("type_instead")
        },
        isSwipeForMore = showSwipeForMore,
        onBack = goBack,
        showRoundIcons = true,
        onEndConversation = onEndConversation,
        onObotExpandedChange = { isObotExpanded = it },
        onStartSpeechRecognition = {
            /* Start Speech Recognition (Android, dev and qa only) */
            if (!SpeechMode.useRobotSdk) voiceCommandViewModel.startSpeechRecognition()
        },
        onVideoQrClick = {
            showVideoQrCode = true
        },
        recognizedText = recognizedText,
        onHomeClick = onHomeCLick
    ) { expanded ->

        /* Here check if serverVideoUrl is not null, then show video view. */
        val serviceId = selectedServiceId
        val videoUrl = serverVideoUrl
        if(videoUrl != null){
            ResponsiveScale {
                OoredooVideoView(
                    videoUrl = videoUrl
                )
            }

            if (showVideoQrCode) {
                ModalBottomSheet(
                    onDismissRequest = { showVideoQrCode = false },
                    sheetState = videoQrSheetState,
                    sheetMaxWidth = Dp.Unspecified,
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    containerColor = Color.White
                ) {
                    ResponsiveScale {
                        QRCodeScanner(
                            category = stringResource(R.string.plan_category_plans, serverVideoUrl.orEmpty()),
                            title = serverVideoUrl ?: "",
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            onCloseClick = {
                                scope.launch { videoQrSheetState.hide() }.invokeOnCompletion { showVideoQrCode = false }
                            },
                            qrCode = {
                                serverVideoUrl?.let { qr ->
                                    qr.toQrCode(400)?.let {
                                        Image(
                                            bitmap = it.asImageBitmap(),
                                            contentDescription = ""
                                        )
                                    }

                                }
                            }
                        )
                    }
                }
            }
        } else if (showQuickExplore && serviceId == null && planRequest == null) {
            QuickExploreContent(
                categories = homeCategories,
                // same as Home: every category opens the postpaid plans, "View all services" the list
                onOpenPlans = {
                    showQuickExplore = false
                    selectedServiceId = categoryOfServiceId("postpaid")
                },
                onOpenAllServices = { showQuickExplore = false },
                onOpenBooths = onOpenBooths,
                onOpenSelfie = {},
                onOpenBestPlan = {},
                isObotExpanded = expanded,
                modifier = Modifier.fillMaxWidth()
//                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            )
        }  else {
            if (serviceId == null && planRequest == null) {
                AllServicesBody(
                    content = when (selectedTab) {
                        AccountType.Personal -> personalContent
                        AccountType.Business -> businessContent
                    },
                    uiState = servicesUiState,
                    selectedTab = selectedTab,
                    onTabSelected = {
                        // the Business tab lists the showcases
                        if (it == AccountType.Business) voiceCommandViewModel.openShowcasesSection()
                        selectedTab = it
                    },
                    isObotExpanded = expanded,
                    lazyListState = lazyListState,
                    onOpenPlans = {
                        voiceCommandViewModel.sendButton(it.title)
                        selectedServiceId = it.title
                    }, // title = the API category
                    onRetry = {
                        allServicesViewModel.fetchServices(selectedAudience)
                    },
                    onBrowseOther = goBack
                )
            } else {

                /* Check for latest message */

                LaunchedEffect(latestMessage) {
                    Log.d("Latest_Message",latestMessage.toString())

                    latestMessage?.let { message ->
                        val receivedUrl = runCatching {
                            JSONObject(latestMessage?.payload.orEmpty()).optString(VIDEO_URL)
                        }.getOrNull()
                        if (!receivedUrl.isNullOrBlank()) {
                            serverVideoUrl = receivedUrl
                        }
                    }
                }

                // a new service starts with fresh plan tabs and sheets
                key(serviceId, planRequest?.id) {
                    PlansContent(
                        // the Business tab lists showcases
                        isShowcase = planRequest?.let { it.source == "showcases" }
                            ?: (selectedTab == AccountType.Business),
                        onNavigateToBooth = voiceCommandViewModel::showBooth,
                        catalog = catalog,
                        uiState = plansState.uiState,
                        isObotExpanded = expanded,
                        selectedPlanId = plansState.selectedPlanId,
                        comparison = planComparison,
                        onCompare = voiceCommandViewModel::comparePlans,
                        onComparisonShown = voiceCommandViewModel::onComparisonShown,
                        onComparisonClosed = voiceCommandViewModel::clearPlanComparison,
                        onRetry = {
                            val request = planRequest
                            if (request != null) {
                                plansViewModel.loadPlansByName(request.names, request.source == "showcases")
                            } else if (serviceId != null) {
                                plansViewModel.loadPlans(
                                    category = serviceId,
                                    audience = when (selectedTab) {
                                        AccountType.Personal -> AllServicesAudience.Personal
                                        AccountType.Business -> AllServicesAudience.Business
                                    }
                                )
                            }
                        },
                        onBrowseOther = goBack,
                        isListening = isListening,
                        botStatus = botStatus,
                        audioLevel = { audioLevel.value },
                        onSpeakClick = startAudioListening,
                        onViewPlanClicked = { plan ->
                            if (planRequest != null) plansViewModel.selectPlan(plan.id)
                            voiceCommandViewModel.sendPlanSelected(
                                plan.name,
                                // the Business tab lists showcases
                                planRequest?.source
                                    ?: if (selectedTab == AccountType.Business) "showcases" else "website"
                            )
                        },
                        onStopClick = { voiceCommandViewModel.stopAudioListening(closeWebSocketCOnnection = false, onResult = {}) }
                    )
                }
            }
        }
    }

    /* Question asked by the server (ASK_QUESTION event) */
    val askedQuestion by voiceCommandViewModel.askedQuestion.collectAsStateWithLifecycle()
    askedQuestion?.let {
        QuestionSheet(title = it, onDismiss = voiceCommandViewModel::dismissQuestion)
    }
}

/** Bottom sheet with [QuestionContent], same style as the plan details and compare sheets. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuestionSheet(title: String, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close = { scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }; Unit }

    // FIXME: the options (and the answer sent back to the server) come from the server, these are samples
    val items = listOf(
        CheckBoxItem("video", "Streaming video", "Netflix, YouTube, TikTok"),
        CheckBoxItem("social", "Social media", "Instagram, TikTok, Snapchat"),
        CheckBoxItem("gaming", "Gaming", "Online & cloud gaming"),
        CheckBoxItem("work", "Work & calls", "Video calls, hotspot"),
        CheckBoxItem("travel", "Travel abroad", "Roaming data & calls"),
        CheckBoxItem("calls", "Mostly calls & chat", "Light data use")
    )
    var selected by remember { mutableStateOf(emptySet<String>()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = Dp.Unspecified,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = Color.White
    ) {
        QuestionContent(
            modifier = Modifier.height(900.dp),
            questionLabel = stringResource(R.string.question_label),
            title = title,
            progress = 1f,
            selectedCount = selected.size,
            onCloseClick = { close() },
            onSkipClick = { close() },
            onContinueClick = { close() }
        ) {
            OoredooCheckBoxGrid(
                items = items,
                selectedIds = selected,
                onToggle = { item ->
                    selected = if (item.id in selected) selected - item.id else selected + item.id
                },
                contentPadding = PaddingValues(24.dp)
            )
        }
    }
}

@Composable
private fun AllServicesBody(
    content: AllServicesContent?,
    uiState: BaseUiState,
    selectedTab: AccountType,
    onTabSelected: (AccountType) -> Unit,
    isObotExpanded: Boolean,
    lazyListState: LazyListState,
    onOpenPlans: (AllServiceItem) -> Unit,
    onRetry: () -> Unit,
    onBrowseOther: () -> Unit
) {
        ConstraintLayout(
            modifier = Modifier.fillMaxSize()
        ) {
            val (tabConstraint, allServiceConstraint) = createRefs()
            Box(
                modifier = Modifier.constrainAs(tabConstraint) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    width = Dimension.fillToConstraints
                }
            ) {
                OoredooTabs(
                    selectedTab = selectedTab,
                    onTabSelected = onTabSelected
                )
            }

            /* All services box */
            Box(
                modifier = Modifier.constrainAs(allServiceConstraint) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(tabConstraint.bottom, margin = OoredooTheme.spacing.huge)
                    bottom.linkTo(parent.bottom)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
            ) {
                when (uiState) {
                    BaseUiState.Idle,
                    BaseUiState.Loading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Loader()
//                        CircularProgressIndicator()
                    }
                    is BaseUiState.Success<*> -> if (content?.services.isNullOrEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.all_services_empty),
                                style = MaterialTheme.typography.titleMedium,
                                color = OoredooTheme.colors.onBackground
                            )
                        }
                    } else AllServicesGrid(
                        items = content.services,
                        horizontal = isObotExpanded,
                        listState = lazyListState,
                        onItemClick = onOpenPlans
                    )
                    is BaseUiState.Error<*> -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        UnableToLoad(
                            onRetryClick = onRetry,
                            onBrowseOtherClick = onBrowseOther,
                            btnText1 = stringResource(R.string.common_try_again),
                            showBrowseButton = true
                        )
//                        Text(
//                            text = uiState.msg,
//                            style = MaterialTheme.typography.titleMedium,
//                            color = OoredooTheme.colors.onBackground
//                        )
                    }
                }
            }
            /* All services */
        }
}

// tile proportions from Figma (464 x 200): height always follows the width
private const val TileAspectRatio = 464f / 200f

/**
 * Collapsed chat: 2-column grid that scrolls vertically.
 * Expanded chat ([horizontal] = true): one row of tiles that scrolls sideways.
 */
@Composable
private fun AllServicesGrid(
    items: List<AllServiceItem>,
    horizontal: Boolean,
    listState: LazyListState,
    onItemClick: (AllServiceItem) -> Unit
) {
    if (horizontal) {
        LazyRow(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(19.dp)
        ) {
            items(items, key = { it.id }) { item ->
                AllServiceTile(
                    item = item,
                    onItemClick = { onItemClick(item) },
                    modifier = Modifier
                        .fillParentMaxWidth(0.46f)
                        .aspectRatio(TileAspectRatio)
                )
            }
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(19.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        items(items, key = { it.id }) { item ->
            AllServiceTile(
                item = item,
                onItemClick = { onItemClick(item) },
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(TileAspectRatio)
            )
        }
    }
}

@Composable
private fun AllServiceTile(
    item: AllServiceItem,
    onItemClick: (String) -> Unit,
    modifier: Modifier
) {
    CategoryTile(
        title = item.title,
        icon = when (item.icon) {
            AllServiceIcon.Home -> R.drawable.ic_home
            AllServiceIcon.Plan -> R.drawable.ic_plan
            AllServiceIcon.Business -> R.drawable.ic_bag
        },
        style = CategoryTileStyle.Light,
        showSubtitle = true,
        subtitle = item.subtitle,
        onClick = {
            onItemClick(item.title)
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlansContent(
    catalog: PlansCatalog?,
    uiState: BaseUiState,
    isObotExpanded: Boolean,
    onRetry: () -> Unit,
    selectedPlanId: String? = null,
    comparison: PlanComparison? = null,
    onCompare: (String, String) -> Unit = { _, _ -> },
    onComparisonShown: () -> Unit = {},
    onComparisonClosed: () -> Unit = {},
    onBrowseOther: () -> Unit,
    // voice state, so the "Tap to speak" pill in the plan sheet works like the footer
    isListening: Boolean = false,
    botStatus: BotStatus = BotStatus.Ready,
    audioLevel: (() -> Float)? = null,
    onViewPlanClicked: (com.ooredoo_robot_app.domain.remote.http.model.plans.PlanOffer) -> Unit,
    onSpeakClick: () -> Unit = {},
    onStopClick: () -> Unit = {},
    isShowcase: Boolean = false,
    onNavigateToBooth: (String) -> Unit = {}
) {
    // a showcase can be visited when the map has a booth of exactly that name
    val navigateFor: (PlanOffer) -> (() -> Unit)? = { plan ->
        BoothCatalog.findByName(plan.name)
            ?.takeIf { isShowcase }
            ?.let { booth -> { onNavigateToBooth(booth.robotName) } }
    }
    var selectedCategory by remember { mutableStateOf(AllTabKey) }

    /* Bottom sheet state: the plan whose details are shown (null = sheet hidden) */
    var selectedPlan by remember { mutableStateOf<PlanOffer?>(null) }
    var selectedSheetTab by remember { mutableIntStateOf(0) }

    /* QR code sheet state: the plan to buy on the phone */
    var showQrCode by remember { mutableStateOf(false) }
    var qrPlan by remember { mutableStateOf<PlanOffer?>(null) }
    val qrSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // skipPartiallyExpanded = false -> sheet opens half way first
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val scope = rememberCoroutineScope()

    /* Compare sheet state */
    var showCompare by remember { mutableStateOf(false) }
    var showCompareDetails by remember { mutableStateOf(false) }
    val compareDetailsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var compareTab by remember { mutableIntStateOf(0) }
    val compareSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var comparePlans by remember {
        mutableStateOf(emptyList<ComparePlanOption>())
    }

    LaunchedEffect(catalog, selectedPlan?.id) {
        val currentPlanId = selectedPlan?.id ?: catalog?.plans?.firstOrNull()?.id
        compareTab = 0
        comparePlans = catalog?.plans.orEmpty().map { plan ->
            ComparePlanOption(
                name = plan.name,
                summary = plan.features.take(2).joinToString(" · "),
                price = plan.price,
                isCurrent = plan.id == currentPlanId,
                features = plan.features,
                id = plan.id,
                category = plan.category
            )
        }
    }
    val compareTabs = remember(catalog) {
        listOf(SuggestedTabKey) + catalog?.plans.orEmpty()
            .map { it.category }
            .filter(String::isNotBlank)
            .distinct()
    }
    val visibleComparePlans = remember(comparePlans, compareTab, compareTabs, selectedPlan?.category) {
        val selectedCategory = compareTabs.getOrNull(
            compareTab.coerceIn(0, (compareTabs.size - 1).coerceAtLeast(0))
        )
        comparePlans.filter { plan ->
            when (selectedCategory) {
                null -> true
                SuggestedTabKey -> plan.category == selectedPlan?.category
                else -> plan.category == selectedCategory
            }
        }
    }

    run {
        // same structure as AllServicesScreen: tabs on top, content under them with an xl gap
        ConstraintLayout(
            modifier = Modifier.fillMaxSize()
        ) {
            val (
                planTabsConstraint,
                planCardsConstraint,
                compareButtonConstraint
            ) = createRefs()

            /* Plan Tabs: hidden while the chat is dragged up, to leave room for the cards */
            if (!isObotExpanded) Box(
                modifier = Modifier.fillMaxWidth()
                    .constrainAs(planTabsConstraint){
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        top.linkTo(parent.top)
                    }
            ){
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ){
                    planCategories(catalog).forEach { category ->
                        PlanTab(
                            text = tabLabel(category),
                            isSelected = selectedCategory == category,
                            onClick = { selectedCategory = category }
                        )
                    }
                }
            }
            /* Plan Tabs */

            /* Plan Cards */

            Box(
                modifier = Modifier.fillMaxWidth()
                    .constrainAs(planCardsConstraint){
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        if (isObotExpanded) {
                            top.linkTo(parent.top)
                        } else {
                            top.linkTo(planTabsConstraint.bottom, margin = OoredooTheme.spacing.xl)
                        }
                        // both layouts fill the rest of the body; the cards in the row are sized from
                        // this height, so they are always fully visible (the chat is below the body)
                        bottom.linkTo(parent.bottom)
                        height = Dimension.fillToConstraints
                        width = Dimension.fillToConstraints
                    }
            ){
                when (uiState) {
                    BaseUiState.Idle, BaseUiState.Loading -> Loader()
                    is BaseUiState.Error<*> -> UnableToLoad(
                        onRetryClick = onRetry,
                        onBrowseOtherClick = onBrowseOther,
                        modifier = Modifier.align(Alignment.Center),
                        btnText1 = stringResource(R.string.common_try_again),
                        showBrowseButton = true
                    )
                    is BaseUiState.Success<*> -> ResponsiveScale {
                        PlanCardGrid(
                            selectedPlanId = selectedPlanId,
                            viewLabel = if (isShowcase) stringResource(R.string.solution_learn_more) else null,
                            horizontalOrientation = isObotExpanded,
                            onViewPlanClick = {
                                selectedSheetTab = 0
                                selectedPlan = it
                                onViewPlanClicked(it)
                            },
                            onQrClick = {
                                qrPlan = it
                                showQrCode = true
                            },
                            isSwitchLayout = listOf("switch", "add", "ons")
                                .any { catalog?.title?.contains(it, ignoreCase = true) == true },
                            plans = catalog?.plans.orEmpty()
                                .filter { selectedCategory == AllTabKey || it.category == selectedCategory }
                        )
                    }
                }
            }
            /* Plan Cards */

            /* Compare Button: below the cards row */
//            if(showCompare && isObotExpanded){
//                Box(
//                    modifier = Modifier.constrainAs(compareButtonConstraint){
//                        start.linkTo(parent.start)
//                        end.linkTo(parent.end)
//                        top.linkTo(planCardsConstraint.bottom, margin = OoredooTheme.spacing.md)
//                    }
//                ){
//                    CompareButton()
//                }
//            }
            /* Compare Button */


        }
    }
    /* Uncomment out above code.*/

    /* Plan details bottom sheet: opens half way, drag up to expand.
       Keep it outside ConstraintLayout: it lives in its own window, so constrainAs does not apply. */
    selectedPlan?.let { plan ->
        val planTabs = plan.tabs.filter { it.title.isNotBlank() && it.features.isNotEmpty() }
        val selectedFeatures = planTabs
            .getOrNull(selectedSheetTab.coerceIn(0, (planTabs.size - 1).coerceAtLeast(0)))
            ?.features
            ?: plan.features
        ModalBottomSheet(
            onDismissRequest = { selectedPlan = null },
            sheetState = sheetState,
            sheetMaxWidth = Dp.Unspecified, // default is 640dp, we want full screen width
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = Color.White,
            dragHandle = null
        ) {
                // FIXME: replace Home placeholders with the real icons and plan details from the API
                val icon = Icons.Default.Home
                ResponsiveScale {
                    val navigate = navigateFor(plan)
                    PlanDetailsContent(
                        category = stringResource(R.string.plan_category_plans, plan.category),
                        title = plan.name,
                        tabs = planTabs.map { it.title },
                        selectedTabIndex = selectedSheetTab,
                        features = selectedFeatures.map { SheetFeature(it, "", icon) },
                        terms = plan.terms.map { SheetTerm(it, icon) },
                        price = plan.price,
                        period = plan.pricePeriod,
                        // scrollable so the content can be reached while the sheet is only half open
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        onTabClick = { selectedSheetTab = it },
                        isListening = isListening,
                        botStatus = botStatus,
                        audioLevel = audioLevel,
                        onSpeakClick = onSpeakClick,
                        onStopClick = onStopClick,
                        showQrButton = true,
                        // a showcase is visited, not bought
                        showSelectPlanButton = !isShowcase || navigate != null,
                        selectLabel = if (navigate != null) stringResource(R.string.solution_navigate_booth) else null,
                        onQrClick = {
                            qrPlan = plan
                            showQrCode = true
                        },
                        onCompareClick = { showCompare = true },
                        onCloseClick = {
                            scope.launch { sheetState.hide() }.invokeOnCompletion { selectedPlan = null }
                        },
                        onSelectPlanClick = {
                            if (navigate != null) {
                                selectedPlan = null
                                navigate()
                            } else {
                                //FIXME with navigating to a particular screen on plan selection.
                                qrPlan = plan
                                showQrCode = true
                            }
                        }
                    )
                }
        }
    }


    /* Compare Plans Bottom Sheet */
    if (showCompare /*&& !isObotExpanded*/) {
        ModalBottomSheet(
            onDismissRequest = { showCompare = false },
            sheetState = compareSheetState,
            sheetMaxWidth = Dp.Unspecified,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = Color.White
        ) {
            ResponsiveScale {
                ComparePlansContent(
                    planName = selectedPlan?.name ?: "",
                    tabs = compareTabs.map { tabLabel(it) },
                    selectedTabIndex = compareTab.coerceIn(0, (compareTabs.size - 1).coerceAtLeast(0)),
                    plans = visibleComparePlans,
                    totalSelectedCount = comparePlans.count { it.isSelected || it.isCurrent },
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    onTabClick = { compareTab = it },
                    onPlanClick = { index ->
                        val clickedPlanId = visibleComparePlans.getOrNull(index)?.id
                        // max 2 plans selected in total (the current plan counts as one)
                        val selectedCount = comparePlans.count { it.isSelected || it.isCurrent }
                        comparePlans = comparePlans.map { plan ->
                            when {
                                plan.id != clickedPlanId -> plan
                                plan.isSelected -> plan.copy(isSelected = false)
                                selectedCount < 2 -> plan.copy(isSelected = true)
                                else -> plan
                            }
                        }
                    },
                    onCloseClick = {
                        scope.launch { compareSheetState.hide() }.invokeOnCompletion { showCompare = false }
                    },
                    onCompareClick = {
                        // needs the current plan plus one picked plan
                        val current = comparePlans.firstOrNull { it.isCurrent }
                        val other = comparePlans.firstOrNull { it.isSelected }
                        if (current != null && other != null) {
                            showCompareDetails = true
                            onCompare(current.name, other.name)
                        }
                    }
                )
            }
        }
    }
    /* Compare Plans Bottom Sheet */


    /* Compare Plans Details Content Bottom Sheet */
    // a comparison asked by voice opens the sheet once both named plans are on screen
    val voicePlans = comparison?.takeIf { it.isVoice }?.plans.orEmpty().mapNotNull { name ->
        comparePlans.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }.distinct().takeIf { it.size == 2 }
    LaunchedEffect(voicePlans != null) { if (voicePlans != null) onComparisonShown() }
    val closeCompareDetails = {
        scope.launch { compareDetailsSheetState.hide() }.invokeOnCompletion {
            showCompareDetails = false
            onComparisonClosed()
        }
        Unit
    }

    if (showCompareDetails || voicePlans != null) {
        val current = voicePlans?.first() ?: comparePlans.firstOrNull { it.isCurrent }
        val other = voicePlans?.last() ?: comparePlans.firstOrNull { it.isSelected }

        if (current != null && other != null) {
            ModalBottomSheet(
                onDismissRequest = {
                    showCompareDetails = false
                    onComparisonClosed()
                },
                sheetState = compareDetailsSheetState,
                sheetMaxWidth = Dp.Unspecified,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                containerColor = Color.White
            ) {
                val shown = comparison?.takeIf { it.isAbout(listOf(current.name, other.name)) }
                ResponsiveScale {
                    ComparePlansDetailsContent(
                        title = stringResource(
                            R.string.compare_title_vs,
                            "${current.category} ${current.name.removePrefix(current.category).trim()}",
                            other.name.removePrefix(current.category).trim()
                        ),
                        insight = if (shown?.isLoading == true) stringResource(R.string.compare_summary_loading)
                        else shown?.summary,
                        firstPlan = CompareColumn(
                            // by voice neither plan is the visitor's current one
                            if (voicePlans != null) current.category else stringResource(R.string.compare_current),
                            current.name.removePrefix(current.category).trim(),
                            current.price
                        ),
                        secondPlan = CompareColumn(if (voicePlans != null) other.category else current.category, other.name.removePrefix(current.category).trim(), other.price),
                        rows = (current.features + other.features).distinct().map { feature ->
                            CompareRow(
                                feature,
                                if (feature in current.features) CompareValue(stringResource(R.string.compare_included))
                                else CompareValue(stringResource(R.string.compare_not_included), CompareValueType.NotIncluded),
                                if (feature in other.features) CompareValue(stringResource(R.string.compare_included))
                                else CompareValue(stringResource(R.string.compare_not_included), CompareValueType.NotIncluded)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        onCloseClick = closeCompareDetails
                    )
                }
            }
        }
    }
    /* Compare Plans Details Content Bottom Sheet */

    // End session -> rating -> thanks is handled for all screens by SessionEndFlow (see AppNavGraph)

    /* QR Code Scanning  */
    if (showQrCode) {
        ModalBottomSheet(
            onDismissRequest = { showQrCode = false },
            sheetState = qrSheetState,
            sheetMaxWidth = Dp.Unspecified,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = Color.White
        ) {
            ResponsiveScale {
                QRCodeScanner(
                    category = stringResource(R.string.plan_category_plans, qrPlan?.category.orEmpty()),
                    title = qrPlan?.name ?: "",
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    onCloseClick = {
                        scope.launch { qrSheetState.hide() }.invokeOnCompletion { showQrCode = false }
                    },
                    qrCode = {
                        qrPlan?.let { qr ->
                            qr.link.toQrCode(400)?.let {
                                Image(
                                    bitmap = it.asImageBitmap(),
                                    contentDescription = ""
                                )
                            }

                        }
                    }
                )
            }
        }
    }
    /* QR Code Scanning  */
}

// FIXME: Home shortcuts and voice navigation still pass the old service ids; map them to the API category.
private fun categoryOfServiceId(id: String): String = when (id.lowercase()) {
    "home_internet" -> "Home+ Plans"
    "devices" -> "Devices"
    "postpaid" -> "Mobile Plans"
    "prepaid" -> "Prepaid Mobile"
    "family_plans" -> "Mobile plans for Family"
    "data_sim" -> "Data SIM plans"
    "nojoom" -> "Nojoom"
    else -> id
}

private fun planCategories(catalog: PlansCatalog?): List<String> =
    listOf(AllTabKey) + catalog?.plans?.map { it.category }?.distinct().orEmpty()

// The tab keys are only used to filter the plans, the visitor sees the translated label.
private const val AllTabKey = "All"
private const val SuggestedTabKey = "Suggested"

@Composable
private fun tabLabel(key: String): String = when (key) {
    AllTabKey -> stringResource(R.string.tab_all)
    SuggestedTabKey -> stringResource(R.string.tab_suggested)
    else -> key
}

/* ---------------------------------- Previews ----------------------------------
 * ServicesScreen itself needs Hilt view models, so the previews show the same frame with its two contents. */

private val PreviewServices = AllServicesContent(
    title = "All Plans & Services",
    subtitle = "Plans, devices and more — for you or your business.",
    footerSubtitle = "Ask in English or Arabic",
    services = listOf(
        AllServiceItem("1", "Home+ Plans", "Fibre · Home internet", AllServiceIcon.Home),
        AllServiceItem("2", "Mobile Plans", "Postpaid · Prepaid", AllServiceIcon.Plan),
        AllServiceItem("3", "Devices", "Phones · Tablets", AllServiceIcon.Plan),
        AllServiceItem("4", "Nojoom", "Rewards", AllServiceIcon.Plan)
    )
)

private val PreviewCatalog = PlansCatalog(
    serviceId = "Mobile Plans",
    title = "Mobile Plans",
    subtitle = "2 plans and products from Ooredoo.",
    footerSubtitle = "Ask about Mobile Plans",
    plans = listOf(
        PlanOffer(
            id = "1", category = "Postpaid", name = "Shahry 300", price = "QR 300", pricePeriod = "/month",
            features = listOf("50 GB local data", "Unlimited local calls"), link = "Hello"),
        PlanOffer(
            id = "2", category = "Postpaid", name = "Shahry 500", price = "QR 500", pricePeriod = "/month",
            features = listOf("100 GB local data", "Unlimited local calls"), isRecommended = true)
    )
)

private val PreviewChat = listOf(
    ChatMessage("Show me family plans", isUser = true),
    ChatMessage("Here are the family plans.", isUser = false)
)

@Composable
private fun ServicesPreviewFrame(
    title: String,
    subtitle: String,
    content: @Composable (Boolean) -> Unit
) {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        ProductServicesEnquiries(
            title = title,
            subtitle = subtitle,
            chatMessages = PreviewChat,
            content = content,
            isObotExpanded = true,
            showInputText = true,
            onStartSpeechRecognition = {},
            recognizedText = "",
            watchOnPhone = true,
            onVideoQrClick = {},
            onHomeClick = {}
        )
    }
}

@Preview(showSystemUi = true, name = "Services - List", device = PreviewDimen.device)
@Composable
private fun ServicesListPreview() {
    ServicesPreviewFrame(PreviewServices.title, PreviewServices.subtitle) { expanded ->
        AllServicesBody(
            content = PreviewServices,
            uiState = BaseUiState.Success(1, "Loaded", PreviewServices),
            selectedTab = AccountType.Personal,
            onTabSelected = {},
            isObotExpanded = expanded,
            lazyListState = rememberLazyListState(),
            onOpenPlans = {},
            onRetry = {},
            onBrowseOther = {}
        )
    }
}

@Preview(showSystemUi = true, name = "Services - List error", device = PreviewDimen.device)
@Composable
private fun ServicesListErrorPreview() {
    ServicesPreviewFrame(PreviewServices.title, PreviewServices.subtitle) { expanded ->
        AllServicesBody(
            content = null,
            uiState = BaseUiState.Error(0, "The Plans & Services could not be fetched. Please try again.", Unit),
            selectedTab = AccountType.Personal,
            onTabSelected = {},
            isObotExpanded = expanded,
            lazyListState = rememberLazyListState(),
            onOpenPlans = {},
            onRetry = {},
            onBrowseOther = {}
        )
    }
}

@Preview(showSystemUi = true, name = "Services - Plans", device = PreviewDimen.device)
@Composable
private fun ServicesPlansPreview() {
    ServicesPreviewFrame(PreviewCatalog.title, PreviewCatalog.subtitle) { expanded ->
        PlansContent(
            catalog = PreviewCatalog,
            uiState = BaseUiState.Success(1, "Loaded", PreviewCatalog),
            isObotExpanded = expanded,
            onRetry = {},
            onBrowseOther = {},
            onViewPlanClicked = {}
        )
    }
}
