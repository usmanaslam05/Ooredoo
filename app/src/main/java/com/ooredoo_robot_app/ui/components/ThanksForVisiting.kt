package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.utils.PreviewDimen

/**
 * "Thanks for visiting!" overlay shown when a session ends: dark scrim, obot with a red glow and
 * a check badge, title, message, privacy pill and the "returning to the welcome screen" countdown.
 * [progress] (0..1) is how much of the countdown bar is filled.
 */
@Composable
fun ThanksForVisiting(
    modifier: Modifier = Modifier,
    title: String = "Thanks for visiting!",
    message: String = "Your session has ended.\nThe next summit visitor can now explore.",
    privacyText: String = "Your chat has been cleared for privacy",
    progress: Float = 0.5f,
    secondsLeft: Int = 3
) {
    val spacing = OoredooTheme.spacing

    ConstraintLayout(
        modifier = modifier
            .fillMaxSize()
            .background(Night.copy(alpha = 0.92f))
    ) {
        val (glowRef, header, obotRef, badgeRef, titleRef, messageRef, privacyRef, barRef, countdownRef) = createRefs()
        val middle = createGuidelineFromTop(0.5f)

        Box(
            modifier = Modifier.fillMaxWidth()
                .constrainAs(header){
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                }
        ){
            OoredooHeader()
        }


        /* Soft red glow behind obot */
        Box(
            modifier = Modifier
                .size(320.dp)
                .clip(RoundShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(BrandRed.copy(alpha = 0.35f), BrandRed.copy(alpha = 0.12f))
                    )
                )
                .border(1.dp, BrandRed.copy(alpha = 0.3f), RoundShape)
                .constrainAs(glowRef) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    bottom.linkTo(titleRef.top, margin = spacing.xl)
                }
        )

        ObotIcon(
            size = 220.dp,
            modifier = Modifier.constrainAs(obotRef) {
                start.linkTo(glowRef.start)
                end.linkTo(glowRef.end)
                top.linkTo(glowRef.top)
                bottom.linkTo(glowRef.bottom)
            }
        )

        /* White check badge at the bottom-right of obot */
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .clip(RoundShape)
                .background(Color.White)
                .constrainAs(badgeRef) {
                    end.linkTo(obotRef.end)
                    bottom.linkTo(obotRef.bottom)
                }
        ) {
            // FIXME: replace the Material check with the check icon from Figma
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = BrandRedBright,
                modifier = Modifier.size(32.dp)
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.displayMedium,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(titleRef) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                top.linkTo(middle)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = message,
            style = MaterialTheme.typography.titleLarge,
            color = NightMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(messageRef) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                top.linkTo(titleRef.bottom, margin = spacing.md)
                width = Dimension.fillToConstraints
            }
        )

        /* Privacy pill: lock icon + text */
        ConstraintLayout(
            modifier = Modifier
                .clip(PillShape)
                .background(NightSurface)
                .border(1.dp, Color.White.copy(alpha = 0.15f), PillShape)
                .padding(horizontal = spacing.lg, vertical = spacing.md)
                .constrainAs(privacyRef) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(messageRef.bottom, margin = spacing.xl)
                }
        ) {
            val (lockRef, privacyTextRef) = createRefs()

            // FIXME: replace the Material lock with the lock icon from Figma
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = NightMuted,
                modifier = Modifier
                    .size(OoredooTheme.sizes.iconSm)
                    .constrainAs(lockRef) {
                        start.linkTo(parent.start)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
            )
            Text(
                text = privacyText,
                style = MaterialTheme.typography.bodyMedium,
                color = NightMuted,
                modifier = Modifier.constrainAs(privacyTextRef) {
                    start.linkTo(lockRef.end, margin = spacing.sm)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
            )
        }

        /* Countdown bar: red fill on a faint track */
        Box(
            modifier = Modifier
                .height(8.dp)
                .clip(PillShape)
                .background(Color.White.copy(alpha = 0.2f))
                .constrainAs(barRef) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    bottom.linkTo(countdownRef.top, margin = spacing.md)
                    width = Dimension.percent(0.3f)
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .background(BrandRedBright)
            )
        }

        Text(
            text = "Returning to the welcome screen in $secondsLeft s",
            style = MaterialTheme.typography.bodySmall,
            color = NightMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(countdownRef) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                bottom.linkTo(parent.bottom, margin = 200.dp)
                width = Dimension.fillToConstraints
            }
        )
    }
}

@Preview(
    showSystemUi = true,
//    name = PreviewDimen.name,
//    device = PreviewDimen.device
)
@Composable
fun ThanksForVisitingPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        ThanksForVisiting()
    }
}
