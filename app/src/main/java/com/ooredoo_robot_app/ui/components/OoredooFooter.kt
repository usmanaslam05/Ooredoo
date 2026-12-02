package com.ooredoo_robot_app.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRedBright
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
    speakTitle: String = "Tap to speak",
    speakSubtitle: String = "Ask in English or Arabic",
    typeLabel: String = "Type",
    soundLabel: String = "Sound",
    showRoundButtons: Boolean = false,
    typeIcon: Int = R.drawable.ic_keyboard,
    soundIcon: Int = R.drawable.ic_sound,
    onTypeClick: () -> Unit = {},
    onSpeakClick: () -> Unit = {},
    onSoundClick: () -> Unit = {}
) {
    val spacing = OoredooTheme.spacing

    Row(
        modifier = modifier
            .width(928.dp)
            .height(OoredooTheme.sizes.voiceDock),
        horizontalArrangement = Arrangement.spacedBy(spacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if(showRoundButtons){
            FooterRoundButton(typeLabel, typeIcon, onTypeClick)
        }

        // Tap to speak pill
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .shadow(12.dp, CircleShape, ambientColor = SoftShadow, spotColor = SoftShadow)
                .clip(CircleShape)
                .background(Night)
                .clickable(onClick = onSpeakClick)
        ) {
            // Sound-wave art on the right, faded into the pill colour on the left
            Image(
                painter = painterResource(R.drawable.promotional_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.7f,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(320.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Night,
                            0.45f to Night.copy(alpha = 0.9f),
                            1.0f to Color.Transparent
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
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
                        .background(BrandRedBright),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_mic),
                        contentDescription = null,
                        tint = Color.White
                    )
                }

                Column {
                    Text(
                        text = speakTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Text(
                        text = speakSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }
        }

        if(showRoundButtons){
            FooterRoundButton(soundLabel, soundIcon, onSoundClick)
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
