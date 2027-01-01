package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.RoundShape

/** Shown on arrival when a question asked on the way has an answer. */
@Composable
fun AnswersReadyBar(topic: String, count: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = OoredooTheme.colors
    val spacing = OoredooTheme.spacing
    val shape = RoundedCornerShape(OoredooTheme.radius.md)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.card)
            .border(OoredooTheme.sizes.divider, LineLight, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = spacing.lg, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        Icon(
            painterResource(R.drawable.ic_booth_chat),
            contentDescription = null,
            tint = colors.onBackground,
            modifier = Modifier.size(OoredooTheme.sizes.iconMd)
        )
        Text(
            text = stringResource(R.string.booth_answers_ready, topic),
            style = MaterialTheme.typography.titleLarge,
            color = colors.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(OoredooTheme.sizes.iconMd)
                .background(colors.primary, RoundShape)
        ) {
            Text(count.toString(), style = MaterialTheme.typography.labelMedium, color = colors.onPrimary)
        }
    }
}

@Preview(name = "Answers ready", widthDp = 928)
@Composable
private fun AnswersReadyBarPreview() {
    Ooredoo_Robot_AppTheme { AnswersReadyBar(topic = "5G", count = 1, onClick = {}) }
}
