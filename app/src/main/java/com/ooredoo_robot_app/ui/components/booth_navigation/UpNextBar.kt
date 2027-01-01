package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme

/** "Up next" under the arrival content: end the tour or move on to the next stop. */
@Composable
fun UpNextBar(
    name: String,
    stopNumber: Int,
    stopCount: Int,
    onCancelClick: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = OoredooTheme.colors
    val shape = RoundedCornerShape(OoredooTheme.radius.md)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.card)
            .border(OoredooTheme.sizes.divider, LineLight, shape)
            .padding(horizontal = 28.dp, vertical = 26.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.booth_arrival_up_next, stopNumber, stopCount),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onBackground
            )
            Text(
                name,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 26.sp),
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        SquareButton(
            icon = rememberVectorPainter(Icons.Default.Close),
            description = stringResource(R.string.booth_nav_cancel),
            filled = false,
            onClick = onCancelClick
        )
        SquareButton(
            icon = painterResource(R.drawable.ic_booth_resume),
            description = stringResource(R.string.booth_nav_jump),
            filled = true,
            onClick = onSkipClick
        )
    }
}

/** Takes the place of [UpNextBar] on the last stop. */
@Composable
fun FinalStopBar(stopCount: Int, onFinishClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = OoredooTheme.colors
    val shape = RoundedCornerShape(OoredooTheme.radius.md)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.card)
            .border(OoredooTheme.sizes.divider, LineLight, shape)
            .padding(horizontal = 28.dp, vertical = 26.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md)
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.booth_arrival_final_stop, stopCount, stopCount),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onBackground
            )
            Text(
                stringResource(R.string.booth_arrival_last_booth),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 26.sp),
                color = colors.onBackground
            )
        }
        BoothButton(stringResource(R.string.booth_arrival_finish), onFinishClick)
    }
}

@Preview(name = "Final stop", widthDp = 928)
@Composable
private fun FinalStopPreview() {
    Ooredoo_Robot_AppTheme { FinalStopBar(4, {}) }
}

@Composable
private fun SquareButton(icon: Painter, description: String, filled: Boolean, onClick: () -> Unit) {
    val colors = OoredooTheme.colors
    val shape = RoundedCornerShape(18.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(66.dp)
            .clip(shape)
            .background(if (filled) colors.primary else colors.card)
            .border(3.dp, colors.primary, shape)
            .clickable(onClick = onClick)
    ) {
        Icon(icon, description, tint = if (filled) colors.onPrimary else colors.primary, modifier = Modifier.size(30.dp))
    }
}

@Preview(name = "Up next", widthDp = 928)
@Composable
private fun UpNextPreview() {
    Ooredoo_Robot_AppTheme { UpNextBar("Quantum-Safe Showcase: Live QKD", 2, 4, {}, {}) }
}
