//package com.ooredoo_robot_app.ui.all_services
//
//import androidx.activity.ComponentActivity
//import com.ooredoo_robot_app.ui.BotStatus
//import com.ooredoo_robot_app.ui.rememberAudioListening
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.aspectRatio
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.lazy.LazyRow
//import androidx.compose.foundation.lazy.LazyListState
//import androidx.compose.foundation.lazy.rememberLazyListState
//import androidx.compose.foundation.lazy.grid.GridCells
//import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
//import androidx.compose.foundation.lazy.grid.items
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material3.CircularProgressIndicator
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.derivedStateOf
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.saveable.rememberSaveable
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.stringResource
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.constraintlayout.compose.ConstraintLayout
//import androidx.constraintlayout.compose.Dimension
//import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import com.ooredoo_robot_app.R
//import com.ooredoo_robot_app.base.BaseUiState
//import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
//import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
//import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServiceIcon
//import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServiceItem
//import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesContent
//import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
//import com.ooredoo_robot_app.ui.VoiceCommandViewModel
//import com.ooredoo_robot_app.ui.components.CategoryTile
//import com.ooredoo_robot_app.ui.components.CategoryTileStyle
//import com.ooredoo_robot_app.ui.components.AccountType
//import com.ooredoo_robot_app.ui.components.ChatMessage
//import com.ooredoo_robot_app.ui.components.OoredooTabs
//import com.ooredoo_robot_app.ui.components.ProductServicesEnquiries
//import com.ooredoo_robot_app.ui.services.AllServicesViewModel
//import com.ooredoo_robot_app.utils.PreviewDimen
//
//@Composable
//fun AllServicesScreen(
//    onBack: () -> Unit = {},
//    onOpenPlans: (AllServiceItem) -> Unit = {},
//    onEndConversation: () -> Unit = {},
//    viewModel: AllServicesViewModel = hiltViewModel(),
//    // Activity-scoped: the same instance (socket + listening state) Home uses.
//    voiceCommandViewModel: VoiceCommandViewModel =
//        hiltViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)
//) {
//    val context = LocalContext.current
//    val connectionState by voiceCommandViewModel.connectionState.collectAsStateWithLifecycle()
//    val isListening by voiceCommandViewModel.isListening.collectAsStateWithLifecycle()
//    // read lazily so only the waveform redraws when the level changes
//    val audioLevel = voiceCommandViewModel.audioLevel.collectAsStateWithLifecycle()
//    val botStatus by voiceCommandViewModel.botStatus.collectAsStateWithLifecycle()
//    val chatMessages by voiceCommandViewModel.chatMessages.collectAsStateWithLifecycle()
//
//
//    /* Microphone service, started by tap. Listening opens the socket (chat shares it); the chat itself
//     * connects on its own when a message is typed. */
//    val startAudioListening = rememberAudioListening(voiceCommandViewModel, connectOnStart = true)
//
//    /* Old SpeechRecognizer based start, replaced by the audio service above */
////    val permissionLauncher = rememberLauncherForActivityResult(
////        ActivityResultContracts.RequestPermission()
////    ) { isGranted ->
////        if (isGranted) voiceCommandViewModel.startListening()
////    }
//
//    // Socket connected (here or on another screen) but not listening yet: start listening
////    LaunchedEffect(connectionState) {
////        if (connectionState is WebSocketConnectionState.Connected && !isListening) {
////            val hasPermission = ContextCompat.checkSelfPermission(
////                context, Manifest.permission.RECORD_AUDIO
////            ) == PackageManager.PERMISSION_GRANTED
////            if (hasPermission) voiceCommandViewModel.startListening()
////            else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
////        }
////    }
//
//    val pageState by viewModel.uiState.collectAsStateWithLifecycle()
//    val personalContent by viewModel.personalContent.collectAsStateWithLifecycle()
//    val businessContent by viewModel.businessContent.collectAsStateWithLifecycle()
//    var selectedTab by rememberSaveable { mutableStateOf(AccountType.Personal) }
//
//    LaunchedEffect(Unit) {
//        viewModel.fetchAllServices()
//    }
//
//    val content = when (selectedTab) {
//        AccountType.Personal -> personalContent
//        AccountType.Business -> businessContent
//    }
//    val uiState = when (selectedTab) {
//        AccountType.Personal -> pageState.personal
//        AccountType.Business -> pageState.business
//    }
//
//    AllServicesScreenContent(
//        content = content,
//        uiState = uiState,
//        selectedTab = selectedTab,
//        onTabSelected = { selectedTab = it },
//        onBack = onBack,
//        onOpenPlans = onOpenPlans,
//        onEndConversation = onEndConversation,
//        connectionState = connectionState,
//        isListening = isListening,
//        audioLevel = { audioLevel.value },
//        botStatus = botStatus,
//        chatMessages = chatMessages,
//        onSpeakClick = startAudioListening,
//        // Stop only stops listening, the web socket stays open for the chat.
//        onStopClick = voiceCommandViewModel::stopMicrophone,
////        onStopClick = {
////            voiceCommandViewModel.stopAudioListening(
////                onResult = { isStopped ->
////
////                }
////            )
////        },
////        onSpeakClick = voiceCommandViewModel::establishWebSocketConnection,
////        onStopClick = { voiceCommandViewModel.disconnectWebSocket{ status, msg ->
////
////        } },
//        onMessageSend = voiceCommandViewModel::sendTypedMessage
//    )
//}
//
//@Composable
//private fun AllServicesScreenContent(
//    content: AllServicesContent?,
//    uiState: BaseUiState,
//    selectedTab: AccountType,
//    onTabSelected: (AccountType) -> Unit,
//    onBack: () -> Unit,
//    onOpenPlans: (AllServiceItem) -> Unit,
//    onEndConversation: () -> Unit,
//    connectionState: WebSocketConnectionState = WebSocketConnectionState.Disconnected,
//    isListening: Boolean = false,
//    audioLevel: (() -> Float)? = null,
//    botStatus: BotStatus = BotStatus.Ready,
//    chatMessages: List<ChatMessage>,
//    onSpeakClick: () -> Unit = {},
//    onStopClick: () -> Unit = {},
//    onMessageSend: (String) -> Unit = {}
//) {
//    var isObotExpanded by remember { mutableStateOf(false) }
//    val lazyListState = rememberLazyListState()
//    val showSwipeForMore by remember(isObotExpanded, selectedTab, uiState, lazyListState) {
//        derivedStateOf {
//            isObotExpanded &&
//                uiState is BaseUiState.Success<*> &&
//                lazyListState.canScrollForward
//        }
//    }
//
//    ProductServicesEnquiries(
//        title = stringResource(
//            R.string.all_services_title
//        ),
//        subtitle = stringResource(
//            R.string.all_services_subtitle
//        ),
//        backLabel = stringResource(R.string.header_home),
//        footerTitle = if (isListening) "Listening" else "Tap to speak",
//        footerSubtitle = if (isListening) "Tap to stop" else "Ask in english or arabic",
//        connectionState = connectionState,
//        isListening = isListening,
//        audioLevel = audioLevel,
//        botStatus = botStatus,
//        chatMessages = chatMessages,
//        onSpeakClick = onSpeakClick,
//        onStopClick = onStopClick,
//        onMessageSend = onMessageSend,
//        isSwipeForMore = showSwipeForMore,
//        onBack = onBack,
//        showRoundIcons = true,
//        onEndConversation = onEndConversation,
//        onObotExpandedChange = { isObotExpanded = it }
//    ) { isObotExpanded ->
//        ConstraintLayout(
//            modifier = Modifier.fillMaxSize()
//        ) {
//            val (tabConstraint, allServiceConstraint) = createRefs()
//            Box(
//                modifier = Modifier.constrainAs(tabConstraint) {
//                    start.linkTo(parent.start)
//                    end.linkTo(parent.end)
//                    top.linkTo(parent.top)
//                    width = Dimension.fillToConstraints
//                }
//            ) {
//                OoredooTabs(
//                    selectedTab = selectedTab,
//                    onTabSelected = onTabSelected
//                )
//            }
//
//            /* All services box */
//            Box(
//                modifier = Modifier.constrainAs(allServiceConstraint) {
//                    start.linkTo(parent.start)
//                    end.linkTo(parent.end)
//                    top.linkTo(tabConstraint.bottom, margin = OoredooTheme.spacing.huge)
//                    bottom.linkTo(parent.bottom)
//                    width = Dimension.fillToConstraints
//                    height = Dimension.fillToConstraints
//                }
//            ) {
//                when (uiState) {
//                    BaseUiState.Idle,
//                    BaseUiState.Loading -> Box(
//                        modifier = Modifier.fillMaxSize(),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        CircularProgressIndicator()
//                    }
//                    is BaseUiState.Success<*> -> content?.let {
//                        AllServicesGrid(
//                            items = it.services,
//                            horizontal = isObotExpanded,
//                            listState = lazyListState,
//                            onItemClick = onOpenPlans
//                        )
//                    }
//                    is BaseUiState.Error<*> -> Box(
//                        modifier = Modifier.fillMaxSize(),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Text(
//                            text = uiState.msg,
//                            style = MaterialTheme.typography.titleMedium,
//                            color = OoredooTheme.colors.onBackground
//                        )
//                    }
//                }
//            }
//            /* All services */
//        }
//    }
//}
//
//// tile proportions from Figma (464 x 200): height always follows the width
//private const val TileAspectRatio = 464f / 200f
//
///**
// * Collapsed chat: 2-column grid that scrolls vertically.
// * Expanded chat ([horizontal] = true): one row of tiles that scrolls sideways.
// */
//@Composable
//private fun AllServicesGrid(
//    items: List<AllServiceItem>,
//    horizontal: Boolean,
//    listState: LazyListState,
//    onItemClick: (AllServiceItem) -> Unit
//) {
//    if (horizontal) {
//        LazyRow(
//            modifier = Modifier.fillMaxSize(),
//            state = listState,
//            horizontalArrangement = Arrangement.spacedBy(19.dp)
//        ) {
//            items(items, key = { it.id }) { item ->
//                AllServiceTile(
//                    item = item,
//                    onItemClick = { onItemClick(item) },
//                    modifier = Modifier
//                        .fillParentMaxWidth(0.46f)
//                        .aspectRatio(TileAspectRatio)
//                )
//            }
//        }
//        return
//    }
//
//    LazyVerticalGrid(
//        columns = GridCells.Fixed(2),
//        modifier = Modifier.fillMaxSize(),
//        horizontalArrangement = Arrangement.spacedBy(19.dp),
//        verticalArrangement = Arrangement.spacedBy(20.dp)
//    ) {
//        items(items, key = { it.id }) { item ->
//            AllServiceTile(
//                item = item,
//                onItemClick = { onItemClick(item) },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .aspectRatio(TileAspectRatio)
//            )
//        }
//    }
//}
//
//@Composable
//private fun AllServiceTile(
//    item: AllServiceItem,
//    onItemClick: () -> Unit,
//    modifier: Modifier
//) {
//    CategoryTile(
//        title = item.title,
//        icon = when (item.icon) {
//            AllServiceIcon.Home -> R.drawable.ic_home
//            AllServiceIcon.Plan -> R.drawable.ic_plan
//            AllServiceIcon.Business -> R.drawable.ic_bag
//        },
//        style = CategoryTileStyle.Light,
//        showSubtitle = true,
//        subtitle = item.subtitle,
//        onClick = onItemClick,
//        modifier = modifier
//    )
//}
//
//private enum class AllServicesPreviewState {
//    Success,
//    Loading,
//    Error
//}
//
//@Composable
//private fun AllServicesScreenPreviewContent(
//    state: AllServicesPreviewState,
//    selectedTab: AccountType = AccountType.Personal
//) {
//    Ooredoo_Robot_AppTheme {
//        val content = when (selectedTab) {
//            AccountType.Personal -> AllServicesContent(
//                title = "Personal Plans & Services",
//                subtitle = "Mobile, home internet, devices and account services.",
//                footerSubtitle = "Ask about personal plans and services",
//                services = listOf(
//                    AllServiceItem(
//                        id = "home_internet",
//                        title = "Home Internet",
//                        subtitle = "Home+ broadband plans",
//                        icon = AllServiceIcon.Home
//                    ),
//                    AllServiceItem(
//                        id = "devices",
//                        title = "Devices",
//                        subtitle = "Phones, watches and more",
//                        icon = AllServiceIcon.Plan
//                    ),
//                    AllServiceItem(
//                        id = "postpaid",
//                        title = "Postpaid Plans",
//                        subtitle = "Shahry mobile plans",
//                        icon = AllServiceIcon.Plan
//                    ),
//                    AllServiceItem(
//                        id = "prepaid",
//                        title = "Prepaid Plans",
//                        subtitle = "Hala SIMs and plans",
//                        icon = AllServiceIcon.Plan
//                    )
//                )
//            )
//            AccountType.Business -> AllServicesContent(
//                title = "Business Solutions",
//                subtitle = "Connectivity, cloud, operations and digital solutions.",
//                footerSubtitle = "Ask about Ooredoo Business solutions",
//                services = listOf(
//                    AllServiceItem(
//                        id = "business_mobile_plans",
//                        title = "Mobile Plans",
//                        subtitle = "Mobile connectivity for teams",
//                        icon = AllServiceIcon.Plan
//                    ),
//                    AllServiceItem(
//                        id = "business_broadband",
//                        title = "Business Broadband",
//                        subtitle = "Reliable fixed broadband",
//                        icon = AllServiceIcon.Home
//                    ),
//                    AllServiceItem(
//                        id = "cloud_phone",
//                        title = "Cloud Phone",
//                        subtitle = "Virtual phone systems",
//                        icon = AllServiceIcon.Business
//                    ),
//                    AllServiceItem(
//                        id = "microsoft_365",
//                        title = "Microsoft 365",
//                        subtitle = "Cloud productivity tools",
//                        icon = AllServiceIcon.Business
//                    )
//                )
//            )
//        }
//        val uiState = when (state) {
//            AllServicesPreviewState.Success ->
//                BaseUiState.Success(1, stringResource(R.string.all_services_load_success), content)
//            AllServicesPreviewState.Loading -> BaseUiState.Loading
//            AllServicesPreviewState.Error ->
//                BaseUiState.Error(
//                    0,
//                    stringResource(R.string.all_services_load_error),
//                    Unit
//                )
//        }
//
//        AllServicesScreenContent(
//            content = content,
//            uiState = uiState,
//            selectedTab = selectedTab,
//            onTabSelected = {},
//            onBack = {},
//            onOpenPlans = {},
//            onEndConversation = {},
//            chatMessages = listOf(
//                ChatMessage(
//                    text = "Question",
//                    isUser = true
//                ),
//                ChatMessage(
//                    text = "Question",
//                    isUser = true
//                )
//            )
//        )
//    }
//}
//
//@Preview(
//    showSystemUi = true,
//    name = "All Services - Success",
//    device = PreviewDimen.device
//)
//@Composable
//fun AllServicesScreenSuccessPreview() {
//    AllServicesScreenPreviewContent(AllServicesPreviewState.Success)
//}
//
//@Preview(
//    showSystemUi = true,
//    name = "All Services - Loading",
//    device = PreviewDimen.device
//)
//@Composable
//fun AllServicesScreenLoadingPreview() {
//    AllServicesScreenPreviewContent(AllServicesPreviewState.Loading)
//}
//
//@Preview(
//    showSystemUi = true,
//    name = "All Services - Error",
//    device = PreviewDimen.device
//)
//@Composable
//fun AllServicesScreenErrorPreview() {
//    AllServicesScreenPreviewContent(AllServicesPreviewState.Error)
//}
//
//@Preview(
//    showSystemUi = true,
//    name = "All Services - Business",
//    device = PreviewDimen.device
//)
//@Composable
//fun AllServicesBusinessPreview() {
//    AllServicesScreenPreviewContent(
//        AllServicesPreviewState.Success,
//        selectedTab = AccountType.Business
//    )
//}
