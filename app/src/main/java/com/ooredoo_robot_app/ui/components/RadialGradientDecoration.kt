package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** Soft red glow (960 x 960 in Figma) that fades out to transparent at its edge. */
@Composable
fun RadialGradientDecoration(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(960.dp)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x40FF2B2B), Color(0x00FF2B2B)),
                        center = center,
                        radius = size.minDimension / 2
                    )
                )
            }
    )
}

@Preview(showSystemUi = true)
@Composable
fun RadialGradientDecorationPreview(){
    RadialGradientDecoration()
}
