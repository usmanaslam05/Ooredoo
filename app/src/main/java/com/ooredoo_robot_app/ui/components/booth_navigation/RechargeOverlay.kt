package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.OutfitFamily

private val RechargeScrim = Color(0xEB221A1D)

/**
 * Low battery: covers the whole screen, ends the chat and counts down to the idle screen.
 * The caller counts [secondsLeft] down from [totalSeconds] and leaves when it reaches 0.
 */
@Composable
fun RechargeOverlay(secondsLeft: Int, modifier: Modifier = Modifier, totalSeconds: Int = 8) {
    val colors = OoredooTheme.colors
    val spacing = OoredooTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RechargeScrim)
            // nothing behind can be tapped
            .pointerInput(Unit) { detectTapGestures() }
            .padding(horizontal = 76.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TiredRobot()
        Text(
            stringResource(R.string.booth_recharge_title).uppercase(),
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = OutfitFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 64.sp,
                lineHeight = 68.sp
            ),
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 64.dp)
        )
        Text(
            stringResource(R.string.booth_recharge_message),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = spacing.lg)
        )
        LinearProgressIndicator(
            progress = { 1f - secondsLeft.toFloat() / totalSeconds },
            color = colors.primary,
            trackColor = colors.primary.copy(alpha = 0.3f),
            modifier = Modifier.padding(top = 56.dp).width(360.dp).height(8.dp)
        )
        Text(
            stringResource(R.string.booth_recharge_countdown, secondsLeft),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            modifier = Modifier.padding(top = spacing.lg)
        )
    }
}

/** Sad obot on a pink disc with two rings and an almost empty battery. */
@Composable
private fun TiredRobot() {
    val red = OoredooTheme.colors.primary

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(360.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val ring = Stroke(width = 1.dp.toPx())
            drawCircle(Color.White.copy(alpha = 0.15f), radius = 160.dp.toPx(), style = ring)
            drawCircle(Color.White.copy(alpha = 0.1f), radius = 178.dp.toPx(), style = ring)
            drawCircle(BrandRedTint, radius = 138.dp.toPx())
        }
        Image(
            painterResource(R.drawable.ic_obot_sad),
            contentDescription = stringResource(R.string.chat_obot_sad),
            modifier = Modifier.size(width = 224.dp, height = 300.dp)
        )
        Canvas(Modifier.fillMaxSize()) {
            fun x(value: Int) = value.dp.toPx()
            drawRoundRect(Color.White, Offset(x(215), x(30)), Size(x(68), x(36)), CornerRadius(x(8)))
            drawRoundRect(Color.White, Offset(x(283), x(41)), Size(x(6), x(14)), CornerRadius(x(3)))
            drawRoundRect(red, Offset(x(221), x(36)), Size(x(14), x(24)), CornerRadius(x(3)))
        }
    }
}

@Preview(name = "Recharge", widthDp = 1080, heightDp = 1920)
@Composable
private fun RechargePreview() {
    Ooredoo_Robot_AppTheme { RechargeOverlay(secondsLeft = 3) }
}
