package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.tooling.preview.Preview
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.ResponsiveScale

/**
 * "View more details" drawer, same style as the Journey 1 sheets.
 * Only approved text is shown: highlights, artwork and QR are added once Ooredoo supplies them.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestinationDetailsSheet(destination: BoothDestination, onDismiss: () -> Unit) {
    val colors = OoredooTheme.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetMaxWidth = Dp.Unspecified,
        shape = RoundedCornerShape(topStart = OoredooTheme.radius.lg, topEnd = OoredooTheme.radius.lg),
        containerColor = colors.card
    ) {
        // the sheet is a new window with the real density, scale it like OoredooDialog does
        ResponsiveScale {
            DestinationDetailsContent(destination, onDismiss)
        }
    }
}

/** Content of the sheet without its window, so it can also be previewed. */
@Composable
private fun DestinationDetailsContent(destination: BoothDestination, onDismiss: () -> Unit) {
    val colors = OoredooTheme.colors
    val spacing = OoredooTheme.spacing

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.xxl)
            .padding(bottom = spacing.huge),
        verticalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                destination.categoryRes?.let { CategoryBadge(stringResource(it)) }
                Text(
                    stringResource(destination.nameRes),
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.onBackground
                )
            }
            BoothCloseButton(onDismiss)
        }
        Text(
            stringResource(destination.descriptionRes),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onBackgroundMuted
        )
    }
}

@Preview(name = "Destination details", widthDp = 1080, showBackground = true)
@Composable
private fun DestinationDetailsPreview() {
    Ooredoo_Robot_AppTheme { DestinationDetailsContent(BoothCatalog.destinations[1], onDismiss = {}) }
}
