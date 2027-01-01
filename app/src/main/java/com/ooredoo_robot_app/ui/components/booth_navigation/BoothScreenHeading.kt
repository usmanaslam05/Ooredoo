package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OutfitFamily
import com.ooredoo_robot_app.core.design_system.theme.PillShape

enum class BoothTone(val background: Color, val content: Color) {
    Success(Color(0xFFC3EFD5), Color(0xFF1F7A48)),
    Warning(Color(0xFFFBEDB1), Color(0xFF8A6D00)),
    Alert(Color(0xFFFDE8E9), Color(0xFFB3141B))
}

/** Small coloured pill above a screen heading, e.g. "Navigating" or "Stop 1 of 4 • Arrived". */
@Composable
fun BoothStatusPill(text: String, tone: BoothTone, modifier: Modifier = Modifier, showCheck: Boolean = false) {
    Row(
        modifier = modifier
            .background(tone.background, PillShape)
            .padding(horizontal = 19.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.xs)
    ) {
        if (showCheck) {
            Icon(Icons.Default.CheckCircle, null, tint = tone.content, modifier = Modifier.size(22.dp))
        }
        Text(text, style = MaterialTheme.typography.titleSmall, color = tone.content)
    }
}

/** The big upper case heading of the guiding screens. */
@Composable
fun BoothHeadline(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.displayMedium.copy(
            fontFamily = OutfitFamily,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 60.sp
        ),
        color = OoredooTheme.colors.onBackground,
        modifier = modifier
    )
}

@Preview(name = "Pills and headline", widthDp = 928, showBackground = true)
@Composable
private fun HeadingPreview() {
    Ooredoo_Robot_AppTheme {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BoothStatusPill("Stop 1 of 4 • Arrived", BoothTone.Success, showCheck = true)
            BoothStatusPill("Navigation paused", BoothTone.Warning)
            BoothStatusPill("Navigating", BoothTone.Alert)
            BoothHeadline("Waiting for a clear path")
        }
    }
}
