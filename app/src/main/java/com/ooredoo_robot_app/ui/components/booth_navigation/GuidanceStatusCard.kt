package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.RoundShape

private val CardBorder = Color(0xFFAAAAAA)

/**
 * White card under the map in the movement scenarios: icon, title and message,
 * a divider, then [footer].
 */
@Composable
fun GuidanceStatusCard(
    title: String,
    message: String,
    iconBackground: Color,
    icon: Painter,
    iconTint: Color,
    modifier: Modifier = Modifier,
    footer: @Composable () -> Unit
) {
    val colors = OoredooTheme.colors
    val shape = RoundedCornerShape(OoredooTheme.radius.md)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.card)
            .border(OoredooTheme.sizes.divider, CardBorder, shape)
            .padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(64.dp).background(iconBackground, RoundShape)
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(34.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.headlineMedium, color = colors.onBackground)
                Text(message, style = MaterialTheme.typography.bodyLarge, color = colors.onBackgroundMuted)
            }
        }
        HorizontalDivider(color = CardBorder)
        footer()
    }
}

/** A bold line on the left and an optional muted one on the right. */
@Composable
fun GuidanceFooterRow(start: String, end: String? = null) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            start,
            style = MaterialTheme.typography.titleMedium,
            color = OoredooTheme.colors.onBackground
        )
        if (end != null) {
            Text(end, style = MaterialTheme.typography.bodyLarge, color = OoredooTheme.colors.onBackgroundMuted)
        }
    }
}

@Preview(name = "Guidance status card", widthDp = 928)
@Composable
private fun GuidanceStatusCardPreview() {
    Ooredoo_Robot_AppTheme {
        GuidanceStatusCard(
            title = "Path blocked",
            message = "Please give oBot some space to continue.",
            iconBackground = BoothTone.Warning.background,
            icon = rememberVectorPainter(Icons.Default.Warning),
            iconTint = BoothTone.Warning.content
        ) {
            GuidanceFooterRow("Checking again in 00:05", "Attempt 3 of 3")
        }
    }
}
