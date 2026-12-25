package com.ooredoo_robot_app.ui.components

import android.util.Log
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedBright
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.OnlineGreen
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandWhite
import com.ooredoo_robot_app.core.design_system.theme.GoldMedium
import com.ooredoo_robot_app.core.design_system.theme.HomeBackgroundColor
import com.ooredoo_robot_app.core.design_system.theme.OoredooShapes
import com.ooredoo_robot_app.core.design_system.theme.PaperGray
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.blackBorder
import com.ooredoo_robot_app.core.design_system.theme.darkGrayBg
import com.ooredoo_robot_app.core.design_system.theme.designSize
import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import com.ooredoo_robot_app.ui.BotStatus
import kotlin.math.roundToInt

private const val FlingVelocity = 800f

/** One chat message. [isUser] = true is the dark bubble on the right, false is obot's white bubble. */
data class ChatMessage(val text: String, val isUser: Boolean)

/**
 * Bottom chat panel (1080 x ~398 in Figma):
 * drag handle on a divider, bot status + "End conversation", "Try:" suggestion chips and the voice dock.
 */
@Composable
fun ObotChatScreen(
    botName: String = stringResource(R.string.chat_bot_name),
    status: String = stringResource(R.string.bot_status_ready), // shown while connected: Ready, Listening, Thinking ...
    statusColor: Color = OnlineGreen, // shown while connected: Ready, Listening, Thinking ...
    endLabel: String = stringResource(R.string.chat_end_conversation),
    tryLabel: String = stringResource(R.string.chat_try),
    connectionStatus: WebSocketConnectionState = WebSocketConnectionState.Connected,
    isObotExpanded: Boolean = false,
    showInputText: Boolean = true,
    suggestions: List<String> = listOf(
        stringResource(R.string.chat_suggestion_travel),
        stringResource(R.string.chat_suggestion_compare),
        stringResource(R.string.chat_suggestion_family)
    ),
    messages: List<ChatMessage> = listOf(
        ChatMessage("Hi, I'm obot! Ask me anything about Web Summit Qatar or Ooredoo — booths, talks, plans or devices.", isUser = false),
        ChatMessage("I want to find out plans.", isUser = true),
    ),
    isBotTyping: Boolean = false,
    isBotThinking: Boolean = false, // collapsed view shows "obot is thinking" with dots instead of the last message
    recognizedText: String,
    onExpandedChange: (Boolean) -> Unit = {},
    onEndConversation: () -> Unit = {},
    onSuggestionClick: (String) -> Unit = {},
    onMessageSend: (String) -> Unit = {},
    onStartSpeechRecognition: () -> Unit
)
{
    val spacing = OoredooTheme.spacing
    val colors = OoredooTheme.colors
    val sideMargin = spacing.screenHorizontal

    /* Drag state: extraPx = how much taller the panel is than its collapsed size (the chat area height).
       It is only read in the layout phase, so dragging remeasures but never recomposes. */
    // 50% of the real screen height in px (the configuration is in dp of the system density, not the scaled one)
    val configuration = LocalConfiguration.current
    val maxPanelHeightPx = configuration.screenHeightDp * (configuration.densityDpi / 170f) / 2f
    var extraPx by remember { mutableFloatStateOf(0f) }
    val appliedExtraPx = remember { intArrayOf(0) }
    val previewShrinkPx = remember { intArrayOf(0) } // how much the "last message" row has shrunk
    val previewFullPx = remember { intArrayOf(0) } // full height of the "last message" row
    var collapsedHeightPx by remember { mutableIntStateOf(0) }
    var previewHeightPx by remember { mutableIntStateOf(0) }
    // the panel is 50% of the screen when fully dragged up: collapsed height + chat area - the row that has faded out
    val maxExtraPx = (maxPanelHeightPx - collapsedHeightPx + previewHeightPx).coerceAtLeast(0f)
    val scope = rememberCoroutineScope()
    var isDragging by remember { mutableStateOf(false) }
    var txtMsg by remember { mutableStateOf(recognizedText) }
    // Enter key and the send button: send the typed text, then clear the field
    val submitMessage = {
        if (txtMsg.isNotBlank()) {
            onMessageSend(txtMsg.trim())
            txtMsg = ""
        }
    }
    val inputFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(recognizedText) {
        Log.d("Chat_Screen",recognizedText)
        if (recognizedText.isNotBlank()) {
            txtMsg = recognizedText
        }
    }
    LaunchedEffect(showInputText) {
        if (showInputText) {
            inputFocusRequester.requestFocus()
            keyboardController?.show()
        } else {
            keyboardController?.hide()
        }
    }

    // Animate the panel to its collapsed / expanded size.
    suspend fun settleTo(expanded: Boolean) {
        animate(extraPx, if (expanded) maxExtraPx else 0f) { value, _ -> extraPx = value }
    }

    // follow isObotExpanded when it is changed from outside (and once the size is known)
    LaunchedEffect(isObotExpanded, maxExtraPx) {
        if (!isDragging && maxExtraPx > 0f) settleTo(isObotExpanded)
    }

    val dragState = rememberDraggableState { delta ->
        // dragging up gives a negative delta -> panel grows
        extraPx = (extraPx - delta).coerceIn(0f, maxExtraPx)
    }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.navigationBars))
            .wrapContentHeight()
            .drawBehind {
                val glowHeight = 48.dp.toPx()
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.9f)),
                        startY = -glowHeight,
                        endY = 0f
                    ),
                    topLeft = Offset(0f, -glowHeight),
                    size = Size(size.width, glowHeight)
                )
            }
            .background(HomeBackgroundColor)
            .onSizeChanged { size ->
                val collapsed = size.height - appliedExtraPx[0] + previewShrinkPx[0]
                if (collapsed != collapsedHeightPx) collapsedHeightPx = collapsed
                if (previewFullPx[0] != previewHeightPx) previewHeightPx = previewFullPx[0]
            }
    ) {
        val (divider, handle, avatar, name, statusRow, endButton, suggestionRow,
            dock, lastMessageRow,
            chatScreenConstraint,
            txtInputChatConstraint,
            icMicConstraint,
            icSendConstraint
        ) = createRefs()

        
        // Divider line across the full width
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.divider)
                .constrainAs(divider) {
                    top.linkTo(parent.top, margin = 5.dp)
                },
            thickness = 2.dp
        )

        // Drag handle centred on the divider
        DragHandle(
            modifier = Modifier
                .draggable(
                    state = dragState,
                    orientation = Orientation.Vertical,
                    onDragStarted = { isDragging = true },
                    onDragStopped = { velocity ->
                        // snap to the nearest end, a fast fling decides the direction
                        val expanded = when {
                            velocity < -FlingVelocity -> true
                            velocity > FlingVelocity -> false
                            else -> extraPx > maxExtraPx / 2
                        }
                        try {
                            settleTo(expanded)
                        } finally {
                            isDragging = false
                        }
                        onExpandedChange(expanded)
                    }
                )
                .constrainAs(handle) {
                    top.linkTo(divider.top)
                    bottom.linkTo(divider.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
        )


        Box(
            modifier = Modifier
                .size(designSize(76f))
                .constrainAs(avatar) {
                    start.linkTo(parent.start, margin = sideMargin)
                    top.linkTo(parent.top, OoredooTheme.spacing.lg)
                }
        ){
            ObotIcon()
        }
//        // obot avatar (76 x 76)
//        ObotAvatar(
//            modifier = Modifier.constrainAs(avatar) {
//                start.linkTo(parent.start, margin = sideMargin)
//                top.linkTo(parent.top, margin = 24.dp)
//            }
//        )

        Text(
            text = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        color = BrandRed
                    )
                ) {
                    append(stringResource(R.string.idle_wake_word_o))
                }

                withStyle(
                    style = SpanStyle(
                        color = Ink
                    )
                ) {
                    append(stringResource(R.string.idle_wake_word_bot))
                }
            } ,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.onBackground,
            modifier = Modifier.constrainAs(name) {
                start.linkTo(avatar.end, margin = spacing.md)
                top.linkTo(avatar.top)
            }
        )

        // Green dot + status
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            modifier = Modifier.constrainAs(statusRow) {
                start.linkTo(name.start)
                top.linkTo(name.bottom)
            }
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(when(connectionStatus){
                        is WebSocketConnectionState.Connected -> {
                            statusColor
                        }
                        is WebSocketConnectionState.Connecting -> {
                            GoldMedium
                        }
                        is WebSocketConnectionState.Disconnected -> {
                            BrandRed
                        }
                        is WebSocketConnectionState.Disconnecting -> {
                            GoldMedium
                        }
                        is WebSocketConnectionState.Failed -> {
                            BrandRed
                        }
                    })
            )
            Text(
                text = when(connectionStatus){
                    is WebSocketConnectionState.Connected -> {
                        status
                    }
                    is WebSocketConnectionState.Connecting -> {
                        stringResource(R.string.footer_connecting)
                    }
                    is WebSocketConnectionState.Disconnected -> {
                        stringResource(R.string.chat_offline)
                    }
                    is WebSocketConnectionState.Disconnecting -> {
                        stringResource(R.string.footer_disconnecting)
                    }
                    is WebSocketConnectionState.Failed -> {
                        stringResource(R.string.chat_failed, connectionStatus.message)
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.onBackgroundMuted
            )
        }

        if(connectionStatus == WebSocketConnectionState.Connected){
            // End conversation pill (231 x 72)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(OoredooTheme.sizes.button)
                    .clip(CircleShape)
                    .background(BrandWhite)
                    .border(2.dp, BrandRed, CircleShape)
                    .clickable(onClick = onEndConversation)
                    .padding(horizontal = spacing.xl)
                    .constrainAs(endButton) {
                        end.linkTo(parent.end, margin = sideMargin)
                        top.linkTo(avatar.top)
                        bottom.linkTo(avatar.bottom)
                    }
            ) {
                Text(
                    text = endLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = BrandRed
                )
            }
        }

        /* Last user message + "View chat": shrinks and fades out while the panel is dragged up */
        if(messages.isNotEmpty()){
            Box(
                modifier = Modifier
                    .clipToBounds()
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(
                            constraints.copy(
                                minHeight = 0,
                                maxHeight = Constraints.Infinity
                            )
                        )
                        val fraction =
                            if (maxExtraPx > 0f) (extraPx / maxExtraPx).coerceIn(0f, 1f) else 0f
                        val height = (placeable.height * (1f - fraction)).roundToInt()
                        previewShrinkPx[0] = placeable.height - height
                        previewFullPx[0] = placeable.height
                        layout(placeable.width, height) { placeable.place(0, 0) }
                    }
                    .graphicsLayer {
                        alpha =
                            1f - (if (maxExtraPx > 0f) (extraPx / maxExtraPx).coerceIn(0f, 1f) else 0f)
                    }
                    .constrainAs(lastMessageRow) {
                        start.linkTo(parent.start, margin = sideMargin)
                        end.linkTo(parent.end, margin = sideMargin)
                        top.linkTo(avatar.bottom)
                        width = Dimension.fillToConstraints
                    }
            )
            {
                /* We will pick last message and will check if that message is users or Obot. */
                val lastMessage = messages.lastOrNull()

                LastMessageRow(
                    text = lastMessage?.let {
                        stringResource(if (it.isUser) R.string.chat_you_prefix else R.string.chat_obot_prefix, it.text)
                    }.orEmpty(),
                    isThinking = isBotThinking,
                    onViewChat = { onExpandedChange(true) },
                    modifier = Modifier.padding(top = spacing.md)
                )
            }
        }

        /* Chat Screen Section: height follows the drag, so it is hidden (0) when collapsed */
        Box(
            modifier = Modifier
                .layout { measurable, constraints ->
                    val height = extraPx.roundToInt()
                    appliedExtraPx[0] = height
                    val placeable = measurable.measure(
                        constraints.copy(minHeight = height, maxHeight = height)
                    )
                    layout(placeable.width, height) { placeable.place(0, 0) }
                }
                .constrainAs(chatScreenConstraint) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(if(messages.isNotEmpty()) lastMessageRow.bottom else avatar.bottom)
                    width = Dimension.fillToConstraints
                }
        ){
            ChatScreenContent(
                messages = messages,
                isBotTyping = isBotTyping,
                contentPadding = PaddingValues(horizontal = sideMargin, vertical = spacing.md)
            )
        }
        /* Chat Screen Section */

        // "Try:" + suggestion chips
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.constrainAs(suggestionRow) {
                start.linkTo(parent.start, margin = sideMargin)
                top.linkTo(chatScreenConstraint.bottom, margin = spacing.md)
                bottom.linkTo(if(showInputText) txtInputChatConstraint.top else parent.bottom, margin = spacing.lg)
            }
        ) {
            if (suggestions.isNotEmpty()) {
                Text(
                    text = tryLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onBackgroundMuted
                )
                suggestions.forEach { suggestion ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(72.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, colors.divider, CircleShape)
                            .clickable {
                                onMessageSend(suggestion)
                                onSuggestionClick(suggestion)
                            }
                            .padding(horizontal = spacing.xl)
                    ) {
                        Text(
                            text = suggestion,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onBackground
                        )
                    }
                }
            }
        }

        if(showInputText){

            IconButton(
                onClick = onStartSpeechRecognition,
                modifier = Modifier
                    .constrainAs(icMicConstraint) {
                        end.linkTo(txtInputChatConstraint.start, margin = OoredooTheme.spacing.md)
                        start.linkTo(parent.start, margin = OoredooTheme.spacing.md)
                        top.linkTo(txtInputChatConstraint.top)
                        bottom.linkTo(txtInputChatConstraint.bottom)
                    }
                    .clip(CircleShape)
                    .background(color = BrandWhite)
                    .padding(20.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_mic),
                    contentDescription = ""
                )
            }


            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .focusRequester(inputFocusRequester)
                    .constrainAs(txtInputChatConstraint) {
                        start.linkTo(icMicConstraint.end, margin = OoredooTheme.spacing.xs)
                        end.linkTo(icSendConstraint.start, margin = OoredooTheme.spacing.xs)
                        top.linkTo(suggestionRow.bottom, margin = OoredooTheme.spacing.sm)
                        bottom.linkTo(parent.bottom, margin = OoredooTheme.spacing.sm)
                        width = Dimension.fillToConstraints
                    },
                value = txtMsg,
                onValueChange = {
                    txtMsg = it
                },
                textStyle = MaterialTheme.typography.bodyLarge,
                placeholder = {
                    ConstraintLayout(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val txtPlaceHolder = createRef()
                        Text(
                            modifier = Modifier.constrainAs(
                                txtPlaceHolder
                            ){
                                start.linkTo(parent.start, margin = OoredooTheme.spacing.xl)
//                                end.linkTo(parent.end)
                                top.linkTo(parent.top)
                                bottom.linkTo(parent.bottom)
                            },
                            text = stringResource(R.string.chat_type_question)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = { submitMessage() }
                ),
                singleLine = true,
                shape = OoredooShapes.large,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BrandWhite,
                    unfocusedContainerColor = BrandWhite,
                    focusedBorderColor = blackBorder,
                    unfocusedBorderColor = blackBorder,
                    cursorColor = BrandRed
                )
            )


            IconButton(
                onClick = { submitMessage() },
                enabled = txtMsg.isNotBlank(),
                modifier = Modifier
                    .constrainAs(icSendConstraint) {
                        start.linkTo(txtInputChatConstraint.end, margin = OoredooTheme.spacing.md)
                        end.linkTo(parent.end, margin = OoredooTheme.spacing.md)
                        top.linkTo(txtInputChatConstraint.top)
                        bottom.linkTo(txtInputChatConstraint.bottom)
                    }
                    .clip(CircleShape)
                    .background(color = if (txtMsg.isBlank()) darkGrayBg else BrandRed)
                    .padding(20.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_send),
                    contentDescription = stringResource(R.string.chat_send_message),
                    tint = Color.Unspecified
                )
            }
        }



//        // Voice dock (928 x 156)
//        OoredooFooter(
//            modifier = Modifier.constrainAs(dock) {
//                start.linkTo(parent.start, margin = sideMargin)
//                top.linkTo(suggestionRow.bottom, margin = spacing.lg)
//            }
//        )
    }
}

/** White pill shown when the chat is collapsed: "You: <last question>" and a red "View chat ^" button. */
@Composable
private fun LastMessageRow(
    text: String,
    onViewChat: () -> Unit,
    modifier: Modifier = Modifier,
    isThinking: Boolean = false
) {
    val spacing = OoredooTheme.spacing

    ConstraintLayout(modifier = modifier.fillMaxWidth()) {
        val (pill, textRef, viewChat, arrow, thinkingRef) = createRefs()

        Box(
            modifier = Modifier
                .clip(PillShape)
                .background(Color.White.copy(alpha = 0.7f))
                .border(1.dp, OoredooTheme.colors.divider, PillShape)
                .constrainAs(pill) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
        )

        // FIXME: replace the Material chevron with the chevron icon from Figma
        Icon(
            imageVector = Icons.Filled.KeyboardArrowUp,
            contentDescription = null,
            tint = BrandRed,
            modifier = Modifier
                .size(OoredooTheme.sizes.iconSm)
                .constrainAs(arrow) {
                    end.linkTo(parent.end, margin = spacing.lg)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        )

        Text(
            text = stringResource(R.string.chat_view_chat),
            style = MaterialTheme.typography.labelMedium,
            color = BrandRed,
            modifier = Modifier
                .clickable(onClick = onViewChat)
                .constrainAs(viewChat) {
                    end.linkTo(arrow.start, margin = spacing.xs)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        )

        if (isThinking) {
            // three dots + text, side by side at the start of the row
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(vertical = spacing.md)
                    .constrainAs(thinkingRef) {
                        start.linkTo(parent.start, margin = spacing.lg)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
            ) {
                ThinkingDots()
                Text(
                    text = stringResource(R.string.chat_obot_thinking),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OoredooTheme.colors.onBackgroundMuted,
                    maxLines = 1
                )
            }
        } else Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = OoredooTheme.colors.onBackgroundMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(vertical = spacing.md)
                .constrainAs(textRef) {
                    start.linkTo(parent.start, margin = spacing.lg)
                    end.linkTo(viewChat.start, margin = spacing.md)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    width = Dimension.fillToConstraints
                }
        )
    }
}

/** Scrolling list of chat bubbles. Newest message (or the typing bubble) is always scrolled into view. */
@Composable
private fun ChatScreenContent(
    messages: List<ChatMessage>,
    isBotTyping: Boolean,
    contentPadding: PaddingValues
) {
    val listState = rememberLazyListState()
    val itemCount = messages.size + if (isBotTyping) 1 else 0

    // live chat: follow the latest message
    LaunchedEffect(itemCount) {
        if (itemCount > 0) listState.animateScrollToItem(itemCount - 1)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md, Alignment.Bottom)
    ) {
        items(messages) { message ->
            ChatBubble(message)
        }
        if (isBotTyping) {
            item { TypingBubble() }
        }
    }
}

private val BotBubbleShape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomEnd = 36.dp, bottomStart = 8.dp)
private val UserBubbleShape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomEnd = 8.dp, bottomStart = 36.dp)

/** Bot = white bubble on the left, user = dark bubble on the right. */
@Composable
private fun ChatBubble(message: ChatMessage) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Text(
            text = message.text,
            style = MaterialTheme.typography.bodyLarge,
            color = if (message.isUser) Color.White else Ink,
            modifier = Modifier
                .widthIn(max = 980.dp)
                .clip(if (message.isUser) UserBubbleShape else BotBubbleShape)
                .background(if (message.isUser) Ink else Color.White)
                .padding(horizontal = 36.dp, vertical = 32.dp)
        )
    }
}

/** Three red dots that pulse one after the other (obot is thinking). */
@Composable
private fun ThinkingDots() {
    val transition = rememberInfiniteTransition(label = "thinking_dots")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(3) { index ->
            val alpha by transition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 600, delayMillis = index * 200),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$index"
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(BrandRed.copy(alpha = alpha))
            )
        }
    }
}

/** White bubble with three red dots that fade out (obot is typing). */
@Composable
private fun TypingBubble() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(BotBubbleShape)
            .background(Color.White)
            .padding(horizontal = 36.dp, vertical = 42.dp)
    ) {
        listOf(1f, 0.6f, 0.3f).forEach { alpha ->
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(BrandRed.copy(alpha = alpha))
            )
        }
    }
}


/** Small white pill with up chevron, grip lines and down chevron (138 x 52). */
@Composable
private fun DragHandle(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .size(width = 138.dp, height = 52.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.dp, OoredooTheme.colors.divider, CircleShape),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.KeyboardArrowUp,
            contentDescription = null,
            tint = OoredooTheme.colors.onBackgroundMuted,
            modifier = Modifier.size(24.dp)
        )
        Column(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(2) {
                Box(
                    modifier = Modifier
                        .size(width = 20.dp, height = 3.dp)
                        .clip(CircleShape)
                        .background(Ink)
                )
            }
        }
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = OoredooTheme.colors.onBackgroundMuted,
            modifier = Modifier.size(24.dp)
        )
    }
}

/** obot face: red ring, dark face, two eyes and a smile (76 x 76). */
@Composable
private fun ObotAvatar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(76.dp)
            .clip(CircleShape)
            .background(BrandRedBright)
            .padding(8.dp)
            .clip(CircleShape)
            .background(Ink),
        contentAlignment = Alignment.Center
    ) {
        ObotIcon()
    }
}

@Preview(showBackground = true, widthDp = 1080, heightDp = 960)
@Composable
fun ObotChatScreenPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        ObotChatScreen(
            messages = listOf(
                ChatMessage("Hi, I'm obot! Ask me anything about Web Summit Qatar or Ooredoo — booths, talks, plans or devices.", isUser = false),
                ChatMessage("Which of these plans has unlimited local data?", isUser = true)
            ),
            isBotTyping = true,
            recognizedText = "",
            onStartSpeechRecognition = {}
        )
    }
}
