package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme

private val PanelPadding = 36.dp
private val CardWidth = 397.dp

@DrawableRes
private fun iconOf(id: String) = when (id) {
    "sovereign_ai" -> R.drawable.ic_booth_cloud
    "quantum_safe" -> R.drawable.ic_booth_shield
    "gpu_bar" -> R.drawable.ic_booth_chip
    else -> R.drawable.ic_location
}

/**
 * Recommended booths over the bottom of the map. Each can be added or removed on its own.
 * With nothing selected it offers the whole recommended tour; otherwise [footer] (the selected
 * stops) is shown instead.
 */
@Composable
fun RecommendedTourPanel(
    destinations: List<BoothDestination>,
    route: List<String>,
    onAddClick: (String) -> Unit,
    onRemoveClick: (String) -> Unit,
    onStartClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
    footer: (@Composable () -> Unit)? = null,
    /** Why each is suggested, by id; without one its description is shown. */
    reasons: Map<String, String> = emptyMap()
) {
    val colors = OoredooTheme.colors
    val spacing = OoredooTheme.spacing
    val shape = RoundedCornerShape(BoothCardRadius)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.card)
            .border(OoredooTheme.sizes.divider, BoothStripBorder, shape)
            // taps on the panel must not reach the map underneath
            .pointerInput(Unit) { detectTapGestures() }
    ) {
        ConstraintLayout(modifier = Modifier.fillMaxWidth()) {
            val (title, close, cards) = createRefs()

            Text(
                text = stringResource(R.string.booth_recommended_panel_title),
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onBackground,
                modifier = Modifier.constrainAs(title) {
                    top.linkTo(parent.top, margin = 32.dp)
                    start.linkTo(parent.start, margin = PanelPadding)
                }
            )
            BoothCloseButton(
                onClick = onCloseClick,
                modifier = Modifier.constrainAs(close) {
                    top.linkTo(parent.top, margin = 20.dp)
                    end.linkTo(parent.end, margin = 20.dp)
                }
            )
            LazyRow(
                modifier = Modifier.constrainAs(cards) {
                    top.linkTo(title.bottom, margin = 16.dp)
                    bottom.linkTo(parent.bottom, margin = 16.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                },
                contentPadding = PaddingValues(horizontal = PanelPadding),
                horizontalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                items(destinations, key = { it.id }) { destination ->
                    val added = destination.id in route
                    RecommendedCard(
                        destination = destination,
                        reason = reasons[destination.id],
                        isAdded = added,
                        onClick = { if (added) onRemoveClick(destination.id) else onAddClick(destination.id) }
                    )
                }
            }
        }

        if (footer != null) {
            footer()
        } else {
            Column(
                modifier = Modifier.padding(start = PanelPadding, end = PanelPadding, bottom = spacing.lg),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    HorizontalDivider(Modifier.weight(1f), color = LineLight)
                    Text(
                        stringResource(R.string.booth_recommended_or),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onBackgroundMuted
                    )
                    HorizontalDivider(Modifier.weight(1f), color = LineLight)
                }
                BoothButton(
                    stringResource(R.string.booth_recommended_start),
                    onStartClick,
                    Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun RecommendedCard(destination: BoothDestination, reason: String?, isAdded: Boolean, onClick: () -> Unit) {
    val colors = OoredooTheme.colors
    val spacing = OoredooTheme.spacing
    val shape = RoundedCornerShape(OoredooTheme.radius.sm)

    Column(
        modifier = Modifier
            .width(CardWidth)
            .clip(shape)
            .border(OoredooTheme.sizes.divider, LineLight, shape)
            .padding(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .background(BrandRedTint, RoundedCornerShape(14.dp))
        ) {
            Icon(
                painterResource(iconOf(destination.id)),
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = stringResource(destination.nameRes),
            style = MaterialTheme.typography.titleMedium,
            color = colors.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = reason ?: stringResource(destination.descriptionRes),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onBackgroundMuted,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(OoredooTheme.sizes.iconButtonSmall)
                .clickable(onClick = onClick)
                .padding(horizontal = spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.md)
        ) {
            Icon(
                if (isAdded) Icons.Default.Close else Icons.Default.Add,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(OoredooTheme.sizes.iconMd)
            )
            Text(
                text = stringResource(
                    if (isAdded) R.string.booth_remove_from_route else R.string.booth_add_to_route
                ),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.primary
            )
        }
    }
}

@Preview(name = "Recommended: nothing selected", widthDp = 928)
@Composable
private fun RecommendedEmptyPreview() = RecommendedSample(route = emptyList())

@Preview(name = "Recommended: one added", widthDp = 928)
@Composable
private fun RecommendedOnePreview() = RecommendedSample(route = listOf("sovereign_ai"))

@Preview(name = "Recommended: two added", widthDp = 928)
@Composable
private fun RecommendedTwoPreview() = RecommendedSample(route = listOf("sovereign_ai", "quantum_safe"))

@Composable
private fun RecommendedSample(route: List<String>) {
    Ooredoo_Robot_AppTheme {
        RecommendedTourPanel(
            destinations = BoothCatalog.recommended,
            route = route,
            onAddClick = {},
            onRemoveClick = {},
            onStartClick = {},
            onCloseClick = {},
            footer = if (route.isEmpty()) null else ({
                RouteSummaryPanel(
                    stops = route.mapNotNull(BoothCatalog::find),
                    compact = true,
                    onStartClick = {},
                    onRemoveStop = {},
                    onCloseClick = {}
                )
            })
        )
    }
}
