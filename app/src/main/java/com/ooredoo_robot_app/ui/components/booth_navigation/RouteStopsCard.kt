package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Paper
import com.ooredoo_robot_app.core.design_system.theme.PillShape

/** "Your stops": numbered list, drag the handle to change the order before leaving. */
@Composable
fun RouteStopsCard(
    stops: List<BoothDestination>,
    onMove: (from: Int, to: Int) -> Unit,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = OoredooTheme.colors
    val spacing = OoredooTheme.spacing
    val shape = RoundedCornerShape(OoredooTheme.radius.md)

    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.card)
            .border(OoredooTheme.sizes.divider, LineLight, shape)
            .padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        Text(stringResource(R.string.booth_your_stops), style = MaterialTheme.typography.labelMedium, color = colors.onBackgroundMuted)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            stops.forEachIndexed { index, stop ->
                key(stop.id) {
                    StopRow(
                        index = index,
                        count = stops.size,
                        name = stringResource(stop.nameRes),
                        onMove = onMove
                    )
                }
            }
        }

        BoothButton(stringResource(R.string.booth_start_now), onStartClick, Modifier.fillMaxWidth())
    }
}

@Composable
private fun StopRow(index: Int, count: Int, name: String, onMove: (Int, Int) -> Unit) {
    val colors = OoredooTheme.colors
    val spacing = OoredooTheme.spacing
    val rowHeight = OoredooTheme.sizes.button
    val currentIndex by rememberUpdatedState(index)
    val currentCount by rememberUpdatedState(count)
    val currentOnMove by rememberUpdatedState(onMove)
    var dragOffset by remember { mutableFloatStateOf(0f) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (dragOffset != 0f) 1f else 0f)
            .graphicsLayer { translationY = dragOffset },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        val arrow = colors.onBackgroundMuted
        Box(
            // small arrow pointing to the next stop, drawn below the number
            Modifier.drawBehind {
                if (index < count - 1) {
                    val x = size.width / 2
                    val top = size.height + 6.dp.toPx()
                    val end = top + 16.dp.toPx()
                    val wing = 5.dp.toPx()
                    val line = 2.dp.toPx()
                    drawLine(arrow, Offset(x, top), Offset(x, end), line)
                    drawLine(arrow, Offset(x - wing, end - wing), Offset(x, end), line)
                    drawLine(arrow, Offset(x + wing, end - wing), Offset(x, end), line)
                }
            }
        ) {
            StopNumber(index + 1)
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .height(rowHeight)
                .clip(RoundedCornerShape(OoredooTheme.radius.sm))
                .background(Paper)
                .padding(start = spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onBackground,
                // the full name, over two lines when needed
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (count > 1 && (index == 0 || index == count - 1)) {
                Text(
                    text = stringResource(if (index == 0) R.string.booth_first_stop else R.string.booth_last_stop),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onBackgroundMuted,
                    modifier = Modifier
                        .background(colors.card, PillShape)
                        .padding(horizontal = spacing.md, vertical = spacing.xs)
                )
            }
            if (count > 1) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(rowHeight)
                        .pointerInput(Unit) {
                            val step = (rowHeight + spacing.sm).toPx()
                            detectDragGestures(
                                onDragEnd = { dragOffset = 0f },
                                onDragCancel = { dragOffset = 0f }
                            ) { change, amount ->
                                change.consume()
                                dragOffset += amount.y
                                // past half a row: swap with the neighbour
                                val direction = when {
                                    dragOffset > step / 2 && currentIndex < currentCount - 1 -> 1
                                    dragOffset < -step / 2 && currentIndex > 0 -> -1
                                    else -> 0
                                }
                                if (direction != 0) {
                                    currentOnMove(currentIndex, currentIndex + direction)
                                    dragOffset -= direction * step
                                }
                            }
                        }
                ) {
                    Icon(
                        Icons.Default.Menu,
                        contentDescription = stringResource(R.string.booth_reorder_stop, name),
                        tint = colors.onBackgroundMuted,
                        modifier = Modifier.size(OoredooTheme.sizes.iconSm)
                    )
                }
            }
        }
    }
}
