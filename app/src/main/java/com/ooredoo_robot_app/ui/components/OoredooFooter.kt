package com.ooredoo_robot_app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.core.content.ContextCompat
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRedLight
import com.ooredoo_robot_app.core.design_system.theme.BrandWhite
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.LineGrey
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Night
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import com.ooredoo_robot_app.ui.BotStatus

// Light, faint shadow (default shadow colour is solid black and looks heavy at the bottom)
private val SoftShadow = Color.Black.copy(alpha = 0.12f)

/**
 * Voice dock (928 x 156 in Figma): "Type" button, big "Tap to speak" pill, "Sound" button.
 */
@Composable
fun OoredooFooter(
    modifier: Modifier = Modifier,
    connectionState: WebSocketConnectionState = WebSocketConnectionState.Failed(message = ""),
    speakTitle: String? = null,
    speakSubtitle: String? = null,
    typeLabel: String? = null,
    soundLabel: String? = null,
    showRoundButtons: Boolean = true,
//    displayedSpeakTitle: String = "Tap to speak",
//    displayedSpeakSubtitle: String = "Ask in English or Arabic",
    typeIcon: Int = R.drawable.ic_keyboard,
    soundIcon: Int = R.drawable.ic_sound,
    isSoundEnabled: Boolean = true,
    isVoiceInputEnabled: Boolean = true,
    isListening: Boolean = false,
    botStatus: BotStatus? = null, // Thinking hides the waveform, Speaking shows it moving on its own
    audioLevel: (() -> Float)? = null, // microphone loudness 0..1 for the waveform, null = self animated
    onTypeClick: () -> Unit = {},
    onSpeakClick: () -> Unit = {},
    onStopClick: () -> Unit = {},
    onSoundClick: () -> Unit = {}
){
    val context = LocalContext.current
    val spacing = OoredooTheme.spacing
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val displayedSpeakTitle = speakTitle ?: stringResource(R.string.footer_speak_title)
    val displayedSpeakSubtitle = speakSubtitle ?: stringResource(R.string.footer_speak_subtitle)
    val displayedTypeLabel = typeLabel ?: stringResource(R.string.footer_type_label)
    val displayedSoundLabel = soundLabel ?: stringResource(
        if (isSoundEnabled) R.string.footer_sound_label else R.string.footer_sound_muted_label
    )
    val displayedSoundIcon = if (isSoundEnabled) soundIcon else R.drawable.ic_sound_off
//    var isListening by remember { mutableStateOf(false) }

    // What the pill shows per bot status (while listening):
    // Listening -> wave + text + stop, Thinking -> mic + text, Speaking -> mic + wave (mic end to parent end). Not listening -> mic + text.
    val isThinking = isListening && botStatus == BotStatus.Thinking
    val isSpeaking = isListening && botStatus == BotStatus.Speaking
    val showMic = !isListening || isThinking || isSpeaking
    val showWaveform = isListening && !isThinking
    val showText = !isSpeaking
    val showStop = isListening && !isThinking && !isSpeaking

    val infiniteTransition = rememberInfiniteTransition(label = "SoundWave")

    val waveScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "WaveScale"
    )

    val waveAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1000
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "WaveAlpha"
    )


    Row(
        modifier = modifier
            .width(928.dp)
            .height(OoredooTheme.sizes.voiceDock),
        horizontalArrangement = Arrangement.spacedBy(spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if(showRoundButtons){
            FooterRoundButton(displayedTypeLabel, typeIcon, onTypeClick)
        }

        // Tap to speak pill
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .shadow(12.dp, CircleShape, ambientColor = SoftShadow, spotColor = SoftShadow)
                .clip(CircleShape)
                .background(Night)
                .clickable(enabled = isVoiceInputEnabled, onClick = {
                    /* Here we will make the background image to have
                    * some wave form animations after the click */
                    // "Tap to stop" while listening, otherwise "Tap to speak"
                    if (isListening) onStopClick() else onSpeakClick()
                })
        ){
            // Sound-wave art stays at logical end; the fade keeps logical start readable.
            ConstraintLayout(modifier = Modifier.fillMaxSize()) {
                val (
                    soundWave,
                    gradient,
                    content,
                    icMicConstraint,
                    icTextColConstraint,
                    icStopConstraint,
                    boxWaveCOnstraint
                ) = createRefs()

//                Image(
//                    painter = painterResource(R.drawable.promotional_bg),
//                    contentDescription = null,
//                    contentScale = ContentScale.Crop,
//                    alpha = 0.7f,
//                    modifier = Modifier.constrainAs(soundWave) {
//                        top.linkTo(parent.top)
//                        bottom.linkTo(parent.bottom)
//                        end.linkTo(parent.end)
//                        width = Dimension.value(320.dp)
//                        height = Dimension.fillToConstraints
//                    }
//                )


                Image(
                    painter = painterResource(R.drawable.promotional_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = if(
                        connectionState == WebSocketConnectionState.Connected &&
                        isListening
                    ) waveAlpha else 0.7f,
                    modifier = Modifier
                        .constrainAs(soundWave) {
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            end.linkTo(parent.end)
                            start.linkTo(parent.start, margin = 10.dp)
                            width = Dimension.fillToConstraints
                            height = Dimension.fillToConstraints
                        }.then(
                            if (
                                connectionState == WebSocketConnectionState.Connected &&
                                isListening
                            ) {
                                Modifier.graphicsLayer {
                                    scaleX = waveScale
                                    scaleY = waveScale
                                }
                            } else {
                                Modifier
                            }
                        )
                )

                Box(
                    modifier = Modifier
                        .constrainAs(gradient) {
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            width = Dimension.fillToConstraints
                            height = Dimension.fillToConstraints
                        }
                        .background(
                            Brush.horizontalGradient(
                                *if (isRtl) {
                                    arrayOf(
                                        0.0f to Color.Transparent,
                                        0.55f to Night.copy(alpha = 0.9f),
                                        1.0f to Night
                                    )
                                } else {
                                    arrayOf(
                                        0.0f to Night,
                                        0.45f to Night.copy(alpha = 0.9f),
                                        1.0f to Color.Transparent
                                    )
                                }
                            )
                        )
                )


                // Red mic circle
                if(/*connectionState == WebSocketConnectionState.Disconnected ||
                    connectionState == WebSocketConnectionState.Connecting ||
                    connectionState == WebSocketConnectionState.Failed(message = "")*/
                    showMic
                ){

                    IconButton (
                        onClick = {
                            if (isListening) onStopClick() else onSpeakClick()
                        },
                        modifier = Modifier
                            .constrainAs(icMicConstraint){
                                start.linkTo(parent.start, margin = spacing.md)
                                top.linkTo(parent.top, margin = spacing.md)
                                bottom.linkTo(parent.bottom, margin = spacing.md)
                                height = Dimension.fillToConstraints
                            }
                            .fillMaxHeight()
                            .aspectSquare()
                            .clip(CircleShape)
                            .background(BrandRedLight),
//                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ){
                            Image(
                                painter = painterResource(R.drawable.background_glow),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                alpha = 1.0f,
                                colorFilter = ColorFilter.tint(
                                    Color.White
                                )
                            )
                            Icon(
                                painter = painterResource(R.drawable.ic_mic),
                                contentDescription = null,
                                tint = BrandWhite
                            )
                        }
                    }
                }


                if(
//                    connectionState == WebSocketConnectionState.Connected &&
                    showWaveform
                ){
                    Box(
                        modifier = Modifier
                            .then(
                                if (isSpeaking) {
                                    Modifier.fillMaxWidth()
                                } else {
                                    Modifier.wrapContentSize()
                                }
                            )
                            .constrainAs(
                            boxWaveCOnstraint
                        ){
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            if(isSpeaking){
                                start.linkTo(icMicConstraint.end, margin = spacing.md)
                            } else {
                                start.linkTo(parent.start)
                            }
                            if (showText) end.linkTo(icTextColConstraint.start, margin = 20.dp)
                            else if(isSpeaking) end.linkTo(parent.end)
                            else end.linkTo(parent.end, margin = spacing.md)
                            width = Dimension.fillToConstraints
                        }
                    ){
                        AnimatedWaveform(
                            isAnimating = (/*connectionState == WebSocketConnectionState.Connected &&*/ isListening),
                            // the microphone is quiet while obot speaks, so the waveform moves on its own
                            level = if (botStatus == BotStatus.Speaking) null else audioLevel
                        )
                    }
                }

                if (showText) Column(
                    modifier = Modifier
                        .constrainAs(icTextColConstraint){
                            if(showMic){
                                start.linkTo(icMicConstraint.end, margin = spacing.md)
                                top.linkTo(icMicConstraint.top)
                                bottom.linkTo(icMicConstraint.bottom)
                                if (isThinking) end.linkTo(parent.end, margin = spacing.md)
                            } else {
                                end.linkTo(icStopConstraint.start, margin = spacing.md)
                                start.linkTo(boxWaveCOnstraint.end, margin = spacing.md)
                                top.linkTo(icStopConstraint.top)
                                bottom.linkTo(icStopConstraint.bottom)
                            }
                            width = Dimension.fillToConstraints
//                        if(
//                            (/*connectionState == WebSocketConnectionState.Connected &&*/ isListening)
////                            ||
////                            connectionState == WebSocketConnectionState.Disconnecting()
//                        ){
//                            end.linkTo(icStopConstraint.start, margin = 50.dp)
//                            start.linkTo(boxWaveCOnstraint.end)
//                        } else {
//                            start.linkTo(icMicConstraint.end, margin = spacing.md)
//                        }
//                        top.linkTo(if(
//                            (connectionState == WebSocketConnectionState.Connected && isListening) ||
//                            connectionState == WebSocketConnectionState.Disconnecting()
//                        ) icStopConstraint.top else icMicConstraint.top)
//                        bottom.linkTo(if(
//                            (connectionState == WebSocketConnectionState.Connected && isListening) ||
//                            connectionState == WebSocketConnectionState.Disconnecting()
//                        ) icStopConstraint.bottom else icMicConstraint.bottom)
////                        height = Dimension.fillToConstraints
//                            width = Dimension.fillToConstraints
                    },
                    verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm)
                ) {
                    Text(
                        text = displayedSpeakTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Text(
                        text = displayedSpeakSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }


                if(showStop) {
                    IconButton (
                        onClick = onStopClick,
                        modifier = Modifier
                            .constrainAs(icStopConstraint){
                                end.linkTo(parent.end, margin = spacing.md)
                                top.linkTo(parent.top, margin = spacing.md)
                                bottom.linkTo(parent.bottom, margin = spacing.md)
                                height = Dimension.fillToConstraints
                            }
                            .fillMaxHeight()
                            .aspectSquare()
                            .clip(CircleShape)
                            .background(BrandWhite),
//                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            modifier = Modifier.padding(42.dp),
                            painter = painterResource(R.drawable.ic_stop),
                            contentDescription = null,
                            tint = Color.Unspecified
                        )
                    }
                }


                Row(
                    modifier = Modifier
                        .constrainAs(content) {
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            width = Dimension.fillToConstraints
                            height = Dimension.fillToConstraints
                        }
                        .padding(spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.lg)
                ) {
//                    // Red mic circle
//                    Box(
//                        modifier = Modifier
//                            .fillMaxHeight()
//                            .aspectSquare()
//                            .clip(CircleShape)
//                            .background(BrandRedLight),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Image(
//                            painter = painterResource(R.drawable.background_glow),
//                            contentDescription = null,
//                            contentScale = ContentScale.Crop,
//                            modifier = Modifier.fillMaxSize(),
//                            alpha = 1.0f,
//                            colorFilter = ColorFilter.tint(
//                                Color.White
//                            )
//                        )
//                        Icon(
//                            painter = painterResource(R.drawable.ic_mic),
//                            contentDescription = null,
//                            tint = BrandWhite
//                        )
//                    }

//                    Column(
//                        modifier = Modifier.weight(1f),
//                        verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm)
//                    ) {
//                        Text(
//                            text = when(
//                                connectionState
//                            ){
//                                is WebSocketConnectionState.Connected -> "Listening ..."
//                                is WebSocketConnectionState.Connecting -> "Please wait connecting ..."
//                                is WebSocketConnectionState.Failed -> "Connection failed ${connectionState.message}"
//                                else -> displayedSpeakTitle
//                            },
//                            style = MaterialTheme.typography.headlineLarge,
//                            color = Color.White
//                        )
//                        Text(
//                            text = displayedSpeakSubtitle,
//                            style = MaterialTheme.typography.bodyMedium,
//                            color = Color.White.copy(alpha = 0.6f)
//                        )
//                    }

//                    if(connectionState == WebSocketConnectionState.Connected){
//                        Box(
//                            modifier = Modifier
//                                .fillMaxHeight()
//                                .aspectSquare()
//                                .clip(CircleShape)
//                                .background(LineGrey),
//                            contentAlignment = Alignment.Center
//                        ) {
//                            Icon(
//                                painter = painterResource(R.drawable.ic_stop),
//                                contentDescription = null,
//                                tint = Color.Unspecified
//                            )
//                        }
//                    }
                }
            }
        }

        if(showRoundButtons){
            FooterRoundButton(displayedSoundLabel, displayedSoundIcon, onSoundClick)
        }
    }
}

private fun Modifier.aspectSquare() = this.then(Modifier.aspectRatio(1f))

/** White circular button (132 dp) with an icon above a small label. */
@Composable
private fun FooterRoundButton(
    label: String,
    icon: Int,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .size(OoredooTheme.sizes.voiceDockButton)
            .shadow(8.dp, CircleShape, ambientColor = SoftShadow, spotColor = SoftShadow)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.dp, LineLight, CircleShape)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Ink,
            modifier = Modifier.size(OoredooTheme.sizes.iconMd)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = OoredooTheme.colors.onBackgroundMuted
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F4F3, widthDp = 960, heightDp = 200)
@Composable
fun OoredooFooterPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        OoredooFooter()
    }
}
