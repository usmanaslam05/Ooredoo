package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.LineGrey
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.RoundShape

/** Vertical 2x .. 0.5x selector. Only used before departure. */
@Composable
fun SpeedSelector(
    speed: Float,
    onSpeedChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = OoredooTheme.colors
    val shape = RoundedCornerShape(OoredooTheme.radius.md)

    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.card)
            .border(OoredooTheme.sizes.divider, LineLight, shape)
            .padding(vertical = OoredooTheme.spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.booth_speed), style = MaterialTheme.typography.labelMedium, color = colors.onBackgroundMuted)
        Icon(
            painterResource(R.drawable.ic_booth_rabbit),
            contentDescription = null,
            tint = colors.onBackgroundMuted,
            modifier = Modifier.padding(top = OoredooTheme.spacing.sm).size(OoredooTheme.sizes.iconSm)
        )
        val selectedIndex = GuidanceSpeeds.indexOf(speed)
        GuidanceSpeeds.forEachIndexed { index, option ->
            val selected = option == speed
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .selectable(selected = selected, onClick = { onSpeedChange(option) })
                    .padding(start = OoredooTheme.spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm)
            ) {
                // one dot and its half of the track above and below; red from the chosen speed down
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(OoredooTheme.spacing.lg)
                        .fillMaxHeight()
                        .drawBehind {
                            val x = size.width / 2
                            val width = 4.dp.toPx()
                            if (index > 0) {
                                val color = if (index > selectedIndex) colors.primary else LineGrey
                                drawLine(color, Offset(x, 0f), Offset(x, size.height / 2), width)
                            }
                            if (index < GuidanceSpeeds.lastIndex) {
                                val color = if (index >= selectedIndex) colors.primary else LineGrey
                                drawLine(color, Offset(x, size.height / 2), Offset(x, size.height), width)
                            }
                        }
                ) {
                    Box(
                        Modifier
                            .size(OoredooTheme.spacing.lg)
                            .background(if (selected) colors.primary else colors.card, RoundShape)
                            .border(OoredooTheme.sizes.divider * 2, if (index >= selectedIndex) colors.primary else LineGrey, RoundShape)
                    )
                }
                Text(
                    // 2f -> "2x", 1.5f -> "1.5x"
                    text = stringResource(R.string.booth_speed_value, option.toString().removeSuffix(".0")),
                    style = if (selected) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
                    color = colors.onBackground
                )
            }
        }
        Icon(
            painterResource(R.drawable.ic_booth_snail),
            contentDescription = null,
            tint = colors.onBackgroundMuted,
            modifier = Modifier.size(OoredooTheme.sizes.iconSm)
        )
    }
}
