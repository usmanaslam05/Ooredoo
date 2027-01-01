package com.ooredoo_robot_app.ui.components

import com.ooredoo_robot_app.domain.remote.http.model.chat.ChatSuggestion
import androidx.compose.ui.res.stringResource
import com.ooredoo_robot_app.ui.BotStatus
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.HomeBackgroundColor
import com.ooredoo_robot_app.core.design_system.theme.OutfitFamily
import com.ooredoo_robot_app.core.design_system.theme.Paper
import com.ooredoo_robot_app.core.design_system.theme.PaperGray
import com.ooredoo_robot_app.core.design_system.theme.RubikFamily
import com.ooredoo_robot_app.core.design_system.theme.labelColor
import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import com.ooredoo_robot_app.utils.PreviewDimen

@Composable
fun ProductServicesEnquiries(
    title: String,
    subtitle: String,
    backLabel: String = stringResource(R.string.header_home),
    isSwipeForMore: Boolean = false,
    onBack: () -> Unit = {},
    showRoundIcons: Boolean = true,
    isObotExpanded: Boolean,
    showInputText: Boolean,
    onEndConversation: () -> Unit = {},
    footerSubtitle: String = stringResource(R.string.footer_speak_subtitle), // small text under "Tap to speak"
    footerTitle: String? = null, // null = footer's own "Tap to speak"
    // voice footer state (defaults keep the old look for screens that are not wired yet)
    connectionState: WebSocketConnectionState = WebSocketConnectionState.Disconnected,
    isListening: Boolean = false,
    isSoundEnabled: Boolean = true,
    isVoiceInputEnabled: Boolean = true,
    watchOnPhone: Boolean,
    recognizedText: String,
    botStatus: BotStatus = BotStatus.Ready,
    audioLevel: (() -> Float)? = null,
    chatMessages: List<ChatMessage>,
    suggestions: List<ChatSuggestion> = emptyList(),
    onSpeakClick: () -> Unit = {},
    onStopClick: () -> Unit = {},
    onSoundClick: () -> Unit = {},
    onTypeClick: () -> Unit = {},
    onVideoQrClick: () -> Unit,
    onMessageSend: (String) -> Unit = {}, // typed chat message
    onSuggestionClick: (ChatSuggestion) -> Unit = {},
    onPhraseButtonClick: (String) -> Unit = {},
    onPlanCardClick: (ChatPlanCard) -> Unit = {},
    onObotExpandedChange: (Boolean) -> Unit = {},
    onStartSpeechRecognition: () -> Unit,
    onHomeClick: () -> Unit,
    // isObotExpanded: true when the chat is dragged up (show cards in a row), false = grid
    showBack: Boolean = true,
    chatExpandable: Boolean = true,
    onViewChat: () -> Unit = {}, // only used when the chat cannot expand
    content: @Composable (isObotExpanded: Boolean) -> Unit = {}

){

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
                onHomeClick = onHomeClick,
                showHomeButton = true,
                showAccessibility = false,
                sendLanguageChangeEvent = {},
                modifier = Modifier.constrainAs(headerRef) {
                    top.linkTo(parent.top, margin = 50.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
            )

            // Fills the space between the header and the footer
            ProductServicesEnquiriesContent(
                title = title,
                subtitle = subtitle,
                backLabel = backLabel,
                onBack = onBack,
                isObotExpanded = isObotExpanded,
                connectionStatus = connectionState,
                botStatus = botStatus,
                chatMessages = chatMessages,
                suggestions = suggestions,
                showInputText = showInputText,
                recognizedText = recognizedText,
                isSwipeForMore = isSwipeForMore,
                onEndConversation = onEndConversation,
                watchOnPhone = watchOnPhone,
                onObotExpandedChange = onObotExpandedChange,
                content = content,
                showBack = showBack,
                chatExpandable = chatExpandable,
                onViewChat = onViewChat,
                modifier = Modifier.constrainAs(contentRef) {
                    top.linkTo(headerRef.bottom)
                    bottom.linkTo(footerRef.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                },
                onMessageSend = onMessageSend,
                onSuggestionClick = onSuggestionClick,
                onPhraseButtonClick = onPhraseButtonClick,
                onPlanCardClick = onPlanCardClick,
                onStartSpeechRecognition = onStartSpeechRecognition,
                onVideoQrClick = onVideoQrClick
            )

            /* Ooredoo Foooter */
            OoredooFooter(
                connectionState = connectionState,
                isListening = isListening,
                isSoundEnabled = isSoundEnabled,
                isVoiceInputEnabled = isVoiceInputEnabled,
                botStatus = botStatus,
                audioLevel = audioLevel,
                onSpeakClick = onSpeakClick,
                onStopClick = onStopClick,
                onSoundClick = onSoundClick,
                onTypeClick = onTypeClick,
                speakTitle = footerTitle,
                showRoundButtons = showRoundIcons,
                speakSubtitle = footerSubtitle,
                modifier = Modifier
                    .padding(horizontal = OoredooTheme.spacing.screenHorizontal)
                    .constrainAs(footerRef) {
                        bottom.linkTo(parent.bottom, margin = 50.dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    }
            )
            /* Ooredoo Foooter */
        }
    }
}

@Composable
fun ProductServicesEnquiriesContent(
    modifier: Modifier = Modifier,
    watchOnPhone: Boolean,
    backLabel: String = if(!watchOnPhone)stringResource(R.string.header_home) else "",
    isSwipeForMore: Boolean,
    isObotExpanded: Boolean,
    showInputText: Boolean,
    connectionStatus: WebSocketConnectionState,
    botStatus: BotStatus = BotStatus.Ready,
    chatMessages : List<ChatMessage>,
    suggestions: List<ChatSuggestion> = emptyList(),
    title: String = "All Plans & Services",
    subtitle: String = "Plans, devices and more — for you or your business.",
    recognizedText: String,
    onBack: () -> Unit = {},
    onVideoQrClick: () -> Unit,
    onEndConversation: () -> Unit = {},
    onObotExpandedChange: (Boolean) -> Unit = {},
    onMessageSend: (String) -> Unit = {},
    onSuggestionClick: (ChatSuggestion) -> Unit = {},
    onPhraseButtonClick: (String) -> Unit = {},
    onPlanCardClick: (ChatPlanCard) -> Unit = {},
    onStartSpeechRecognition: () -> Unit,
    // Dynamic body: fills the space under the subtitle. Not scrollable, it must fit.
    // It gets isObotExpanded so it can switch its layout when the chat is dragged up / down.
    showBack: Boolean = true,
    chatExpandable: Boolean = true,
    onViewChat: () -> Unit = {},
    content: @Composable (isObotExpanded: Boolean) -> Unit = {}
) {
    var isObotExpanded by remember { mutableStateOf(isObotExpanded) }
    val spacing = OoredooTheme.spacing
    val colors = OoredooTheme.colors

    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
//            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.lg)
    ) {
        val (backLink, titleText, subtitleText, body,
            obotChatConstraint, swipeTextConstraint, watchOnPhoneConstraint) = createRefs()

        // with the video there is no title / subtitle: the body starts under the back link and the "Watch on your phone" pill
        val watchBarrier = if (watchOnPhone) createBottomBarrier(backLink, watchOnPhoneConstraint) else null


        if(watchOnPhone){
            /* Red pill: white circle with the icon + "Watch on your phone" */

            Button(
                onClick = {
                    onVideoQrClick()
                },
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandRed
                ),
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 28.dp,
                    top = 12.dp,
                    bottom = 12.dp
                ),
                modifier = Modifier
                    .constrainAs(watchOnPhoneConstraint) {
                        // same side margin as the content below, on the same row as the back link
                        end.linkTo(parent.end, margin = 50.dp)
                        top.linkTo(backLink.top, margin = 10.dp)
                        bottom.linkTo(body.top)
                    }
//                    .width(353.dp)
//                    .height(72.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(OoredooTheme.sizes.iconButton)
                        .clip(RoundShape)
                        .background(Color.White)
//                        .constrainAs(iconCircle) {
//                            start.linkTo(parent.start)
//                            top.linkTo(parent.top)
//                            bottom.linkTo(parent.bottom)
//                        }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_qr),
                        contentDescription = stringResource(R.string.common_qr_code),
                        tint = BrandRed,
                        modifier = Modifier.size(OoredooTheme.sizes.iconSm)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = "Watch on phone",
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    color = Color.White
                )
            }

//            ConstraintLayout(
//                modifier = Modifier
//                    .wrapContentSize()
////                    .shadow(16.dp, PillShape, ambientColor = BrandRed.copy(alpha = 0.4f), spotColor = BrandRed.copy(alpha = 0.4f))
//                    .clip(PillShape)
//                    .background(BrandRed)
//                    .clickable(onClick = {})
////                    .padding(spacing.sm)
//                    .constrainAs(watchOnPhoneConstraint) {
//                        // same side margin as the content below, on the same row as the back link
//                        end.linkTo(parent.end, margin = 10.dp)
//                        top.linkTo(backLink.top)
//                        bottom.linkTo(body.top)
//                    }
//            ) {
//                val (iconCircle, label) = createRefs()
//
//                Box(
//                    contentAlignment = Alignment.Center,
//                    modifier = Modifier
//                        .size(OoredooTheme.sizes.iconButton)
//                        .clip(RoundShape)
//                        .background(Color.White)
//                        .constrainAs(iconCircle) {
//                            start.linkTo(parent.start)
//                            top.linkTo(parent.top)
//                            bottom.linkTo(parent.bottom)
//                        }
//                ) {
//                    Icon(
//                        painter = painterResource(R.drawable.ic_qr),
//                        contentDescription = stringResource(R.string.common_qr_code),
//                        tint = BrandRed,
//                        modifier = Modifier.size(OoredooTheme.sizes.iconSm)
//                    )
//                }
//
//                Text(
//                    text = stringResource(R.string.psi_watch_on_phone),
//                    style = MaterialTheme.typography.titleLarge,
//                    color = Color.White,
//                    modifier = Modifier.constrainAs(label) {
//                        start.linkTo(iconCircle.end, margin = spacing.md)
//                        end.linkTo(parent.end, margin = spacing.lg)
//                        top.linkTo(parent.top)
//                        bottom.linkTo(parent.bottom)
//                    }
//                )
//            }
        }

        if(isSwipeForMore){
            Row(
                modifier = Modifier
                    .constrainAs(swipeTextConstraint) {
                        end.linkTo(parent.end)
                        top.linkTo(titleText.top)
                        bottom.linkTo(titleText.bottom)
                    }
                    .clickable(onClick = {})
                    .padding(vertical = spacing.xs, horizontal = OoredooTheme.spacing.huge),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                Text(
                    text = stringResource(R.string.psi_swipe_for_more),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onBackgroundMuted
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,//FIXME
                    contentDescription = null,
                    tint = colors.onBackgroundMuted,
                    modifier = Modifier.size(OoredooTheme.sizes.iconSm)
                )
            }
        }

        // Back link
        if (showBack) {
            Row(
                modifier = Modifier
                    .constrainAs(backLink) {
                        start.linkTo(parent.start)
                        top.linkTo(parent.top)
                    }
                    .clickable(onClick = onBack)
                    .padding(vertical = spacing.xs, horizontal = OoredooTheme.spacing.screenHorizontal),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = colors.onBackgroundMuted,
                    modifier = Modifier.size(OoredooTheme.sizes.iconSm)
                )
                Text(
                    text = backLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onBackgroundMuted
                )
            }
        } else {
            // keeps the reference the title is placed under
            Spacer(
                modifier = Modifier.constrainAs(backLink) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                }
            )
        }

        // Title
        if(!watchOnPhone){
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 72.sp,
                    lineHeight = 68.4.sp, // 95% of 72
                    letterSpacing = (-2.16).sp // -3% of 72
                ),
                color = Color(0xFF141414),
                modifier = Modifier.constrainAs(titleText) {
                    start.linkTo(parent.start)
                    top.linkTo(backLink.bottom, margin = spacing.xs)
                }.padding(horizontal = OoredooTheme.spacing.screenHorizontal)
            )
        }

        // Subtitle: hidden while the chat is dragged up
        if (!isObotExpanded && !watchOnPhone && subtitle.isNotEmpty()) Text(
            text = subtitle,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 28.sp,
                lineHeight = 44.sp,
                letterSpacing = 0.sp
            ),
            color = Color(0xFF6F6664),
            modifier = Modifier.constrainAs(subtitleText) {
                start.linkTo(parent.start)
                top.linkTo(titleText.bottom, margin = spacing.xs)
            }.padding(horizontal = OoredooTheme.spacing.screenHorizontal)
        )

        // Dynamic body: takes all the remaining height, clipped (no scrolling)
        Box(
            modifier = Modifier
                .constrainAs(body) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    if (watchBarrier != null) top.linkTo(watchBarrier, margin = spacing.lg)
                    else top.linkTo(if (isObotExpanded || subtitle.isEmpty()) titleText.bottom else subtitleText.bottom, margin = spacing.lg)
                    bottom.linkTo(obotChatConstraint.top)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
                .clipToBounds()
                .padding(horizontal = OoredooTheme.spacing.screenHorizontal,
                    vertical = OoredooTheme.spacing.lg)
        ) {
            content(isObotExpanded)
        }

        /* Obot Chat Screen */
        Box(
            modifier = Modifier.fillMaxWidth().constrainAs(obotChatConstraint){
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
                // the footer is outside this layout (see ProductServicesEnquiries), so anchor to the parent bottom
                bottom.linkTo(parent.bottom, margin = OoredooTheme.spacing.xl)
            }
        ){
            ObotChatScreen(
                isObotExpanded = isObotExpanded,
                onEndConversation = onEndConversation,
                showInputText = showInputText,
                messages = chatMessages,
                suggestions = suggestions,
                connectionStatus = connectionStatus,
                isBotThinking = botStatus == BotStatus.Thinking,
                status = stringResource(botStatus.labelRes),
                statusColor = botStatus.color,
                onExpandedChange = {
                    isObotExpanded = it
                    onObotExpandedChange(it)
                },
                onMessageSend = {
                    onMessageSend(it)
                },
                onSuggestionClick = onSuggestionClick,
                onPhraseButtonClick = onPhraseButtonClick,
                onPlanCardClick = onPlanCardClick,
                onStartSpeechRecognition = onStartSpeechRecognition,
                recognizedText = recognizedText,
                expandable = chatExpandable,
                onViewChat = onViewChat
            )
        }
        /* Obot Chat Screen */

    }
}

@Preview(
    showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun ProductServicesEnquiriesPreview(){
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        ProductServicesEnquiries(
            title = "All Plans & Services",
            subtitle = "Plans, devices and more — for you or your business.",
            isObotExpanded = true,
            showInputText = true,
            onStartSpeechRecognition = {},
            recognizedText = "",
            onHomeClick = {},
            watchOnPhone = true,
            onVideoQrClick = {},
            chatMessages = listOf(
                ChatMessage(
                    text = "Question",
                    isUser = true
                ),
                ChatMessage(
                    text = "Answer",
                    isUser = false
                )
            )
        )
    }
}