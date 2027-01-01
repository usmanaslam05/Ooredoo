package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape

/** Red pill, or a white pill with a red border when [outlined]. */
@Composable
fun BoothButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    outlined: Boolean = false,
    icon: ImageVector? = null,
    compact: Boolean = false
) {
    val colors = OoredooTheme.colors
    val content = if (outlined) colors.primary else colors.onPrimary
    Row(
        modifier = modifier
            .height(if (compact) OoredooTheme.sizes.iconButtonSmall else OoredooTheme.sizes.button)
            .clip(PillShape)
            .background(if (outlined) colors.surface else colors.primary)
            .border(OoredooTheme.sizes.divider * 2, colors.primary, PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = OoredooTheme.spacing.xl),
        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(OoredooTheme.sizes.iconSm))
        }
        Text(
            text = text,
            style = (if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge)
                .copy(fontWeight = FontWeight.Bold),
            color = content,
            maxLines = 1
        )
    }
}

/** Round grey-bordered "x" used by the cards over the map. */
@Composable
fun BoothCloseButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(OoredooTheme.sizes.iconButtonSmall)
            .clip(RoundShape)
            .background(Color.White)
            .border(OoredooTheme.sizes.divider, LineLight, RoundShape)
            .clickable(onClick = onClick)
    ) {
        Icon(
            Icons.Default.Close,
            contentDescription = stringResource(R.string.common_close),
            tint = OoredooTheme.colors.onBackgroundMuted,
            modifier = Modifier.size(OoredooTheme.sizes.iconSm)
        )
    }
}
