package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedBright
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.OnlineGreen

/**
 * Bottom chat panel (1080 x ~398 in Figma):
 * drag handle on a divider, bot status + "End conversation", "Try:" suggestion chips and the voice dock.
 */
@Composable
fun ObotChatScreen(
    botName: String = "obot",
    status: String = "Listening",
    endLabel: String = "End conversation",
    tryLabel: String = "Try:",
    suggestions: List<String> = listOf(
        "Best plan for travel?",
        "Compare Plans",
        "Show me unlimited family plans"
    ),
    onEndConversation: () -> Unit = {},
    onSuggestionClick: (String) -> Unit = {}
) {
    val spacing = OoredooTheme.spacing
    val colors = OoredooTheme.colors
    val sideMargin = spacing.screenHorizontal

    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(colors.background)
    ) {
        val (divider, handle, avatar, name, statusRow, endButton, suggestionRow, dock) = createRefs()

        // Divider line across the full width
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.divider)
                .constrainAs(divider) {
                    top.linkTo(parent.top)
                },
            thickness = 2.dp
        )

        // Drag handle centred on the divider
        DragHandle(
            modifier = Modifier.constrainAs(handle) {
                top.linkTo(divider.top)
                bottom.linkTo(divider.bottom)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        )


        Box(
            modifier = Modifier.wrapContentSize().constrainAs(avatar) {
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
            text = botName,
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
                    .background(OnlineGreen)
            )
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onBackgroundMuted
            )
        }

        // End conversation pill (231 x 72)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(OoredooTheme.sizes.button)
                .clip(CircleShape)
                .background(BrandRedTint)
                .border(1.dp, BrandRed.copy(alpha = 0.12f), CircleShape)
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

        // "Try:" + suggestion chips
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.constrainAs(suggestionRow) {
                start.linkTo(parent.start, margin = sideMargin)
                top.linkTo(avatar.bottom, margin = spacing.lg)
            }
        ) {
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
                        .clickable { onSuggestionClick(suggestion) }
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

//        // Voice dock (928 x 156)
//        OoredooFooter(
//            modifier = Modifier.constrainAs(dock) {
//                start.linkTo(parent.start, margin = sideMargin)
//                top.linkTo(suggestionRow.bottom, margin = spacing.lg)
//            }
//        )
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
//        Canvas(modifier = Modifier.size(60.dp)) {
//            val eyeW = 8.dp.toPx()
//            val eyeH = 12.dp.toPx()
//            val eyeY = size.height * 0.30f
//            drawOval(Color.White, Offset(size.width * 0.28f - eyeW / 2, eyeY), Size(eyeW, eyeH))
//            drawOval(Color.White, Offset(size.width * 0.72f - eyeW / 2, eyeY), Size(eyeW, eyeH))
//            drawArc(
//                color = Color.White,
//                startAngle = 20f,
//                sweepAngle = 140f,
//                useCenter = false,
//                topLeft = Offset(size.width * 0.30f, size.height * 0.50f),
//                size = Size(size.width * 0.40f, size.height * 0.25f),
//                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
//            )
//        }
        ObotIcon()
    }
}

@Preview(showBackground = true, widthDp = 1080, heightDp = 420)
@Composable
fun ObotChatScreenPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        ObotChatScreen()
    }
}
