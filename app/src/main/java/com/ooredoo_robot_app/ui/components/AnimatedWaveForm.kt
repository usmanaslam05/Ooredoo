package com.ooredoo_robot_app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandWhite
import com.ooredoo_robot_app.utils.PreviewDimen


@Composable
fun AnimatedWaveform(
    isAnimating: Boolean = true,
    // microphone loudness 0..1; null = the bars move on their own (previews, no audio service)
    level: (() -> Float)? = null,
    barCount: Int = 11,
    barWidth: Dp = 5.dp,
    barSpacing: Dp = 8.dp,
    maxHeight: Dp = 70.dp,
    minHeight: Dp = 8.dp,
) {
    val transition = rememberInfiniteTransition(
        label = "waveform"
    )

    // smoothed so the bars rise quickly with the voice and fall back gently
    val animatedLevel by animateFloatAsState(
        targetValue = level?.invoke() ?: 1f,
        animationSpec = tween(durationMillis = 120),
        label = "waveform_level"
    )

    val heights = (0 until barCount).map { index ->

        val targetHeight = when (index % 5) {
            0 -> 0.35f
            1 -> 0.85f
            2 -> 0.50f
            3 -> 1.0f
            else -> 0.65f
        }

        val animatedHeight by transition.animateFloat(
            initialValue = 0.15f,
            targetValue = targetHeight,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 450 + (index % 4) * 150,
                    delayMillis = index * 60,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar_$index"
        )

        // each bar keeps its own motion, scaled by how loud the voice is (silence = small bars)
        if (isAnimating) (0.15f + (animatedHeight - 0.15f) * animatedLevel) else 0.15f
    }

    Canvas(
        modifier = Modifier.wrapContentWidth()
            .height(maxHeight)
    ) {
        val barWidthPx = barWidth.toPx()
        val spacingPx = barSpacing.toPx()
        val maxHeightPx = maxHeight.toPx()
        val minHeightPx = minHeight.toPx()

        val totalWidth =
            barCount * barWidthPx +
                    (barCount - 1).coerceAtLeast(0) * spacingPx

        val startX = (size.width - totalWidth) / 2f

        repeat(barCount) { index ->

            val barHeight = (
                    minHeightPx +
                            (maxHeightPx - minHeightPx) * heights[index]
                    ).coerceAtMost(size.height)

            val x = startX + index * (barWidthPx + spacingPx)
            val y = (size.height - barHeight) / 2f

            val color = if (index % 3 == 1) {
                BrandRed
            } else {
                BrandWhite
            }

            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidthPx, barHeight),
                cornerRadius = CornerRadius(
                    barWidthPx / 2f,
                    barWidthPx / 2f
                )
            )
        }
    }
}

@Preview(
    showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun AnimatedWaveformPreview(){
    AnimatedWaveform()
}
