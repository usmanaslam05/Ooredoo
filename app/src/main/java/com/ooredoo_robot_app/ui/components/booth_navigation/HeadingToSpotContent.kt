package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.OutfitFamily

/** Where obot drives on its own after a tour or when its battery is low. */
enum class RobotSpot(@StringRes val headline: Int, @StringRes val message: Int) {
    Safe(R.string.booth_spot_safe_headline, R.string.booth_spot_safe_message),
    Charging(R.string.booth_spot_charging_headline, R.string.booth_spot_charging_message),
    BasePod(R.string.booth_spot_base_headline, R.string.booth_spot_base_message)
}

/** "Please wait while I head to ...": shown under the header while obot moves to [spot]. */
@Composable
fun HeadingToSpotContent(spot: RobotSpot, modifier: Modifier = Modifier) {
    val colors = OoredooTheme.colors
    val spacing = OoredooTheme.spacing

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 76.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        RouteToSpot()
        Text(
            stringResource(R.string.booth_spot_greeting),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.primary,
            modifier = Modifier.padding(top = 64.dp)
        )
        Text(
            stringResource(spot.headline).uppercase(),
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = OutfitFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 64.sp,
                lineHeight = 68.sp
            ),
            color = colors.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = spacing.md)
        )
        Text(
            stringResource(spot.message),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onBackgroundMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = spacing.lg)
        )
    }
}

/** obot, a dashed path and the pin it is heading for. Drawn left to right in both languages. */
@Composable
private fun RouteToSpot() {
    val red = OoredooTheme.colors.primary

    Box(Modifier.size(width = 540.dp, height = 300.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            fun x(value: Int) = value.dp.toPx()
            val path = Path().apply {
                moveTo(x(72), x(297))
                lineTo(x(268), x(297))
                quadraticTo(x(288), x(297), x(288), x(277))
                lineTo(x(288), x(164))
                quadraticTo(x(288), x(144), x(308), x(144))
                lineTo(x(445), x(144))
            }
            drawPath(
                path,
                Color(0xFFAAAAAA),
                style = Stroke(
                    width = x(3),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(x(9), x(9)))
                )
            )

            // shadow, then the pin with a white shield and tick
            drawOval(red.copy(alpha = 0.2f), Offset(x(434), x(128)), Size(x(100), x(30)))
            val pin = Path().apply {
                moveTo(x(484), x(138))
                cubicTo(x(470), x(112), x(446), x(96), x(446), x(70))
                cubicTo(x(446), x(20), x(522), x(20), x(522), x(70))
                cubicTo(x(522), x(96), x(498), x(112), x(484), x(138))
                close()
            }
            drawPath(pin, red)
            val shield = Path().apply {
                moveTo(x(484), x(48))
                lineTo(x(504), x(56))
                cubicTo(x(504), x(76), x(496), x(88), x(484), x(94))
                cubicTo(x(472), x(88), x(464), x(76), x(464), x(56))
                close()
            }
            drawPath(shield, Color.White)
            drawLine(red, Offset(x(475), x(68)), Offset(x(482), x(76)), x(5), StrokeCap.Round)
            drawLine(red, Offset(x(482), x(76)), Offset(x(494), x(62)), x(5), StrokeCap.Round)
        }
        Image(
            painterResource(R.drawable.ic_obot_1),
            contentDescription = stringResource(R.string.chat_bot_name),
            modifier = Modifier.size(width = 224.dp, height = 300.dp)
        )
    }
}

@Preview(name = "1. Safe spot", widthDp = 1080, heightDp = 1700, showBackground = true)
@Composable
private fun SafeSpotPreview() = SpotSample(RobotSpot.Safe)

@Preview(name = "2. Charging spot", widthDp = 1080, heightDp = 1700, showBackground = true)
@Composable
private fun ChargingSpotPreview() = SpotSample(RobotSpot.Charging)

@Preview(name = "3. Base pod", widthDp = 1080, heightDp = 1700, showBackground = true)
@Composable
private fun BasePodPreview() = SpotSample(RobotSpot.BasePod)

@Composable
private fun SpotSample(spot: RobotSpot) {
    Ooredoo_Robot_AppTheme { HeadingToSpotContent(spot) }
}
