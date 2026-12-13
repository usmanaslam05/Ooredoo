package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooShapes
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.utils.PreviewDimen

private val FallBackCardShape = RoundedCornerShape(40.dp)

/**
 * Card shown when obot cannot answer: the visitor's question, a short apology and
 * three quick actions ("Keep Chatting" is the highlighted one).
 */
@Composable
fun ChatFallBack(
    modifier: Modifier = Modifier,
    question: String = "Who's going to win the World Cup?",
    title: String = "Ooh, that one's outside my circuits! ⚡",
    message: String = "I'm your go-to for Ooredoo plans, devices and everything at the Summit. Want to try one of these?",
    keepChattingLabel: String = "Keep Chatting",
    findBoothLabel: String = "Find a booth",
    selfieLabel: String = "Take a Selfie",
    onKeepChattingClick: () -> Unit = {},
    onFindBoothClick: () -> Unit = {},
    onSelfieClick: () -> Unit = {}
) {
    val spacing = OoredooTheme.spacing
    // FIXME: replace the Home placeholders with the icons from Figma (signal, pin, people)
    val placeholder = Icons.Default.Home

    val sadFaceSize = 120.dp

    /* Outer layout: the card + the sad obot sitting on its bottom-left corner */
    ConstraintLayout(modifier = modifier.fillMaxWidth().background(Color.Transparent)) {
    val (cardRef, sadObotRef) = createRefs()

    ConstraintLayout(
        modifier = Modifier
            .constrainAs(cardRef) {
                end.linkTo(parent.end)
                top.linkTo(parent.top)
                // leave room on the left for the sad obot
                start.linkTo(parent.start, margin = sadFaceSize * 1.7f)
                width = Dimension.fillToConstraints
            }
            .clip(OoredooShapes.extraSmall)
            .background(Color.White)
            .padding(spacing.xl)
    ) {
        val (questionRef, titleRef, messageRef, keepRef, boothRef, selfieRef) = createRefs()

        Text(
            text = "You asked: “$question”",
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            modifier = Modifier.constrainAs(questionRef) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                top.linkTo(parent.top)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = Ink,
            modifier = Modifier.constrainAs(titleRef) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                top.linkTo(questionRef.bottom, margin = spacing.sm)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = Ink,
            modifier = Modifier.constrainAs(messageRef) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                top.linkTo(titleRef.bottom, margin = spacing.sm)
                width = Dimension.fillToConstraints
            }
        )

        FallBackAction(
            text = keepChattingLabel,
            icon = placeholder,
            highlighted = true,
            onClick = onKeepChattingClick,
            modifier = Modifier.constrainAs(keepRef) {
                start.linkTo(parent.start)
                top.linkTo(messageRef.bottom, margin = spacing.lg)
            }
        )

        FallBackAction(
            text = findBoothLabel,
            icon = placeholder,
            onClick = onFindBoothClick,
            modifier = Modifier.constrainAs(boothRef) {
                start.linkTo(keepRef.end, margin = spacing.md)
                top.linkTo(keepRef.top)
                bottom.linkTo(keepRef.bottom)
            }
        )

        FallBackAction(
            text = selfieLabel,
            icon = placeholder,
            onClick = onSelfieClick,
            modifier = Modifier.constrainAs(selfieRef) {
                start.linkTo(parent.start)
                top.linkTo(keepRef.bottom, margin = spacing.md)
                bottom.linkTo(parent.bottom)
            }
        )
    }

        /* Sad obot: its centre is on the card's bottom-left corner (icon is 2 x face size) */
        ObotSadIcon(
            faceSize = sadFaceSize,
            modifier = Modifier.constrainAs(sadObotRef) {
                start.linkTo(parent.start)
                bottom.linkTo(cardRef.bottom, margin = -sadFaceSize)
            }
        )
    }
}

/** Pill with an icon and a label. [highlighted] = red filled, otherwise white with a thin border. */
@Composable
private fun FallBackAction(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm),
        modifier = modifier
            .height(72.dp)
            .clip(PillShape)
            .background(if (highlighted) BrandRed else Color.White)
            .border(1.dp, if (highlighted) BrandRed else LineLight, PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = OoredooTheme.spacing.xl)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlighted) Color.White else BrandRed,
            modifier = Modifier.size(OoredooTheme.sizes.iconSm)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = if (highlighted) Color.White else Ink
        )
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFF6F4F3,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun ChatFallBackPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        ChatFallBack(modifier = Modifier.padding(24.dp))
    }
}
