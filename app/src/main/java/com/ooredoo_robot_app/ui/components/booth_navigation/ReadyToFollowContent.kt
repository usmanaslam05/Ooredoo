package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.core.design_system.theme.White
import com.ooredoo_robot_app.core.design_system.theme.darkGrayBg
import com.ooredoo_robot_app.ui.components.OoredooVideoView

/**
 * Middle of "Ready to follow me?": safety video, stops and speed.
 * [videoUrl] is null until the approved safety video is supplied.
 */
@Composable
fun ReadyToFollowContent(
    stops: List<BoothDestination>,
    speed: Float,
    videoUrl: String?,
    onMove: (from: Int, to: Int) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = OoredooTheme.spacing

    ConstraintLayout(modifier = modifier.fillMaxSize()) {
        val (video, stopsCard, speedCard) = createRefs()
        val split = createGuidelineFromTop(0.5f)

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .constrainAs(video) {
                    top.linkTo(parent.top)
                    bottom.linkTo(split, margin = 16.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
                .clip(RoundedCornerShape(OoredooTheme.radius.md))
                .background(darkGrayBg)
        ) {
            if (videoUrl != null) {
                OoredooVideoView(videoUrl = videoUrl)
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(OoredooTheme.sizes.buttonLarge - spacing.xl)
                        .background(White, RoundShape)
                ) {
                    Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(OoredooTheme.sizes.iconMd))
                }
            }
        }

        RouteStopsCard(
            stops = stops,
            onMove = onMove,
            onStartClick = onStartClick,
            modifier = Modifier.constrainAs(stopsCard) {
                top.linkTo(split, margin = 16.dp)
                bottom.linkTo(parent.bottom)
                start.linkTo(parent.start)
                end.linkTo(speedCard.start, margin = 16.dp)
                width = Dimension.fillToConstraints
                height = Dimension.fillToConstraints
            }
        )

        SpeedSelector(
            speed = speed,
            onSpeedChange = onSpeedChange,
            modifier = Modifier.constrainAs(speedCard) {
                top.linkTo(stopsCard.top)
                bottom.linkTo(stopsCard.bottom)
                end.linkTo(parent.end)
                width = Dimension.value(120.dp)
                height = Dimension.fillToConstraints
            }
        )
    }
}
