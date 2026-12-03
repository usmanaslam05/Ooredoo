package com.ooredoo_robot_app.ui.components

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRedLight
import com.ooredoo_robot_app.core.design_system.theme.BrandWhite
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Night
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme

// Light, faint shadow (default shadow colour is solid black and looks heavy at the bottom)
private val SoftShadow = Color.Black.copy(alpha = 0.12f)

/**
 * Voice dock (928 x 156 in Figma): "Type" button, big "Tap to speak" pill, "Sound" button.
 */
@Composable
fun OoredooFooter(
    modifier: Modifier = Modifier,
    speakTitle: String? = null,
    speakSubtitle: String? = null,
    typeLabel: String? = null,
    soundLabel: String? = null,
    showRoundButtons: Boolean = false,
    displayedSpeakTitle: String = "Tap to speak",
    displayedSpeakSubtitle: String = "Ask in English or Arabic",
    typeIcon: Int = R.drawable.ic_keyboard,
    soundIcon: Int = R.drawable.ic_sound,
    onTypeClick: () -> Unit = {},
    onSpeakClick: () -> Unit = {},
    onSoundClick: () -> Unit = {}
) {
    val spacing = OoredooTheme.spacing
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
//    val displayedSpeakTitle = speakTitle ?: stringResource(R.string.footer_speak_title)
//    val displayedSpeakSubtitle = speakSubtitle ?: stringResource(R.string.footer_speak_subtitle)
    val displayedTypeLabel = typeLabel ?: stringResource(R.string.footer_type_label)
    val displayedSoundLabel = soundLabel ?: stringResource(R.string.footer_sound_label)
    var isListening by remember { mutableStateOf(false) }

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
                .clickable(onClick = {
                    /* Here we will make the background image to have
                    * some wave form animations after the click */
                    isListening = true


                    onSpeakClick()
                })
        ){
            // Sound-wave art stays at logical end; the fade keeps logical start readable.
            ConstraintLayout(modifier = Modifier.fillMaxSize()) {
                val (soundWave, gradient, content) = createRefs()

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
                    alpha = if(isListening) waveAlpha else 0.7f,
                    modifier = Modifier
                        .constrainAs(soundWave) {
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            end.linkTo(parent.end)
                            start.linkTo(parent.start, margin = 10.dp)
                            width = Dimension.fillToConstraints
                            height = Dimension.fillToConstraints
                        }.then(
                            if (isListening) {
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
                    // Red mic circle
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectSquare()
                            .clip(CircleShape)
                            .background(BrandRedLight),
                        contentAlignment = Alignment.Center
                    ) {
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

                    Column(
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
                }
            }
        }

        if(showRoundButtons){
            FooterRoundButton(displayedSoundLabel, soundIcon, onSoundClick)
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
