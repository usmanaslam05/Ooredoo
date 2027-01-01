package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.OutfitFamily
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.ResponsiveScale
import com.ooredoo_robot_app.core.design_system.theme.RoundShape

/** Asks before guidance to [destinationName] is stopped. */
@Composable
fun CancelGuidanceDialog(destinationName: String, onKeepWaiting: () -> Unit, onCancel: () -> Unit) {
    // tapping outside keeps the tour
    Dialog(onDismissRequest = onKeepWaiting, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        ResponsiveScale {
            CancelGuidanceCard(destinationName, onKeepWaiting, onCancel, Modifier.padding(horizontal = 76.dp))
        }
    }
}

@Composable
private fun CancelGuidanceCard(
    destinationName: String,
    onKeepWaiting: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = OoredooTheme.colors
    val spacing = OoredooTheme.spacing
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(OoredooTheme.radius.lg))
            .background(colors.card)
            .padding(spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.lg)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(96.dp).background(BrandRedTint, RoundShape)
        ) {
            Icon(Icons.Default.Close, null, tint = colors.primary, modifier = Modifier.size(OoredooTheme.sizes.iconMd))
        }
        Text(
            stringResource(R.string.booth_guide_cancel_title).uppercase(),
            style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = OutfitFamily,
                fontWeight = FontWeight.ExtraBold
            ),
            color = colors.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.booth_guide_cancel_message, destinationName),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onBackgroundMuted,
            textAlign = TextAlign.Center
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.md)) {
            BoothButton(
                stringResource(R.string.booth_guide_keep_waiting),
                onKeepWaiting,
                Modifier.weight(1f),
                outlined = true
            )
            BoothButton(stringResource(R.string.booth_guide_yes_cancel), onCancel, Modifier.weight(1f))
        }
    }
}

@Preview(name = "Cancel guidance", widthDp = 928, showBackground = true)
@Composable
private fun CancelGuidancePreview() {
    Ooredoo_Robot_AppTheme { CancelGuidanceCard("Sovereign AI", {}, {}) }
}
