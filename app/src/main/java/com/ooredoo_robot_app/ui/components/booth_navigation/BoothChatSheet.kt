package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Paper
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.ui.components.ChatMessage
import com.ooredoo_robot_app.ui.components.OoredooSheetFooter

/**
 * Chat opened while on a tour, over a darkened screen. Give it the whole screen so it also
 * covers the header and voice bar; tapping outside closes it.
 *
 * With [subtitle] and [onViewAllClick] it is the "Latest reply" panel, without them "Chat with obot".
 */
@Composable
fun BoothChatSheet(
    title: String,
    messages: List<ChatMessage>,
    suggestions: List<String>,
    onSuggestionClick: (String) -> Unit,
    onSpeakClick: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onViewAllClick: (() -> Unit)? = null
) {
    val colors = OoredooTheme.colors
    val spacing = OoredooTheme.spacing
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = modifier
            .fillMaxSize()
            .background(BoothScrim)
            .pointerInput(Unit) { detectTapGestures { onClose() } }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp))
                .background(colors.card)
                // taps on the sheet must not close it
                .pointerInput(Unit) { detectTapGestures() }
                .padding(horizontal = 76.dp, vertical = spacing.xl),
            verticalArrangement = Arrangement.spacedBy(spacing.lg)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                    if (subtitle != null) {
                        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = colors.onBackgroundMuted)
                    }
                }
                if (onViewAllClick != null) {
                    BoothButton(
                        stringResource(R.string.booth_chat_view_all),
                        onViewAllClick,
                        outlined = true,
                        compact = true
                    )
                }
                BoothCloseButton(onClose)
            }
            HorizontalDivider(color = LineLight)

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                items(messages) { ChatLine(it) }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                Text(
                    stringResource(R.string.chat_try),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onBackgroundMuted
                )
                suggestions.forEach { suggestion ->
                    Text(
                        suggestion,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.onBackground,
                        modifier = Modifier
                            .clip(PillShape)
                            .border(1.dp, LineLight, PillShape)
                            .clickable { onSuggestionClick(suggestion) }
                            .padding(horizontal = spacing.lg, vertical = spacing.md)
                    )
                }
            }

            OoredooSheetFooter(onClick = onSpeakClick)
        }
    }
}

@Composable
private fun ChatLine(message: ChatMessage) {
    val colors = OoredooTheme.colors
    val shape = if (message.isUser) {
        RoundedCornerShape(32.dp, 32.dp, 8.dp, 32.dp)
    } else {
        RoundedCornerShape(32.dp, 32.dp, 32.dp, 8.dp)
    }
    Box(
        contentAlignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .clip(shape)
                .background(if (message.isUser) Ink else Paper)
                .padding(horizontal = 28.dp, vertical = 22.dp)
        ) {
            if (!message.isUser) {
                Text(
                    stringResource(R.string.chat_bot_name),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.primary
                )
            }
            Text(
                message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = if (message.isUser) colors.onPrimary else colors.onBackground
            )
        }
    }
}

private val SampleMessages = listOf(
    ChatMessage("What can I explore in the 5G+ Experiences area?", isUser = true),
    ChatMessage(
        "I can take you to explore the 5 Shahry+ plans that fit your requirements. " +
            "Super is the most popular — 25 GB local data for QR 165/month.",
        isUser = false
    )
)

private val SampleSuggestions = listOf("Best plan for travel?", "Where’s Stage 1?", "Compare iPhones")

@Preview(name = "1. Latest reply", widthDp = 1080, heightDp = 1920)
@Composable
private fun LatestReplyPreview() {
    Ooredoo_Robot_AppTheme {
        BoothChatSheet(
            title = stringResource(R.string.booth_chat_latest_reply),
            subtitle = "5G+ Experiences",
            messages = SampleMessages,
            suggestions = SampleSuggestions,
            onSuggestionClick = {},
            onSpeakClick = {},
            onClose = {},
            onViewAllClick = {}
        )
    }
}

@Preview(name = "2. Chat with obot", widthDp = 1080, heightDp = 1920)
@Composable
private fun ChatWithObotPreview() {
    Ooredoo_Robot_AppTheme {
        BoothChatSheet(
            title = stringResource(R.string.booth_chat_with_obot),
            messages = SampleMessages + SampleMessages,
            suggestions = SampleSuggestions,
            onSuggestionClick = {},
            onSpeakClick = {},
            onClose = {}
        )
    }
}
