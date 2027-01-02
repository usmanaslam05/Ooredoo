package com.ooredoo_robot_app.ui.home

import com.ooredoo_robot_app.utils.SpeechMode
import com.ooredoo_robot_app.ui.components.localized
import com.ooredoo_robot_app.core.design_system.theme.HomeHeadlineStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.activity.ComponentActivity
import android.widget.Toast
import com.ooredoo_robot_app.ui.BotStatus
import com.ooredoo_robot_app.ui.idle.IdleVoiceViewModel
import com.ooredoo_robot_app.ui.rememberAudioListening
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import com.ooredoo_robot_app.ui.components.OoredooFooter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.ui.components.SummitLayout
import androidx.compose.foundation.layout.Row
import com.ooredoo_robot_app.ui.components.CategoryTile
import com.ooredoo_robot_app.ui.components.CategoryTileStyle
import com.ooredoo_robot_app.ui.components.MobilePlans
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.designSize
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.core.design_system.theme.OoredooShapes
import com.ooredoo_robot_app.core.design_system.theme.Paper
import com.ooredoo_robot_app.ui.components.HomeScreenPromotionContent
import com.ooredoo_robot_app.ui.components.ObotIcon
import com.ooredoo_robot_app.ui.components.OoredooHeader
import com.ooredoo_robot_app.ui.components.RadialGradientDecoration
import com.ooredoo_robot_app.utils.PreviewDimen
import com.ooredoo_robot_app.domain.remote.http.model.home.HomeCategory
import com.ooredoo_robot_app.domain.remote.http.model.home.HomePromotion
import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import com.ooredoo_robot_app.ui.VoiceCommandViewModel
import com.ooredoo_robot_app.ui.components.Loader
import com.ooredoo_robot_app.utils.DateTimeManager
import kotlin.math.abs
import kotlin.math.sin


@Composable
fun HomeScreen(
    homeScreenViewModel: HomeScreenViewModel = hiltViewModel(),
    // Activity-scoped: must be the same instance MainActivity collects `destinations` from.
    voiceCommandViewModel: VoiceCommandViewModel =
        hiltViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity),
    idleVoiceViewModel: IdleVoiceViewModel =
        hiltViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity),
    onOpenPlans: (String) -> Unit = {},
    onOpenAllServices: (isQuickExplore: Boolean) -> Unit = {_,->},
    onOpenBooths: () -> Unit = {},
    onHomeClick: () -> Unit = {}
){
    val context = LocalContext.current
    val homePromotions by homeScreenViewModel.homePromotions.collectAsStateWithLifecycle()
    val homeCategories by homeScreenViewModel.homeCategories.collectAsStateWithLifecycle()
    val promotionsLoader by homeScreenViewModel.promotionsLoader.collectAsStateWithLifecycle()
    val categoriesLoader by homeScreenViewModel.categoriesLoader.collectAsStateWithLifecycle()
    val uiState by homeScreenViewModel.uiState.collectAsStateWithLifecycle()
    val connectionState by voiceCommandViewModel.connectionState.collectAsStateWithLifecycle()
    val isListening by voiceCommandViewModel.isListening.collectAsStateWithLifecycle()
    val isSoundEnabled by voiceCommandViewModel.isSoundEnabled.collectAsStateWithLifecycle()
    val agentInputState by voiceCommandViewModel.agentInputState.collectAsStateWithLifecycle()
    val botStatus by voiceCommandViewModel.botStatus.collectAsStateWithLifecycle()
    // read lazily so only the waveform redraws when the level changes
    val audioLevel = voiceCommandViewModel.audioLevel.collectAsStateWithLifecycle()

    /* Microphone service (same as Idle): starts when Home opens, footer buttons start / stop it */
    val startAudioListening = rememberAudioListening(voiceCommandViewModel, connectOnStart = true)

    /* Old SpeechRecognizer based start, replaced by the audio service above */
//    val permissionLauncher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.RequestPermission()
//    ) { isGranted ->

//        if (isGranted) {
//            /* start listening with robot listening method */
//            voiceCommandViewModel.startListening()
//        }
//    }

    // connection / microphone failures
//    LaunchedEffect(Unit) {
////        voiceCommandViewModel.voiceError.collect {
////            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
////        }
//    }

//    LaunchedEffect(Unit) {
//        idleVoiceViewModel.takePendingGreeting()?.let { greeting ->
//            if (SpeechMode.useRobotSdk) idleVoiceViewModel.speakWithRobot(greeting)
//            else voiceCommandViewModel.speak(greeting)
//        }
//    }

    LaunchedEffect(Unit) {
        homeScreenViewModel.getAllHomePromotions()
        homeScreenViewModel.getAllHomeCategories()


        /* When we land on home screen we initiate a visitor session.
        * For visitor session we will start the web socket connection.*/

        voiceCommandViewModel.establishWebSocketConnection()

        /* For any web socket connection error */
        voiceCommandViewModel.voiceError.collect {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
        }
    }


//    LaunchedEffect(connectionState) {
//        when(connectionState){
//            is WebSocketConnectionState.Connected -> {
//                val hasPermission = ContextCompat.checkSelfPermission(
//                    context,
//                    Manifest.permission.RECORD_AUDIO
//                ) == PackageManager.PERMISSION_GRANTED

//                if (hasPermission) {
//                    /* start listening with robot listening method */
//                    voiceCommandViewModel.startListening()
//                } else {
//                    permissionLauncher.launch(
//                        Manifest.permission.RECORD_AUDIO
//                    )
//                }
//            }
//            is WebSocketConnectionState.Disconnected -> {
//                voiceCommandViewModel.stopListening()
//            }
//            else -> {}
//        }
//    }

    HomeScreenLayout(
        uiState = uiState,
        connectionState = connectionState,
        promotions = homePromotions,
        categories = homeCategories,
        isListening = isListening,
        isSoundEnabled = isSoundEnabled,
        botStatus = botStatus,
        audioLevel = { audioLevel.value },
        promotionsLoader = promotionsLoader,
        categoriesLoader = categoriesLoader,
        onOpenPlans = {
            sectionKey(it, homeCategories)?.let(voiceCommandViewModel::openSection)
            onOpenPlans(it)
        },
        isVoiceEnabled = agentInputState?.voiceEnabled ?: true,
        onOpenAllServices = {
            voiceCommandViewModel.openSection("all_services")
            onOpenAllServices(it)
        },
        onOpenBooths = onOpenBooths,
        onHomeClick = onHomeClick,
        onSpeakClick = startAudioListening,
        onSoundClick = voiceCommandViewModel::toggleSound,
        // explicit stop: stops the microphone and closes the web socket
        onStopClick = { voiceCommandViewModel.stopAudioListening(closeWebSocketCOnnection = false,onResult = {}) },
//        onSpeakClick = {
//            voiceCommandViewModel.establishWebSocketConnection()
//        },
//        onStopClick = {
//            voiceCommandViewModel.disconnectWebSocket{ status, msg ->
//                //FIXME
//            }
//        },
    )
}

/** The screen.section_opened key of a tapped tile (its title), null when it is not a section. */
private fun sectionKey(title: String, categories: List<HomeCategory>): String? =
    when (val category = categories.firstOrNull {
        (it as? HomeCategory.Tile)?.title == title || (it as? HomeCategory.MobilePlan)?.title == title
    }) {
        is HomeCategory.MobilePlan -> "postpaid"
        is HomeCategory.Tile -> when (category.id) {
            "home_internet", "business" -> category.id
            "get_esim" -> "esim"
            else -> null
        }
        null -> null
    }

@Composable
private fun HomeScreenLayout(
    uiState: HomeScreenState,
    connectionState: WebSocketConnectionState,
    promotions: List<HomePromotion>,
    categories: List<HomeCategory>,
    promotionsLoader: Boolean,
    categoriesLoader: Boolean,
    isListening: Boolean,
    isVoiceEnabled: Boolean,
    isSoundEnabled: Boolean,
    botStatus: BotStatus = BotStatus.Ready,
    audioLevel: (() -> Float)? = null,
    onOpenPlans: (String) -> Unit,
    onOpenAllServices: (isQuickExplore: Boolean) -> Unit,
    onOpenBooths: () -> Unit,
    onHomeClick: () -> Unit,
    onSpeakClick: () -> Unit,
    onStopClick: () -> Unit,
    onSoundClick: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize()
            .background(Paper)
    ){
        // Glow behind everything: 960 x 960 at (420, -340) in Figma, so it bleeds off the top-right
        RadialGradientDecoration(
            modifier = Modifier.offset(x = 420.dp, y = (-340).dp)
        )

        ConstraintLayout(modifier = Modifier.fillMaxSize()) {
            val (headerRef, contentRef, footerRef) = createRefs()

            OoredooHeader(
                showVenue = true,
                showHomeButton = true,
                onHomeClick = onHomeClick,
                modifier = Modifier.constrainAs(headerRef) {
                    top.linkTo(parent.top, margin = 50.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                },
                clockColor = Color.Black,
                sendLanguageChangeEvent = {}
            )

            // Fills the space between the header and the footer
            HomeScreenContent(
                promotionState = uiState.promotionsState,
                categoryState = uiState.categoriesState,
                promotions = promotions,
                categories = categories,
                promotionLoader = promotionsLoader,
                categoriesLoader = categoriesLoader,
                onOpenPlans = { id ->
                    onOpenPlans(id)
                },
                onOpenAllServices = onOpenAllServices,
                onOpenBooths = onOpenBooths,
                modifier = Modifier.constrainAs(contentRef) {
                    top.linkTo(headerRef.bottom, margin = OoredooTheme.spacing.xxl)
                    bottom.linkTo(footerRef.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
            )

            OoredooFooter(
                isListening = isListening,
                isSoundEnabled = isSoundEnabled,
                isVoiceInputEnabled = isVoiceEnabled,
                botStatus = botStatus,
                audioLevel = audioLevel,
                onStopClick = onStopClick,
                onSoundClick = onSoundClick,
                onSpeakClick = {
                    onSpeakClick()
                },
                onTypeClick = {
                    /* Here we will  */
                    onOpenAllServices(true)
                },
                // same status as the chat: Ready, Listening, Thinking ..., Speaking ...
                speakTitle = when(connectionState){
                    is WebSocketConnectionState.Connecting -> stringResource(R.string.footer_connecting)
                    is WebSocketConnectionState.Disconnecting -> stringResource(R.string.footer_disconnecting)
                    is WebSocketConnectionState.Disconnected -> stringResource(R.string.footer_tap_to_speak)
                    is WebSocketConnectionState.Failed -> connectionState.message
                    is WebSocketConnectionState.Connected -> {
                        if(isListening) stringResource(botStatus.labelRes) else stringResource(R.string.footer_tap_to_speak)
                    }
                },
                speakSubtitle = when(connectionState){
                    is WebSocketConnectionState.Connected -> {
                        if(isListening) stringResource(R.string.footer_tap_to_stop) else stringResource(R.string.footer_speak_subtitle)
                    }
                    is WebSocketConnectionState.Disconnected -> stringResource(R.string.footer_speak_subtitle)
                    else -> ""
                },
                connectionState = connectionState,
                showRoundButtons = true,
                modifier = Modifier
                    .padding(horizontal = OoredooTheme.spacing.screenHorizontal)
                    .constrainAs(footerRef) {
                        bottom.linkTo(parent.bottom, margin = 50.dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    }
            )
        }
    }
}

// category tiles fill the width of their column
private val TileModifier = Modifier.fillMaxWidth().height(170.dp)

@Composable
private fun HomeCategoryTile(
    category: HomeCategory.Tile,
    onClick: (String) -> Unit
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    CategoryTile(
        // shown in the visitor's language; the English title stays the key of the click
        title = localized(category.title, category.titleAr, isRtl),
        onClick = { onClick(category.title) },
        modifier = TileModifier,
        icon = when (category.iconKey) {
            "home" -> R.drawable.ic_home_1
            "esim" -> R.drawable.ic_esim
            "business" -> R.drawable.ic_bag_unfilled
            else -> error("Unsupported home category icon: ${category.iconKey}")
        },
        showSubtitle = false
        /*style = when (category.style) {
            HomeCategory.Style.Dark -> CategoryTileStyle.Dark
            HomeCategory.Style.Tinted -> CategoryTileStyle.Tinted
            HomeCategory.Style.Light -> CategoryTileStyle.Light
        }*/
    )
}

@Composable
private fun HomeScreenContent(
    promotionState: BaseUiState,
    categoryState: BaseUiState,
    promotions: List<HomePromotion>,
    categories: List<HomeCategory>,
    promotionLoader: Boolean,
    categoriesLoader: Boolean,
    onOpenPlans: (String) -> Unit,
    onOpenAllServices: (isQuickExplore: Boolean) -> Unit,
    onOpenBooths: () -> Unit,
    modifier: Modifier = Modifier
){
    val context = LocalContext.current
    val spacing = OoredooTheme.spacing
    val colors = OoredooTheme.colors
    ConstraintLayout(
        modifier = modifier
            .padding(horizontal = spacing.screenHorizontal)
    ){
        val (
            greeting,
            subtitle,
            icon,
            promotionHomeScreenConstraint,
            categoryTitle,
            categoryGrid,
            summitTitle,
            summitCards
        ) = createRefs()



        // Eyebrow
        Text(
            text = DateTimeManager.getGreetingTextAccordingToTime(context),
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
            color = colors.primary,
            modifier = Modifier.constrainAs(greeting) {
                start.linkTo(parent.start)
                top.linkTo(parent.top, margin = spacing.huge)
            }
        )

        // Headline: black line + red line
        val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        Text(
            text = buildAnnotatedString {
                append(stringResource(R.string.home_headline_prefix).uppercase())
                append('\n')
                append(stringResource(R.string.home_headline_highlight).uppercase())
//                withStyle(SpanStyle(color = colors.primary)) {}
            },
            // letter spacing would break the joined Arabic letters
            style = if (isRtl) HomeHeadlineStyle.copy(letterSpacing = 0.sp) else HomeHeadlineStyle,
            color = colors.onBackground,
            modifier = Modifier.constrainAs(subtitle) {
                start.linkTo(parent.start)
                top.linkTo(greeting.bottom, margin = spacing.xs)
            }
        )

        // obot avatar: 150 x 150 on the 21.5" tablet (1080 px wide), scaled by screen width (see designSize)
        Box(
            modifier = Modifier
                .size(designSize(200f))
                .constrainAs(icon) {
                    end.linkTo(parent.end)
                    top.linkTo(subtitle.top, margin = spacing.lg)
                    bottom.linkTo(subtitle.bottom, margin = spacing.lg)
                }
        ){
            ObotIcon(modifier = Modifier.fillMaxSize())
        }

        /* Promotional Content */
        Box(
            modifier = Modifier.constrainAs(
                promotionHomeScreenConstraint
            ){
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                top.linkTo(subtitle.bottom, margin = spacing.xl)
                bottom.linkTo(if(categoriesLoader) categoryGrid.top else categoryTitle.top, margin = spacing.xl)
                width = Dimension.fillToConstraints
//                height = Dimension.fillToConstraints
            }.clip(OoredooShapes.medium),
            contentAlignment = Alignment.Center
        ){
            when (promotionState) {
                is BaseUiState.Error<*> -> {
                    Text(promotionState.msg)//FIXME with correct error message
                }
                is BaseUiState.Loading -> {
                    if (promotionLoader) {
                        Loader()
                    }
                }
                is BaseUiState.Success<*> -> {
                    HomeScreenPromotionContent(
                        onViewOfferClick = onOpenPlans,
                        promotions = promotions
                    )
                }
                else -> {}
            }

        }
        /* Promotional Content */

        /* Browse by category. */
        when (categoryState) {
            BaseUiState.Loading -> {
                if (categoriesLoader) {
                    Box(
                        modifier = Modifier.constrainAs(categoryGrid) {
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            top.linkTo(promotionHomeScreenConstraint.bottom, margin = spacing.md)
                            bottom.linkTo(summitCards.top, margin = spacing.md)
                            width = Dimension.fillToConstraints
                        },
                        contentAlignment = Alignment.Center
                    ){
                        Loader()
                    }
                }
            }
            is BaseUiState.Success<*> -> {
                Text(
                    text = stringResource(R.string.home_browse_by_category),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground,
                    modifier = Modifier.constrainAs(categoryTitle) {
                        start.linkTo(parent.start)
                        bottom.linkTo(categoryGrid.top, margin = spacing.xl)
                    }
                )

                val mobilePlans = categories
                    .filterIsInstance<HomeCategory.MobilePlan>()
                    .firstOrNull()
                val categoryTiles = categories.filterIsInstance<HomeCategory.Tile>()

                Box(
                    modifier = Modifier.constrainAs(categoryGrid) {
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        top.linkTo(promotionHomeScreenConstraint.bottom, margin = spacing.md)
                        bottom.linkTo(summitCards.top, margin = spacing.md)
                        width = Dimension.fillToConstraints
                    },
                    contentAlignment = Alignment.Center
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        if (mobilePlans != null) {
                            MobilePlans(
                                title = localized(mobilePlans.title, mobilePlans.titleAr, isRtl),
                                subtitle = localized(mobilePlans.subtitle, mobilePlans.subtitleAr, isRtl),
                                modifier = Modifier.weight(309f),
                                // the card reports the shown title, the click needs the English one
                                onClick = { onOpenPlans(mobilePlans.title) }
                            )
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                            modifier = Modifier.weight(289f)
                        ) {
                            for (category in categoryTiles.take(2)) {
                                HomeCategoryTile(category = category, onClick = onOpenPlans)
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                            modifier = Modifier.weight(289f)
                        ) {
                            for (category in categoryTiles.drop(2)) {
                                HomeCategoryTile(category = category, onClick = onOpenPlans)
                            }
                            CategoryTile(
                                title = stringResource(R.string.home_category_all_services),
                                onClick = { onOpenAllServices(false) },
                                modifier = TileModifier,
                                icon = R.drawable.ic_view_all_services,
                                style = CategoryTileStyle.Light
                            )
                        }
                    }
                }
            }
            is BaseUiState.Error<*> -> Text(categoryState.msg)
            else -> Unit
        }
//        Text(
//            text = stringResource(R.string.home_browse_by_category),
//            style = MaterialTheme.typography.headlineMedium,
//            color = colors.onBackground,
//            modifier = Modifier.constrainAs(categoryTitle) {
//                start.linkTo(parent.start)
//                bottom.linkTo(categoryGrid.top, margin = spacing.xl)
//            }
//        )

//        // Widths are weights (design widths 309 / 289 / 289), so the row fills the screen width
//        Box(
//            modifier = Modifier.constrainAs(categoryGrid) {
//                start.linkTo(parent.start)
//                end.linkTo(parent.end)
//                top.linkTo(promotionHomeScreenConstraint.bottom, margin = spacing.md)
//                bottom.linkTo(summitCards.top, margin = spacing.md)
//                width = Dimension.fillToConstraints
//            },
//            contentAlignment = Alignment.Center
//        )
//        {
//            when (categoryState) {
//                BaseUiState.Loading -> {
//                    if (categoriesLoader) {
//                        CircularProgressIndicator(color = BrandRed)
//                    }
//                }
//                is BaseUiState.Success<*> -> {
//                    val mobilePlans = categories
//                        .filterIsInstance<HomeCategory.MobilePlan>()
//                        .firstOrNull()
//                    val categoryTiles = categories.filterIsInstance<HomeCategory.Tile>()
//
//                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
//                        if (mobilePlans != null) {
//                            MobilePlans(
//                                title = stringResource(mobilePlans.titleRes),
//                                subtitle = stringResource(mobilePlans.subtitleRes),
//                                modifier = Modifier.weight(309f),
//                                onClick = onOpenPlans
//                            )
//                        }
//
//                        Column(
//                            verticalArrangement = Arrangement.spacedBy(20.dp),
//                            modifier = Modifier.weight(289f)
//                        ) {
//                            for (category in categoryTiles.take(2)) {
//                                HomeCategoryTile(category = category, onClick = onOpenPlans)
//                            }
//                        }
//
//                        Column(
//                            verticalArrangement = Arrangement.spacedBy(20.dp),
//                            modifier = Modifier.weight(289f)
//                        ) {
//                            for (category in categoryTiles.drop(2)) {
//                                HomeCategoryTile(category = category, onClick = onOpenPlans)
//                            }
//                            CategoryTile(
//                                title = stringResource(R.string.home_category_all_services),
//                                onClick = onOpenAllServices,
//                                modifier = TileModifier,
//                                icon = R.drawable.ic_view_all_service,
//                                style = CategoryTileStyle.Light
//                            )
//                        }
//                    }
//                }
//                is BaseUiState.Error<*> -> Text(categoryState.msg)
//                else -> Unit
//            }
//        }

        /* Browse by category. */

        /* At the summit */
        Text(
            text = stringResource(R.string.home_at_the_summit),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.onBackground,
            modifier = Modifier.constrainAs(summitTitle) {
                start.linkTo(parent.start)
                // sits right above the cards, which are pinned to the bottom of the content area
                bottom.linkTo(summitCards.top, margin = spacing.lg)
            }
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.constrainAs(summitCards) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
                // pinned to the bottom of the content area, so they never go under the footer
                bottom.linkTo(parent.bottom, margin = spacing.huge)
            }
        ) {
            // TODO: replace the placeholder images with the exported Figma previews
            SummitLayout(
                title = stringResource(R.string.home_find_a_booth),
                onClick = onOpenBooths,
                subtitle = stringResource(R.string.home_booth_subtitle),
                modifier = Modifier.weight(1f),
                icon = R.drawable.ic_location,
                image = painterResource(R.drawable.img_bg_booth)
            )
            SummitLayout(
                title = stringResource(R.string.home_selfie_title),
                subtitle = stringResource(R.string.home_selfie_subtitle),
                modifier = Modifier.weight(1f),
                icon = R.drawable.ic_camera,
                image = painterResource(R.drawable.img_bg_selfie)
            )
        }
        /* At the summit */
    }
}


private enum class HomePreviewLoadState {
    Success,
    Loading,
    Error
}

@Composable
private fun HomeScreenPreviewContent(loadState: HomePreviewLoadState) {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        val promotions = listOf(
            HomePromotion(
                badge = stringResource(R.string.idle_promo_badge),
                title = stringResource(R.string.idle_promo_title),
                description = stringResource(R.string.idle_promo_description),
                prompt = stringResource(R.string.idle_promo_view_offer),
                price = stringResource(R.string.idle_promo_price),
                pricePeriod = stringResource(R.string.idle_promo_period),
                numeral = stringResource(R.string.idle_promo_numeral),
                imageDescription = stringResource(R.string.idle_promo_image_description),
                arrowDescription = stringResource(R.string.idle_promo_arrow_description)
            )
        )
        val categories = listOf(
            HomeCategory.MobilePlan(
                title = stringResource(R.string.home_mobile_plans_title),
                subtitle = stringResource(R.string.home_mobile_plans_subtitle)
            ),
            HomeCategory.Tile(
                id = "home_internet",
                title = stringResource(R.string.home_category_home_internet),
                iconKey = "home",
                style = HomeCategory.Style.Dark
            ),
            HomeCategory.Tile(
                id = "prepaid_plans",
                title = stringResource(R.string.home_category_e_sim),
                iconKey = "esim",
                style = HomeCategory.Style.Light
            ),
            HomeCategory.Tile(
                id = "business",
                title = stringResource(R.string.home_category_business),
                iconKey = "business",
                style = HomeCategory.Style.Light
            )
        )
        val promotionsState = when (loadState) {
            HomePreviewLoadState.Success ->
                BaseUiState.Success(1, stringResource(R.string.home_load_success), promotions)
            HomePreviewLoadState.Loading -> BaseUiState.Loading
            HomePreviewLoadState.Error ->
                BaseUiState.Error(
                    0,
                    stringResource(R.string.home_promotions_load_error),
                    Unit
                )
        }
        val categoriesState = when (loadState) {
            HomePreviewLoadState.Success ->
                BaseUiState.Success(1, stringResource(R.string.home_load_success), categories)
            HomePreviewLoadState.Loading -> BaseUiState.Loading
            HomePreviewLoadState.Error ->
                BaseUiState.Error(
                    0,
                    stringResource(R.string.home_categories_load_error),
                    Unit
                )
        }

        HomeScreenLayout(
            uiState = HomeScreenState(
                promotionsState = promotionsState,
                categoriesState = categoriesState
            ),
            promotions = promotions,
            categories = categories,
            isListening = false,
            promotionsLoader = loadState == HomePreviewLoadState.Loading,
            categoriesLoader = loadState == HomePreviewLoadState.Loading,
            onOpenPlans = {},
            onOpenAllServices = {},
            onOpenBooths = {},
            onHomeClick = {},
            onSpeakClick = {},
            onStopClick = {},
            onSoundClick = {},
            isSoundEnabled = true,
            isVoiceEnabled = true,
            connectionState = WebSocketConnectionState.Disconnected
        )
    }
}



@Composable
fun AnimatedVoiceWaveform(
    modifier: Modifier = Modifier,
    isAnimating: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(
        label = "VoiceWave"
    )

    val barCount = 35

    val animatedHeights = (0 until barCount).map { index ->
        val phase = index * 0.35f

        val height by infiniteTransition.animateFloat(
            initialValue = 0.15f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 600 + (index * 35),
                    easing = FastOutSlowInEasing,
                    delayMillis = index * 25
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "WaveBar$index"
        )

        height
    }

    Canvas(modifier = modifier) {
        val barWidth = 3.dp.toPx()
        val spacing = 5.dp.toPx()
        val centerY = size.height / 2

        animatedHeights.forEachIndexed { index, animatedHeight ->

            val variation = abs(
                sin(index * 0.35f)
            )

            val barHeight = if (isAnimating) {
                size.height * animatedHeight * (0.3f + variation * 0.7f)
            } else {
                size.height * 0.12f
            }

            val x = index * (barWidth + spacing)

            drawRoundRect(
                color = Color.White.copy(alpha = 0.75f),
                topLeft = Offset(
                    x = x,
                    y = centerY - barHeight / 2
                ),
                size = Size(
                    width = barWidth,
                    height = barHeight
                ),
                cornerRadius = CornerRadius(barWidth)
            )
        }
    }
}


@Preview(
    showSystemUi = true,
    name = "Home - Success",
    device = PreviewDimen.device
)
@Composable
fun HomeScreenSuccessPreview() {
    HomeScreenPreviewContent(HomePreviewLoadState.Success)
}

@Preview(
    showSystemUi = true,
    name = "Home - Loading",
    device = PreviewDimen.device
)
@Composable
fun HomeScreenLoadingPreview() {
    HomeScreenPreviewContent(HomePreviewLoadState.Loading)
}

@Preview(
    showSystemUi = true,
    name = "Home - Error",
    device = PreviewDimen.device
)
@Composable
fun HomeScreenErrorPreview() {
    HomeScreenPreviewContent(HomePreviewLoadState.Error)
}

@Preview(
    showSystemUi = true,
    name = "Home - Error",
    device = PreviewDimen.device
)
@Composable
fun VoiceWave() {
    AnimatedVoiceWaveform()
}
