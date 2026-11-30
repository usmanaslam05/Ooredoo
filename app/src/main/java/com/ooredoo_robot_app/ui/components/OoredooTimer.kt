package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedBright
import com.ooredoo_robot_app.core.design_system.theme.Night
import com.ooredoo_robot_app.core.design_system.theme.NightMuted
import com.ooredoo_robot_app.core.design_system.theme.NightSurface
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.utils.PreviewDimen

/**
 * "Still there?" inactivity overlay: dark scrim, red countdown ring with the seconds left,
 * title, message and the "I'm still here" / "End session" buttons.
 * [progress] (0..1) is how much of the red ring is left.
 */
@Composable
fun OoredooTimer(
    modifier: Modifier = Modifier,
    secondsLeft: Int = 10,
    progress: Float = 1f,
    title: String = "Still there? 👋",
    message: String = "Your session will end soon to keep your chat private.",
    stillHereLabel: String = "I'm still here",
    endSessionLabel: String = "End session",
    hint: String = "Tap anywhere or say “Hi obot” to keep chatting",
    onStillHereClick: () -> Unit = {},
    onEndSessionClick: () -> Unit = {}
) {
    val spacing = OoredooTheme.spacing

    ConstraintLayout(
        modifier = modifier
            .fillMaxSize()
            .background(Night.copy(alpha = 0.92f))
    ) {
        val (ringRef, secondsRef, secondsLabelRef, titleRef, messageRef,
            stillHereRef, endSessionRef, hintRef) = createRefs()

        /* Countdown ring: faint inner ring + thick red ring */
        Canvas(
            modifier = Modifier
                .size(560.dp)
                .constrainAs(ringRef) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(titleRef.top)
                    verticalBias = 0.7f
                }
        ) {
            val stroke = 28.dp.toPx()
            val inset = stroke / 2
            val ringSize = Size(size.width - stroke, size.height - stroke)

            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.minDimension / 2 - stroke * 1.6f,
                style = Stroke(width = 2.dp.toPx())
            )
            drawArc(
                color = BrandRedBright,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = ringSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        Text(
            text = secondsLeft.toString(),
            fontSize = 260.sp,
            fontWeight = FontWeight.ExtraLight,
            color = Color.White,
            modifier = Modifier.constrainAs(secondsRef) {
                start.linkTo(ringRef.start)
                end.linkTo(ringRef.end)
                top.linkTo(ringRef.top)
                bottom.linkTo(ringRef.bottom, margin = 48.dp)
            }
        )

        Text(
            text = "SECONDS",
            style = MaterialTheme.typography.bodySmall,
            letterSpacing = 4.sp,
            color = NightMuted,
            modifier = Modifier.constrainAs(secondsLabelRef) {
                start.linkTo(ringRef.start)
                end.linkTo(ringRef.end)
                top.linkTo(secondsRef.bottom, margin = (-72).dp)
            }
        )

        Text(
            text = title,
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(titleRef) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                bottom.linkTo(messageRef.top, margin = spacing.md)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            color = NightMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(messageRef) {
                start.linkTo(parent.start, margin = spacing.screenHorizontal)
                end.linkTo(parent.end, margin = spacing.screenHorizontal)
                bottom.linkTo(stillHereRef.top, margin = spacing.xl)
                width = Dimension.fillToConstraints
            }
        )

        /* Buttons side by side, centred */
        createHorizontalChain(stillHereRef, endSessionRef, chainStyle = androidx.constraintlayout.compose.ChainStyle.Packed)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            modifier = Modifier
                .height(OoredooTheme.sizes.button)
                .clip(PillShape)
                .background(BrandRed)
                .clickable(onClick = onStillHereClick)
                .padding(horizontal = spacing.xl)
                .constrainAs(stillHereRef) {
                    bottom.linkTo(hintRef.top, margin = spacing.xl)
                }
        ) {
            // FIXME: replace the Material check with the hand icon from Figma
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(OoredooTheme.sizes.iconSm))
            Text(stillHereLabel, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            modifier = Modifier
                .padding(start = spacing.md)
                .height(OoredooTheme.sizes.button)
                .clip(PillShape)
                .background(NightSurface)
                .border(1.dp, Color.White.copy(alpha = 0.15f), PillShape)
                .clickable(onClick = onEndSessionClick)
                .padding(horizontal = spacing.xl)
                .constrainAs(endSessionRef) {
                    top.linkTo(stillHereRef.top)
                    bottom.linkTo(stillHereRef.bottom)
                }
        ) {
            // FIXME: replace the Material close with the power icon from Figma
            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(OoredooTheme.sizes.iconSm))
            Text(endSessionLabel, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }

        Text(
            text = hint,
            style = MaterialTheme.typography.bodySmall,
            color = NightMuted.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(hintRef) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                bottom.linkTo(parent.bottom, margin = spacing.screenVertical)
                width = Dimension.fillToConstraints
            }
        )
    }
}

@Preview(
    showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun OoredooTimerPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        OoredooTimer(secondsLeft = 10, progress = 1f)
    }
}
