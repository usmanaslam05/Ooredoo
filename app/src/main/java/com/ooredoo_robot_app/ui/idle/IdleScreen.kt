package com.ooredoo_robot_app.ui.idle

import com.ooredoo_robot_app.logging.AppLog
import com.ooredoo_robot_app.utils.SpeechMode
import com.ooredoo_robot_app.utils.WakePhrase
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.widget.VideoView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandWhite
import com.ooredoo_robot_app.core.design_system.theme.OoredooShapes
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.ResponsiveScale
import com.ooredoo_robot_app.domain.remote.http.model.idle.IdlePromotion
import com.ooredoo_robot_app.ui.VoiceCommandViewModel
import com.ooredoo_robot_app.ui.components.IdleScreenPromotionContent
import com.ooredoo_robot_app.ui.components.ObotScreen
import com.ooredoo_robot_app.ui.components.OoredooHeader
import com.ooredoo_robot_app.ui.components.UnableToLoad
import androidx.core.net.toUri
import com.ooredoo_robot_app.ui.components.AppLanguages
import com.ooredoo_robot_app.utils.AppManager
import com.ooredoo_robot_app.utils.OoredooAppConstants.AGENT_LANGUAGE

private const val IDLE_VIDEO_PREFERENCES = "idle_video_preferences"
private const val SELECTED_VIDEO_URI_KEY = "selected_video_uri"

@Composable
fun IdleScreen(
    onStart: () -> Unit = {},
    screenViewModel: IdleScreenViewModel = hiltViewModel(),
    voiceCommandViewModel: VoiceCommandViewModel =
        hiltViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity),
    idleVoiceViewModel: IdleVoiceViewModel =
        hiltViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)
) {
    val context = LocalContext.current
    // identifies this screen, so leaving it cannot stop the microphone another screen started
    val owner = remember { Any() }
//    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by screenViewModel.uiState.collectAsStateWithLifecycle()
    val promotions by screenViewModel.promotions.collectAsStateWithLifecycle()
    val connectionState by voiceCommandViewModel.connectionState.collectAsStateWithLifecycle()
    val recognizedText by voiceCommandViewModel.recognizedText.collectAsStateWithLifecycle()
    var showVideoError by remember { mutableStateOf(false) }
    var isNavigatingHome by remember { mutableStateOf(false) }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    val isPreview = LocalInspectionMode.current
    val preferences = remember(context) {
        context.getSharedPreferences(IDLE_VIDEO_PREFERENCES, Context.MODE_PRIVATE)
    }

    var selectedVideoUri by remember(preferences) {
        mutableStateOf(
            preferences.getString(SELECTED_VIDEO_URI_KEY, null)?.let(Uri::parse)
        )
    }

    val videoPickerLauncher = if (isPreview) {
        null
    } else {
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            if (uri != null) {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    preferences.edit()
                        .putString(SELECTED_VIDEO_URI_KEY, uri.toString())
                        .apply()
                } catch (exception: SecurityException) {
                    Toast.makeText(
                        context,
                        context.getString(R.string.idle_video_access_error),
                        Toast.LENGTH_LONG
                    ).show()
                }
                selectedVideoUri = uri
            }
        }
    }

//    LaunchedEffect(selectedVideoUri) {
////        if (selectedVideoUri == null && !isPreview) {
////            videoPickerLauncher?.launch(arrayOf("video/mp4"))
////        }
//    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasAudioPermission = isGranted

//        if(isGranted) voiceCommandViewModel.startAudioListening(owner)
        if (isGranted) {
            if (SpeechMode.useRobotSdk) idleVoiceViewModel.startListening()
            else voiceCommandViewModel.startIdleSpeechRecognition()
        }
    }

    LaunchedEffect(Unit) {
        screenViewModel.fetchPromotionData(
            AppManager.getDeviceId(context)
        )
        screenViewModel.getIdleVideo(
            AppManager.getDeviceId(context)
        ){ videoUri ->
            Log.d("Video_Result",videoUri)
            if(videoUri.isEmpty()){
                if (selectedVideoUri == null && !isPreview) {
                    videoPickerLauncher?.launch(arrayOf("video/mp4", "video/quicktime"))
                }
            } else {
                selectedVideoUri = videoUri.toUri()
            }
        }
        voiceCommandViewModel.setIsFromIdle(true)
        if (!hasAudioPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            /* Start robot listening mode  */
            // Home does not stop its microphone when it is left, so free it first
            AppLog.d("Idle", "Listening for \"Hi Obot\", ${SpeechMode.description}")
            if (voiceCommandViewModel.releaseMicrophone()) {
                if (SpeechMode.useRobotSdk) idleVoiceViewModel.startListening()
                else voiceCommandViewModel.startIdleSpeechRecognition()
            }
        }
    }

    LaunchedEffect(connectionState) {
        when(connectionState){
            is WebSocketConnectionState.Connected -> {
                voiceCommandViewModel.disconnectWebSocket { status, msg ->
                    Toast.makeText(context,msg, Toast.LENGTH_LONG).show()
                }
            }
            else  -> {}
        }
    }

    // not tied to the speech result, which can change while the microphone is being released
    val scope = rememberCoroutineScope()
    val leaveIdle: () -> Unit = {
        if (!isNavigatingHome) {
            isNavigatingHome = true
            scope.launch {
                // leave only once the microphone is free for the next screen
                idleVoiceViewModel.releaseMicrophone()
                if (voiceCommandViewModel.releaseMicrophone()) {
                    voiceCommandViewModel.setIsFromIdle(false)
                    idleVoiceViewModel.requestGreeting()
                    onStart()
                } else {
                    // stay, keep listening for the wake word and let the visitor try again
                    isNavigatingHome = false
                    if (hasAudioPermission) {
                        if (SpeechMode.useRobotSdk) idleVoiceViewModel.startListening()
                        else voiceCommandViewModel.startIdleSpeechRecognition()
                    }
                }
            }
//            voiceCommandViewModel.stopAudioListening(
//                closeWebSocketCOnnection = true,
//                onResult = {
//                    if (it) {
//                        voiceCommandViewModel.setIsFromIdle(false)
//                        onStart()
//                    }
//                }
//            )
        }
    }

    LaunchedEffect(Unit) {
        idleVoiceViewModel.wakePhraseHeard.collect { leaveIdle() }
    }

    // Android recognizer (dev and qa)
    LaunchedEffect(recognizedText) {
        if (!SpeechMode.useRobotSdk && WakePhrase.matches(recognizedText)) {
            AppLog.d("Idle", "\"Hi Obot\" recognized")
            leaveIdle()
        }
    }

    DisposableEffect(voiceCommandViewModel) {
        onDispose {
//            voiceCommandViewModel.stopRobotListening() //FIXME (ROBOT) When connecting to robot
            if (SpeechMode.useRobotSdk) idleVoiceViewModel.stopListening()
            else voiceCommandViewModel.stopIdleSpeechRecognition()
        }
    }


//    ConstraintLayout(
//        modifier = Modifier.fillMaxSize()
//    )
//    {
//        val (videoRef, overlayRef, contentRef, errorRef) = createRefs()
//
//        AndroidView(
//            factory = { context ->
//                VideoView(context).apply {
//                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
//
//                    setOnPreparedListener { player ->
//                        player.isLooping = true
//                        player.setVolume(0f, 0f)
//                        player.start()
//                    }
//
//                    setOnErrorListener { _, what, extra ->
//                        showVideoError = true
//                        true
//                    }
//
//                    tag = selectedVideoUri
//                    selectedVideoUri?.let {
//                        setVideoURI(it)
//                    }
//                }
//            },
//            modifier = Modifier.constrainAs(videoRef) {
//                start.linkTo(parent.start)
//                end.linkTo(parent.end)
//                top.linkTo(parent.top)
//                bottom.linkTo(parent.bottom)
//                width = Dimension.fillToConstraints
//                height = Dimension.fillToConstraints
//            },
//            update = { view ->
//                val uri = selectedVideoUri
//                if (view.tag != uri) {
//                    view.tag = uri
//                    if (uri == null) {
//                        view.stopPlayback()
//                    } else {
//                        view.setVideoURI(uri)
//                    }
//                }
//            }
//        )
//
//        // Dark overlay
//        Box(
//            modifier = Modifier
//                .constrainAs(overlayRef) {
//                    start.linkTo(parent.start)
//                    end.linkTo(parent.end)
//                    top.linkTo(parent.top)
//                    bottom.linkTo(parent.bottom)
//                }
//                .background(Color.Black.copy(alpha = 0.68f))
//        )
//
//        Box(
//            modifier = Modifier.constrainAs(contentRef) {
//                start.linkTo(parent.start)
//                end.linkTo(parent.end)
//                top.linkTo(parent.top)
//                bottom.linkTo(parent.bottom)
//            }
//        ){
//            IdleScreenLayout(
//                state = uiState,
//                promotions = promotions,
//                onStart = {
//                    voiceCommandViewModel.stopAudioListening(
//                        closeWebSocketCOnnection = true,
//                        onResult = {
//                            if (it) {
//                                voiceCommandViewModel.setIsFromIdle(false)
//                                onStart()
//                            }
//                        }
//                    )
//                }
//            )
//        }
//
//        if (showVideoError) {
//            UnableToLoad(
//                modifier = Modifier.constrainAs(errorRef) {
//                    start.linkTo(parent.start)
//                    end.linkTo(parent.end)
//                    top.linkTo(parent.top)
//                    bottom.linkTo(parent.bottom)
//
//                    width = Dimension.fillToConstraints
//                    height = Dimension.wrapContent
//                },
//                message = stringResource(R.string.idle_video_error),
//                retryText = "",
//                btnText1 = stringResource(R.string.common_ok),
//                showBrowseButton = false,
//                onRetryClick = {
//                    showVideoError = false
//                }
//            )
//        }
//    }


    BackHandler(enabled = true) {
        // Leave empty to completely block the back press,
        // or show a Toast / confirmation dialog here.
    }


    Box(
        modifier = Modifier.fillMaxSize()
    ){

        AndroidView(
            factory = { context ->
                VideoView(context).apply {
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    setOnPreparedListener { player ->
                        player.isLooping = true
                        player.setVolume(0f,0f)
                        player.start()
                    }
                    setOnErrorListener { _, what, extra ->
                        // Handle video loading/playback error
                        showVideoError = true
                        true
                    }
                    tag = selectedVideoUri
                    selectedVideoUri?.let { setVideoURI(it) }
                }
            },
            modifier = Modifier
                .fillMaxSize(),
//                    .constrainAs(videoFrame) {
//                        start.linkTo(parent.start, margin = sideMargin)
//                        end.linkTo(parent.end, margin = sideMargin)
//                        top.linkTo(parent.top, margin = topMargin)
//                        width = Dimension.fillToConstraints
//                    }
//                .clip(shape = OoredooShapes.extraLarge),
            update = { view ->
                val uri = selectedVideoUri
                if (view.tag != uri) {
                    view.tag = uri
                    if (uri == null) {
                        view.stopPlayback()
                    } else {
                        view.setVideoURI(uri)
                    }
                }
            }
        )

        // 2. Dark overlay ABOVE the video
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.68f))
        )


        IdleScreenLayout(
            state = uiState,
            promotions = promotions,
            onStart = leaveIdle,
            sendLanguageChangeEvent = { languages ->
                voiceCommandViewModel.sendButton(id = languages.languageTag, event = AGENT_LANGUAGE)
            }
        )

        if (showVideoError) {
            UnableToLoad(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
//                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                message = "There was some error loading the video.",
                retryText = "",
                btnText1 = "Ok",
                showBrowseButton = false,
                onRetryClick = {
                    showVideoError = false
                },
            )
        }
    }

}

@Composable
private fun IdleScreenLayout(
    state: BaseUiState,
    promotions: List<IdlePromotion>,
    onStart: () -> Unit,
    sendLanguageChangeEvent: (AppLanguages) -> Unit
) {
    val context = LocalContext.current

    Ooredoo_Robot_AppTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
//                .background(OoredooTheme.colors.background)
                // "Tap anywhere to start": a tap on any part of the screen starts the session
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onStart
                )
                .padding(top = OoredooTheme.spacing.lg)
        ) {
            OoredooHeader(context, showHomeButton = true, sendLanguageChangeEvent = sendLanguageChangeEvent)
            IdleScreenContent(
                context = context,
                state = state,
                promotions = promotions,
                onStart = onStart
            )
        }
    }
}

@Composable
private fun IdleScreenContent(
    context: Context,
    state: BaseUiState = BaseUiState.Loading,
    promotions: List<IdlePromotion>,
    onStart: () -> Unit = {}
){



    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Box(
        modifier = Modifier.fillMaxSize(),
    ){
//        Image(painter = painterResource(R.drawable.background_glow),
//            contentDescription = stringResource(R.string.idle_background_description),
//            modifier = Modifier.align(Alignment.Center)
//        )




        ConstraintLayout(modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)) {
            val (videoFrame, headline, subtitle, promotionalLayout,
                startButton,
                voiceStartButton,
                divider,
                accessbilityConstraint,
                txtPrivacyConstraint,
                txtKioskConstraint,
                txtAiGuideConstraint
            ) = createRefs()
            val sideMargin = OoredooTheme.spacing.screenHorizontal
            val topMargin = OoredooTheme.spacing.screenVertical
            val headLineMargin = OoredooTheme.spacing.xxl

//            AndroidView(
//                factory = { context ->
//                    VideoView(context).apply {
//                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
//                        setOnPreparedListener { player ->
//                            player.isLooping = true
//                            player.setVolume(0f,0f)
//                            player.start()
//                        }
//                        tag = selectedVideoUri
//                        selectedVideoUri?.let { setVideoURI(it) }
//                    }
//                },
//                modifier = Modifier
//                    .size(
//                        width = 900.dp,
//                        height = 500.dp
//                    )
//                    .constrainAs(videoFrame) {
//                        start.linkTo(parent.start, margin = sideMargin)
//                        end.linkTo(parent.end, margin = sideMargin)
//                        top.linkTo(parent.top, margin = topMargin)
//                        width = Dimension.fillToConstraints
//                    }
//                    .clip(shape = OoredooShapes.extraLarge),
//                update = { view ->
//                    val uri = selectedVideoUri
//                    if (view.tag != uri) {
//                        view.tag = uri
//                        if (uri == null) {
//                            view.stopPlayback()
//                        } else {
//                            view.setVideoURI(uri)
//                        }
//                    }
//                }
//            )


            /* Heading */
            Text(
                text = stringResource(R.string.idle_ai_guide_tagline),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = FontFamily(Font(R.font.rubik_semi_bold)),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp,
                    lineHeight = 24.sp,
                    letterSpacing = if (isRtl) 0.sp else 3.sp
                ),
                color = BrandRed,
//                textAlign = TextAlign.Center,
                modifier = Modifier.constrainAs(txtAiGuideConstraint) {
//                    top.linkTo(parent.top, margin = headLineMargin)
                    bottom.linkTo(headline.top, margin = 20.dp)
                    start.linkTo(headline.start)
//                    width = Dimension.fillToConstraints
                }
            )

            /* Heading */

            /* Headline */

//            Text(
//                text = buildAnnotatedString {
//                    append("${stringResource(R.string.idle_greeting_prefix)} ")
//
//                    withStyle(
//                        style = SpanStyle(
//                            color = BrandRed
//                        )
//                    ) {
//                       append(stringResource(R.string.idle_wake_word_o))
//                    }
//
//                    withStyle(
//                        style = SpanStyle(
//                            color = BrandWhite
//                        )
//                    ) {
//                        append(stringResource(R.string.idle_wake_word_bot))
//                    }
//                },
//                style = MaterialTheme.typography.displayLarge.copy(
//                    fontFamily = FontFamily(Font(R.font.outfit_bold)),
//                    fontWeight = FontWeight.Bold,
//                    fontSize = 100.sp,
//                    lineHeight = 104.sp,
//                    letterSpacing = (-4).sp
//                ),
//                color = OoredooTheme.colors.onBackground,
//                textAlign = TextAlign.Center,
//                modifier = Modifier.constrainAs(headline) {
//                    top.linkTo(parent.top, margin = headLineMargin)
//                    bottom.linkTo(parent.bottom, margin = headLineMargin)
//                    start.linkTo(parent.start, margin = sideMargin)
//                    width = Dimension.fillToConstraints
//                }
//            )


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .constrainAs(headline) {
                        top.linkTo(parent.top, margin = headLineMargin)
                        bottom.linkTo(parent.bottom, margin = headLineMargin)
                        start.linkTo(parent.start, margin = sideMargin)
                        end.linkTo(parent.end, margin = sideMargin)
                        width = Dimension.fillToConstraints
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = stringResource(R.string.idle_greeting_prefix),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = FontFamily(Font(R.font.outfit_bold)),
                        fontWeight = FontWeight.Bold,
                        fontSize = 100.sp,
                        lineHeight = 104.sp,
                        letterSpacing = if (isRtl) 0.sp else (-4).sp
                    ),
                    color = OoredooTheme.colors.onBackground
                )

                Spacer(modifier = Modifier.width(16.dp))

                ObotScreen(
                    modifier = Modifier.wrapContentSize(),
                    isWhite = true
                )
            }
            /* Headline */


            /* Subtitle */

            Text(
                text = stringResource(R.string.idle_subtitle),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = FontFamily(Font(R.font.outfit_regular)),
                    fontWeight = FontWeight.Normal,
                    fontSize = 30.sp,
                    lineHeight = 42.sp, // 140% of 30sp
                    letterSpacing = 0.sp
                ),
                color = Color(0xFFB2FFFFFF),
                textAlign = TextAlign.Center,
                modifier = Modifier.constrainAs(subtitle) {
                    top.linkTo(headline.bottom, margin = 24.dp)
                    start.linkTo(headline.start)
                }
            )

            /* Subtitle */

            /* Promotional Layout */

            Box(
                modifier = Modifier.constrainAs(
                    promotionalLayout
                ){
                    start.linkTo(parent.start, margin = sideMargin)
                    end.linkTo(parent.end, margin = sideMargin)
                    top.linkTo(voiceStartButton.bottom, margin = 56.dp)
                    width = Dimension.fillToConstraints
                },
                contentAlignment = Alignment.Center
            ){
                when (state) {
                    is BaseUiState.Error<*> -> {
                        //FIXME with proper figma error screen.
                        Text(
                            text = state.msg,
                            style = MaterialTheme.typography.bodyLarge,
                            color = OoredooTheme.colors.onBackgroundMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                    BaseUiState.Loading -> {
                        //FIXME with proper figma loading screen.
                        CircularProgressIndicator(
                            color = OoredooTheme.colors.primary
                        )
                    }
                    is BaseUiState.Success<*> -> {
                        IdleScreenPromotionContent(promotions)
                    }
                    else -> {}
                }

            }

            /* Promotional Layout */

            /* Button/Box to start */
            Box(
                modifier = Modifier
                    .constrainAs(startButton) {
                        start.linkTo(parent.start, margin = OoredooTheme.spacing.screenHorizontal)
                        end.linkTo(parent.end, margin = OoredooTheme.spacing.screenHorizontal)
                        top.linkTo(subtitle.bottom, margin = OoredooTheme.spacing.xxl)
                        width = Dimension.fillToConstraints
                    }
            ){
                IdleScreenStartButton(
                    icon = painterResource(R.drawable.ic_tap),
                    onClick = onStart,
                )
            }

            /* Button/Box to start */

            /*Voice Start Button*/
            Box(
                modifier = Modifier.constrainAs(voiceStartButton) {
                    start.linkTo(startButton.start, margin = OoredooTheme.spacing.screenHorizontal)
                    end.linkTo(startButton.end, margin = OoredooTheme.spacing.screenHorizontal)
                    top.linkTo(startButton.bottom, margin = OoredooTheme.spacing.xxl)
                    width = Dimension.fillToConstraints
                }
            ){
                IdleScreenVoiceStartButton()
            }
            /*Voice Start Button*/

            /* Divider */
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .constrainAs(divider) {
                        start.linkTo(parent.start, margin = OoredooTheme.spacing.screenHorizontal)
                        end.linkTo(parent.end, margin = OoredooTheme.spacing.screenHorizontal)
                        // floats in the free space between the buttons and the footer (bias 0.5),
                        // so the footer stays at the bottom on taller / shorter screens
                        top.linkTo(promotionalLayout.bottom, margin = OoredooTheme.spacing.huge)
                        bottom.linkTo(accessbilityConstraint.top, margin = OoredooTheme.spacing.lg)
                        verticalBias = 0.5f
                        width = Dimension.fillToConstraints
                    },
                thickness = 1.dp, color = OoredooTheme.colors.divider
            )
            /* Divider */

            /*Idle Screen Footer*/
            Box(
                modifier = Modifier.constrainAs(accessbilityConstraint){
                    start.linkTo(parent.start, margin = OoredooTheme.spacing.screenHorizontal)
                    bottom.linkTo(parent.bottom, margin = OoredooTheme.spacing.md)
                }
            ){
                AccessibilityBadge()
            }
            /*Idle Screen Footer*/

            /* Privacy and Data Usage */
            Text(
                text = stringResource(R.string.idle_privacy_note),
                style = MaterialTheme.typography.bodySmall,
                color = OoredooTheme.colors.onBackgroundMuted,
                modifier = Modifier
                    .wrapContentSize()
                    .constrainAs(txtPrivacyConstraint) {
                        top.linkTo(accessbilityConstraint.top)
                        start.linkTo(accessbilityConstraint.end)
                        end.linkTo(txtKioskConstraint.start)
                        bottom.linkTo(accessbilityConstraint.bottom)
                    }
            )
            /* Privacy and Data Usage */
            /* Kiosk Usage */
            Text(
                text = stringResource(R.string.idle_kiosk_id),
                style = MaterialTheme.typography.bodySmall,
                color = OoredooTheme.colors.onBackgroundMuted,
                modifier = Modifier
                    .wrapContentSize()
                    .constrainAs(txtKioskConstraint) {
                        top.linkTo(accessbilityConstraint.top)
                        end.linkTo(parent.end, margin = OoredooTheme.spacing.screenHorizontal)
                        bottom.linkTo(accessbilityConstraint.bottom)
                    }
            )

            /* Kiosk Usage */
        }
    }

}


@Composable
fun IdleScreenVoiceStartButton() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md,
            alignment = Alignment.CenterHorizontally),
        modifier = Modifier.fillMaxWidth()


    ) {

        // 1. Icon
        Icon(
            painter = painterResource(R.drawable.ic_mic),
            contentDescription = null,
            tint = OoredooTheme.colors.onBackgroundMuted,
            modifier = Modifier.size(
                width = 23.dp,
                height = 30.dp
            )
        )

        // 2. Secondary Text
        Text(
            text = stringResource(R.string.idle_wake_word_hint),
            style = MaterialTheme.typography.titleLarge,
            color = OoredooTheme.colors.onBackgroundMuted
        )

        // 3. Primary Greeting
        Row(
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "\"${stringResource(R.string.idle_wake_word)}",
                style = MaterialTheme.typography.headlineLarge,
                color = OoredooTheme.colors.onBackground,
                modifier = Modifier.alignByBaseline()
            )

            Spacer(modifier = Modifier.width(8.dp))

            ObotScreen(
                modifier = Modifier.alignBy { it.measuredHeight },
                isWhite = true,
                height = 40.dp
            )
            Text(
                text = "\"",
                style = MaterialTheme.typography.headlineLarge,
                color = OoredooTheme.colors.onBackground,
                modifier = Modifier.alignByBaseline()
            )
        }
    }
}

@Composable
private fun IdleScreenStartButton(
    icon: Painter,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clip(PillShape)
            .background(OoredooTheme.colors.surfaceStrong)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(vertical = OoredooTheme.sizes.buttonMedium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md, Alignment.CenterHorizontally)
        ) {

            // Icon
            Icon(
                painter = icon,
                contentDescription = null,
                tint = OoredooTheme.colors.primary,
                modifier = Modifier.size(OoredooTheme.sizes.iconLg)
            )

            // Primary Text
            Text(
                text = stringResource(R.string.idle_tap_to_start),
                style = MaterialTheme.typography.displaySmall,
                color = OoredooTheme.colors.onSurfaceStrong
            )

            // Vertical Divider

            VerticalDivider(
                modifier = Modifier.height(OoredooTheme.spacing.xxl),
                thickness = OoredooTheme.sizes.divider,
                color = OoredooTheme.colors.background
            )

            // Secondary Text
            Text(
                text = stringResource(R.string.idle_tap_to_start_ar),
                style = MaterialTheme.typography.titleLarge,
                color = OoredooTheme.colors.onSurfaceStrong
            )
        }
    }
}

@Composable
private fun AccessibilityBadge() {
    Row(
        modifier = Modifier
            .clip(PillShape)
            .background(OoredooTheme.colors.surface)
            .padding(
                horizontal = OoredooTheme.spacing.md,
                vertical = OoredooTheme.spacing.xs
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.xs)
    ) {

        // Accessibility Icon
        Icon(
            painter = painterResource(R.drawable.ic_accessibility),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier
                .padding(14.5.dp)
                .size(OoredooTheme.sizes.iconSm)
        )

        // Accessibility Text
        Text(
//            modifier = Modifier.padding(14.5.dp).size(OoredooTheme.sizes.iconSm),
            text = stringResource(R.string.idle_accessibility),
            style = MaterialTheme.typography.labelMedium,
            color = OoredooTheme.colors.onBackground
        )
    }
}

private enum class IdlePreviewLoadState {
    Success,
    Loading,
    Error
}

@Composable
private fun IdleScreenPreviewContent(loadState: IdlePreviewLoadState) {
    val promotions = listOf(
        IdlePromotion(
            badge = stringResource(R.string.idle_promo_badge),
            title = stringResource(R.string.idle_promo_title),
            description = stringResource(R.string.idle_promo_description),
            prompt = stringResource(R.string.idle_promo_ask),
            price = stringResource(R.string.idle_promo_price),
            pricePeriod = stringResource(R.string.idle_promo_period),
            numeral = stringResource(R.string.idle_promo_numeral),
            imageRes = 0,
            imageDescription = stringResource(R.string.idle_promo_image_description),
            arrowDescription = stringResource(R.string.idle_promo_arrow_description)
        )
    )
    val state = when (loadState) {
        IdlePreviewLoadState.Success ->
            BaseUiState.Success(1, stringResource(R.string.idle_load_success), promotions)
        IdlePreviewLoadState.Loading -> BaseUiState.Loading
        IdlePreviewLoadState.Error ->
            BaseUiState.Error(
                0,
                stringResource(R.string.idle_promotions_load_error),
                Unit
            )
    }

    IdleScreenLayout(
        state = state,
        promotions = promotions,
        onStart = {},
        sendLanguageChangeEvent = {}
    )
}

@Preview(
    showSystemUi = true,
    name = "Idle - Success",
    device = "spec:width=1080px,height=1920px,dpi=160"
)
@Composable
fun IdleScreenSuccessPreview() {
    IdleScreenPreviewContent(IdlePreviewLoadState.Success)
}

@Preview(
    showSystemUi = true,
    name = "Idle - Loading",
    device = "spec:width=1080px,height=1920px,dpi=160"
)
@Composable
fun IdleScreenLoadingPreview() {
    IdleScreenPreviewContent(IdlePreviewLoadState.Loading)
}

@Preview(
    showSystemUi = true,
    name = "Idle - Error",
    device = "spec:width=1080px,height=1920px,dpi=160"
)
@Composable
fun IdleScreenErrorPreview() {
    IdleScreenPreviewContent(IdlePreviewLoadState.Error)
}