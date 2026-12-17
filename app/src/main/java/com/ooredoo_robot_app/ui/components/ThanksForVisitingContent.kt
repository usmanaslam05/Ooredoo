package com.ooredoo_robot_app.ui.components

import com.ooredoo_robot_app.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.utils.PreviewDimen

/**
 * "Thanks for visiting!" screen content: title, message, privacy pill, countdown bar and
 * the "Returning to the welcome screen in N s" text.
 * [progress] (0..1) is how much of the countdown bar is filled.
 */
@Composable
fun ThanksForVisitingContent(
    modifier: Modifier = Modifier,
    isFeedbackSubmitted: Boolean,
    title: String = if(isFeedbackSubmitted) stringResource(R.string.thanks_title_feedback) else stringResource(R.string.thanks_title_chatting_excl),
    message: String = if(isFeedbackSubmitted) stringResource(R.string.thanks_message_feedback) else stringResource(R.string.thanks_privacy),
    privacyText: String = stringResource(R.string.thanks_chat_cleared),
    progress: Float = 0.5f,
    secondsLeft: Int = 3
) {
    val spacing = OoredooTheme.spacing

    ConstraintLayout(modifier = modifier.fillMaxWidth()) {
        val (titleRef, messageRef, privacyRef, barRef, countdownRef) = createRefs()

        Text(
            text = title,
            style = MaterialTheme.typography.displaySmall,
            color = Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(titleRef) {
                top.linkTo(parent.top, margin = 70.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = message,
            style = MaterialTheme.typography.titleLarge,
            color = InkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(messageRef) {
                top.linkTo(titleRef.bottom, margin = spacing.lg)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        /* Privacy pill: lock icon + text */
//        ConstraintLayout(
//            modifier = Modifier
//                .clip(PillShape)
//                .background(Color.White)
//                .border(1.dp, Ink.copy(alpha = 0.35f), PillShape)
//                .padding(horizontal = spacing.lg, vertical = spacing.md)
//                .constrainAs(privacyRef) {
//                    top.linkTo(messageRef.bottom, margin = spacing.xl)
//                    start.linkTo(parent.start)
//                    end.linkTo(parent.end)
//                }
//        ) {
//            val (lockRef, privacyTextRef) = createRefs()
//
//            // FIXME: replace the Material lock with the lock icon from Figma
//            Icon(
//                imageVector = Icons.Default.Lock,
//                contentDescription = null,
//                tint = InkMuted,
//                modifier = Modifier
//                    .size(OoredooTheme.sizes.iconSm)
//                    .constrainAs(lockRef) {
//                        start.linkTo(parent.start)
//                        top.linkTo(parent.top)
//                        bottom.linkTo(parent.bottom)
//                    }
//            )
//            Text(
//                text = privacyText,
//                style = MaterialTheme.typography.bodyMedium,
//                color = Ink,
//                modifier = Modifier.constrainAs(privacyTextRef) {
//                    start.linkTo(lockRef.end, margin = spacing.sm)
//                    end.linkTo(parent.end)
//                    top.linkTo(parent.top)
//                    bottom.linkTo(parent.bottom)
//                }
//            )
//        }

        /* Countdown bar: red fill inside a thin red outline */
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .height(12.dp)
                .clip(PillShape)
                .constrainAs(barRef) {
                    top.linkTo(messageRef.bottom, margin = spacing.xl)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.percent(0.6f)
                },
            color = BrandRed,
            trackColor = Color.White,
            strokeCap = StrokeCap.Round
        )

        Text(
            text = stringResource(R.string.thanks_returning, secondsLeft),
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.constrainAs(countdownRef) {
                top.linkTo(barRef.bottom, margin = spacing.md)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                bottom.linkTo(parent.bottom, margin = 48.dp)
                width = Dimension.fillToConstraints
            }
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
fun ThanksForVisitingContentPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        ThanksForVisitingContent(modifier = Modifier.padding(24.dp), isFeedbackSubmitted = true)
    }
}
