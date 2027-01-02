package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.RoundShape

/** Shared by the cards that sit over the bottom of the map. */
internal val BoothCardRadius = 28.dp
internal val BoothStripGrey = Color(0xFFEFEFEF)
internal val BoothStripBorder = Color(0xFFAAAAAA)

private val ChipWidth = 240.dp
private val ChipNameWidth = 134.dp
private val PanelPadding = 40.dp

/**
 * The selected stops.
 * [compact] is the grey strip joined to a destination preview, otherwise the full "N stops selected" card.
 */
@Composable
fun RouteSummaryPanel(
    stops: List<BoothDestination>,
    compact: Boolean,
    onStartClick: () -> Unit,
    onRemoveStop: (String) -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** Continue browsing, the stops stay selected. */
    onAddStopClick: () -> Unit = {},
    /** Not null while guidance is underway: the route cannot be changed until it is ended. */
    onEndGuidance: (() -> Unit)? = null
) {
    val colors = OoredooTheme.colors
    val spacing = OoredooTheme.spacing
    val shape = RoundedCornerShape(BoothCardRadius)
    val title = pluralStringResource(R.plurals.booth_stops_selected, stops.size, stops.size)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (compact) BoothStripGrey else colors.card)
            .border(OoredooTheme.sizes.divider, BoothStripBorder, shape)
            .pointerInput(Unit) { detectTapGestures() }
    ) {
        if (compact) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PanelPadding, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(spacing.lg)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 30.sp, lineHeight = 42.sp),
                            color = colors.onBackground
                        )
                        Text(
                            text = stringResource(routeHint(onEndGuidance)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onBackgroundMuted
                        )
                    }
                    StopChips(stops, onRemoveStop)
                }
                if (onEndGuidance != null) {
                    BoothButton(stringResource(R.string.booth_end_guidance), onEndGuidance)
                } else {
                    BoothButton(stringResource(R.string.booth_start_navigation), onStartClick)
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(PanelPadding)
                ) {
                    Text(text = title, style = MaterialTheme.typography.headlineLarge, color = colors.onBackground)
                    Text(
                        text = stringResource(routeHint(onEndGuidance)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onBackgroundMuted
                    )
                    Spacer(Modifier.height(spacing.xl))
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.md)) {
                        if (onEndGuidance != null) {
                            BoothButton(stringResource(R.string.booth_end_guidance), onEndGuidance)
                        } else {
                            BoothButton(stringResource(R.string.booth_start_navigation), onStartClick)
                            BoothButton(stringResource(R.string.booth_add_another_stop), onAddStopClick, outlined = true)
                        }
                    }
                }
                BoothCloseButton(onCloseClick, Modifier.padding(top = 20.dp, end = 20.dp))
            }
            HorizontalDivider(thickness = OoredooTheme.sizes.divider, color = BoothStripBorder)
            StopChips(
                stops = stops,
                onRemoveStop = onRemoveStop,
                modifier = Modifier.background(BoothStripGrey),
                contentPadding = PaddingValues(horizontal = PanelPadding, vertical = 20.dp)
            )
        }
    }
}

private fun routeHint(onEndGuidance: (() -> Unit)?) =
    if (onEndGuidance != null) R.string.booth_guidance_locked else R.string.booth_route_hint

/** "1 > 2 > 3" row of chips, scrolls sideways when they do not fit. */
@Composable
private fun StopChips(
    stops: List<BoothDestination>,
    onRemoveStop: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues()
) {
    val listState = rememberLazyListState()
    val gap = OoredooTheme.spacing.sm

    // keep the newest stop in view
    LaunchedEffect(stops.size) { if (stops.isNotEmpty()) listState.animateScrollToItem(stops.lastIndex) }

    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(stops, key = { _, stop -> stop.id }) { index, stop ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                if (index > 0) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        null,
                        tint = OoredooTheme.colors.onBackground,
                        modifier = Modifier.size(OoredooTheme.sizes.iconSm)
                    )
                }
                StopChip(index + 1, stringResource(stop.nameRes), onRemove = { onRemoveStop(stop.id) })
            }
        }
    }
}

@Composable
private fun StopChip(number: Int, name: String, onRemove: () -> Unit) {
    val colors = OoredooTheme.colors
    Row(
        modifier = Modifier
            .width(ChipWidth)
            .height(OoredooTheme.sizes.iconButtonSmall)
            .clip(RoundedCornerShape(OoredooTheme.radius.sm))
            .background(colors.surface)
            .padding(start = OoredooTheme.spacing.md, end = OoredooTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StopNumber(number)
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(start = OoredooTheme.spacing.md)
                .width(ChipNameWidth)
        )
        Spacer(Modifier.weight(1f))
        Icon(
            Icons.Default.Close,
            contentDescription = stringResource(R.string.booth_remove_stop, name),
            tint = colors.onBackgroundMuted,
            modifier = Modifier
                .size(OoredooTheme.sizes.iconMd)
                .clip(RoundShape)
                .clickable(onClick = onRemove)
                .padding(OoredooTheme.spacing.xs)
        )
    }
}

/** Red circle with the stop number. */
@Composable
fun StopNumber(number: Int) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(OoredooTheme.sizes.iconMd)
            .background(OoredooTheme.colors.primary, RoundShape)
    ) {
        Text(number.toString(), style = MaterialTheme.typography.labelSmall, color = OoredooTheme.colors.onPrimary)
    }
}
