package com.ooredoo_robot_app.ui.components

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.constraintlayout.compose.ChainStyle
import androidx.constraintlayout.compose.ConstraintLayout
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.LineGrey
import com.ooredoo_robot_app.ui.BotStatus
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRedBright
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.utils.PreviewDimen

/**
 * Dark "Tap to speak" pill: red round mic button on the left, title and subtitle next to it.
 * While listening it follows the voice dock ([OoredooFooter]): Listening -> wave + text + stop,
 * Thinking -> mic + text, Speaking -> mic + wave, and the title is the bot status.
 */
@Composable
fun OoredooSheetFooter(
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.footer_tap_to_speak),
    subtitle: String = stringResource(R.string.sheet_footer_subtitle),
    isListening: Boolean = false,
    botStatus: BotStatus = BotStatus.Ready,
    audioLevel: (() -> Float)? = null, // microphone loudness 0..1, null = the wave moves on its own
    onStopClick: () -> Unit = {},
    onClick: () -> Unit = {}
) {
    val spacing = OoredooTheme.spacing

    val isThinking = isListening && botStatus == BotStatus.Thinking
    val isSpeaking = isListening && botStatus == BotStatus.Speaking
    val showMic = !isListening || isThinking || isSpeaking
    val showWave = isListening && !isThinking
    val showText = !isSpeaking
    val showStop = isListening && !isThinking && !isSpeaking

    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
            .clip(PillShape)
            .background(Ink)
            // tapping the pill starts listening, or stops it while listening
            .clickable(onClick = if (isListening) onStopClick else onClick)
            .padding(spacing.md)
    ) {
        val (micRef, waveRef, titleRef, subtitleRef, stopRef) = createRefs()

        if (showMic) Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(OoredooTheme.sizes.iconButton)
                .clip(RoundShape)
                .background(BrandRedBright)
                .constrainAs(micRef) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        ) {
            // FIXME: replace the Material icon with the microphone icon from Figma
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = stringResource(R.string.footer_tap_to_speak),
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        if (showWave) Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.constrainAs(waveRef) {
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
                if (isSpeaking) start.linkTo(micRef.end, margin = spacing.md)
                else start.linkTo(parent.start)
                if (showText) end.linkTo(titleRef.start, margin = spacing.md)
                else end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        ) {
            AnimatedWaveform(
                // the microphone is quiet while obot speaks, so the wave moves on its own
                level = if (isSpeaking) null else audioLevel,
                maxHeight = 40.dp,
                minHeight = 6.dp
            )
        }

        if (showText) {
            Text(
                text = if (isListening) stringResource(botStatus.labelRes) else title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.constrainAs(titleRef) {
                    if (showMic) start.linkTo(micRef.end, margin = spacing.md)
                    else start.linkTo(waveRef.end, margin = spacing.md)
                    if (showStop) end.linkTo(stopRef.start, margin = spacing.md)
                    else end.linkTo(parent.end, margin = spacing.lg)
                    top.linkTo(parent.top)
                    bottom.linkTo(subtitleRef.top)
                    width = Dimension.fillToConstraints
                }
            )

            Text(
                text = if (isListening) stringResource(R.string.footer_tap_to_stop) else subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.constrainAs(subtitleRef) {
                    start.linkTo(titleRef.start)
                    end.linkTo(titleRef.end)
                    top.linkTo(titleRef.bottom)
                    bottom.linkTo(parent.bottom)
                    width = Dimension.fillToConstraints
                }
            )
            createVerticalChain(titleRef, subtitleRef, chainStyle = ChainStyle.Packed)
        }

        if (showStop) Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(OoredooTheme.sizes.iconButton)
                .clip(RoundShape)
                .background(LineGrey)
                .clickable(onClick = onStopClick)
                .constrainAs(stopRef) {
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_stop),
                contentDescription = stringResource(R.string.footer_tap_to_stop),
                tint = Color.Unspecified,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Preview(
    showBackground = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun OoredooSheetFooterPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        OoredooSheetFooter(modifier = Modifier.padding(24.dp))
    }
}
