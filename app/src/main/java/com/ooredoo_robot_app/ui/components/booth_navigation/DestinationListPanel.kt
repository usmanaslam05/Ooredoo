package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme

/** List view of the same destinations (mock-up 08). A row opens the preview, it does not add a stop. */
@Composable
fun DestinationListPanel(
    destinations: List<BoothDestination>,
    route: List<String>,
    onDestinationClick: (String) -> Unit,
    /** Null when there is no map to return to. */
    onMapClick: (() -> Unit)?,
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.booth_list_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onBackground
                )
                Text(
                    pluralStringResource(R.plurals.booth_destination_count, destinations.size, destinations.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onBackgroundMuted
                )
            }
            onMapClick?.let {
                BoothButton(stringResource(R.string.booth_map_view), it, outlined = true, compact = true)
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            items(destinations, key = { it.id }) { destination ->
                val stop = route.indexOf(destination.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(OoredooTheme.radius.sm))
                        .border(OoredooTheme.sizes.divider, LineLight, RoundedCornerShape(OoredooTheme.radius.sm))
                        .clickable { onDestinationClick(destination.id) }
                        .padding(spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    if (stop >= 0) {
                        StopNumber(stop + 1)
                    } else {
                        Icon(
                            painterResource(R.drawable.ic_location),
                            null,
                            tint = colors.primary,
                            modifier = Modifier.size(OoredooTheme.sizes.iconMd)
                        )
                    }
                    Column {
                        Text(
                            stringResource(destination.nameRes),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onBackground
                        )
                        Text(
                            stringResource(destination.descriptionRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onBackgroundMuted
                        )
                    }
                }
            }
        }
    }
}
