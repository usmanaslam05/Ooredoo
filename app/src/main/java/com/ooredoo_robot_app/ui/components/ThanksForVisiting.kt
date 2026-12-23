package com.ooredoo_robot_app.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedBright
import com.ooredoo_robot_app.core.design_system.theme.BrandWhite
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
    title: String = stringResource(R.string.thanks_title_chatting),
    message: String = stringResource(R.string.thanks_message_day),
    privacyText: String = stringResource(R.string.thanks_privacy),
    progress: Float = 0.2f,
    secondsLeft: Int = 3
) {
    val spacing = OoredooTheme.spacing

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Night.copy(alpha = 0.92f))
    ){
        ConstraintLayout(
            modifier = Modifier.fillMaxSize()
        ) {
            val (glowRef, header, obotRef, badgeRef, titleRef, messageRef, privacyRef, barRef, countdownRef) = createRefs()
            val screenWidthDp = LocalConfiguration.current.screenWidthDp.toFloat()
            val scale = screenWidthDp / 1080f

            Box(
                modifier = Modifier.clip(CircleShape)
                    .size(
                        width = 400.dp * scale,
                        height = 400.dp * scale
                    )
                    .background(Color(0xFFFDE8E9))
                    .constrainAs(glowRef) {
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        bottom.linkTo(titleRef.top, margin = spacing.xl)
                    }
            )

            ObotIcon(
                modifier = Modifier.size(
                    width = 234.dp * scale,
                    height = 313.dp * scale
                )
                    .constrainAs(obotRef){
                        start.linkTo(glowRef.start)
                        end.linkTo(glowRef.end)
                        bottom.linkTo(glowRef.bottom)
                        top.linkTo(glowRef.top)
                    }
            )
            Box(
                modifier = Modifier.clip(CircleShape)
                    .size(
                        width = 84.dp * scale,
                        height = 84.dp * scale
                    )
                    .background(BrandWhite)
                    .constrainAs(badgeRef){
                        end.linkTo(glowRef.end, margin = 40.dp)
                        bottom.linkTo(obotRef.bottom, margin = 30.dp)
                    }.zIndex(1f),
                contentAlignment = Alignment.Center
            ){
                Icon(
                    modifier = Modifier.size(
                        width = 32.dp * scale,
                        height = 36.dp * scale
                    ),
                    painter = painterResource(R.drawable.ic_tick),
                    contentDescription = "",
                    tint = BrandRed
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
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    width = Dimension.fillToConstraints
                }
            )

            Text(
                text = message,
                style = MaterialTheme.typography.titleLarge,
                color = NightMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.constrainAs(messageRef) {
                    start.linkTo(titleRef.start)
                    end.linkTo(titleRef.end)
                    top.linkTo(titleRef.bottom, margin = spacing.md)
                    width = Dimension.fillToConstraints
                }
            )


            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                modifier = Modifier
                    .clip(PillShape)
                    .background(NightSurface)
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.15f),
                        shape = PillShape
                    )
                    .padding(
                        horizontal = spacing.lg,
                        vertical = spacing.md
                    )
                    .constrainAs(privacyRef) {
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        top.linkTo(messageRef.bottom, margin = spacing.xl)
                    }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_lock),
                    contentDescription = null,
                    tint = NightMuted,
                    modifier = Modifier.size(OoredooTheme.sizes.iconSm)
                )

                Text(
                    text = privacyText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NightMuted
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.constrainAs(barRef) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    bottom.linkTo(countdownRef.top, margin = spacing.md)
//                    width = Dimension.percent(0.3f)
                },
//                trackColor = BrandRed,
//                color = BrandRed
            )

            Text(
                text = stringResource(R.string.thanks_returning, secondsLeft),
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
        OoredooHeader(sendLanguageChangeEvent = {})
    }
}

@Preview(
    showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun ThanksForVisitingPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        ThanksForVisiting()
    }
}
