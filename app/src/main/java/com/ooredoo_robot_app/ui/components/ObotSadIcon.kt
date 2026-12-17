package com.ooredoo_robot_app.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRedBright
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.utils.PreviewDimen

/**
 * Sad obot: dark face with a red border, two eyes and a flat mouth,
 * surrounded by a red glow and thin solid rings.
 * [faceSize] is the size of the face itself, the rings use the space around it (total = 2 x [faceSize]).
 */


@Composable
fun ObotSadIcon(
    modifier: Modifier = Modifier,
    faceSize: Dp = 240.dp,
    ringCount: Int = 4
) {

    val infiniteTransition = rememberInfiniteTransition(label = "sad_rings")

    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2500,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_progress"
    )

    Box(
        modifier = modifier.size(faceSize * 2),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val faceRadius = faceSize.toPx() / 2
            val border = faceRadius * 0.1f

//            // Soft red glow
//            drawCircle(
//                brush = Brush.radialGradient(
//                    colors = listOf(
//                        BrandRedBright.copy(alpha = 0.5f),
//                        Color.Transparent
//                    ),
//                    center = center,
//                    radius = faceRadius * 1.5f
//                ),
//                radius = faceRadius * 1.5f,
//                center = center
//            )

            // Rings
            repeat(ringCount) { i ->

                val ringProgress = (progress + i.toFloat() / ringCount) % 1f

                val radius = faceRadius * (1.1f + ringProgress * 0.9f)

                val alpha = (1f - ringProgress) * 0.65f

                drawCircle(
                    color = BrandRedBright.copy(alpha = alpha/*0.7f - i * 0.15f*/),
                    radius = radius/*faceRadius * (1.15f + i * 0.2f)*/,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

//            // Face
//            drawCircle(BrandRedBright, faceRadius, center)
//            drawCircle(Ink, faceRadius - border, center)
        }

        // Place your icon here
        Icon(
            painter = painterResource(R.drawable.ic_obot_1),
            contentDescription = stringResource(R.string.chat_obot_sad),
            tint = Color.Unspecified,
            modifier = Modifier.size(faceSize)
        )
    }
}


//@Composable
//fun ObotSadIcon(
//    modifier: Modifier = Modifier,
//    faceSize: Dp = 240.dp,
//    ringCount: Int = 4
//)
//{
//    Canvas(modifier = modifier.size(faceSize * 2)) {
//        val center = Offset(size.width / 2, size.height / 2)
//        val faceRadius = faceSize.toPx() / 2
//        val border = faceRadius * 0.1f
//
//        /* Soft red glow behind the face */
//        drawCircle(
//            brush = Brush.radialGradient(
//                colors = listOf(BrandRedBright.copy(alpha = 0.5f), Color.Transparent),
//                center = center,
//                radius = faceRadius * 1.5f
//            ),
//            radius = faceRadius * 1.5f,
//            center = center
//        )
//
//        /* Thin solid rings, fading out the further they are from the face */
//        repeat(ringCount) { i ->
//            drawCircle(
//                color = BrandRedBright.copy(alpha = 0.7f - i * 0.15f),
//                radius = faceRadius * (1.15f + i * 0.2f),
//                center = center,
//                style = Stroke(width = 1.dp.toPx())
//            )
//        }
//
//        /* Face: red border + dark fill */
//        drawCircle(color = BrandRedBright, radius = faceRadius, center = center)
//        drawCircle(color = Ink, radius = faceRadius - border, center = center)
//
//        /* Eyes */
//        val eyeSize = Size(faceRadius * 0.28f, faceRadius * 0.38f)
//        listOf(-0.1f, 0.4f).forEach { x ->
//            drawOval(
//                color = Color.White,
//                topLeft = Offset(
//                    center.x + faceRadius * x - eyeSize.width / 2,
//                    center.y - faceRadius * 0.25f - eyeSize.height / 2
//                ),
//                size = eyeSize
//            )
//        }
//
//        /* Flat mouth */
//        val mouthSize = Size(faceRadius * 0.3f, faceRadius * 0.07f)
//        drawRoundRect(
//            color = Color.White,
//            topLeft = Offset(center.x - mouthSize.width / 2, center.y + faceRadius * 0.3f),
//            size = mouthSize,
//            cornerRadius = CornerRadius(mouthSize.height / 2)
//        )
//    }
//}

@Preview(
    showBackground = true,
    backgroundColor = 0xFF9E9A99,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun ObotSadIconPreview() {
    ObotSadIcon()
}
