package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme

/** "Walk, don't rush" etc, shown where the subtitle normally is. */
@Composable
fun SafetyTipsRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        SafetyTip(R.drawable.ic_booth_walk, R.string.booth_tip_walk)
        SafetyTip(R.drawable.ic_continue_hand, R.string.booth_tip_room)
        SafetyTip(R.drawable.ic_booth_eye, R.string.booth_tip_look)
    }
}

@Composable
private fun SafetyTip(icon: Int, text: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm)
    ) {
        Icon(
            painterResource(icon),
            null,
            tint = OoredooTheme.colors.primary,
            modifier = Modifier.size(OoredooTheme.sizes.iconMd)
        )
        Text(stringResource(text), style = MaterialTheme.typography.labelMedium, color = OoredooTheme.colors.onBackground)
    }
}
