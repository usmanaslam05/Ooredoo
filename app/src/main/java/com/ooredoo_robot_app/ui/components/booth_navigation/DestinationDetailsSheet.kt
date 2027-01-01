package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.utils.extensions.toQrCode
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.ResponsiveScale

/**
 * "View more details" drawer, same style as the Journey 1 sheets.
 * Only what exists for this destination is shown: its highlights, artwork and QR code.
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
            .verticalScroll(rememberScrollState())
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
        destination.artworkRes?.let {
            Image(
                painter = painterResource(it),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(OoredooTheme.radius.md))
            )
        }
        val highlights = highlightsFor(destination.id)
        if (highlights.isEmpty()) {
            Text(
                stringResource(R.string.booth_details_unavailable),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onBackgroundMuted
            )
        } else {
            ExploreHighlights(highlights)
        }
        destination.detailsUrl?.let { DetailsQrCode(it) }
    }
}

@Composable
private fun DetailsQrCode(url: String) {
    val code = remember(url) { url.toQrCode(400)?.asImageBitmap() } ?: return
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm)
    ) {
        Image(bitmap = code, contentDescription = null, modifier = Modifier.size(200.dp))
        Text(
            stringResource(R.string.qr_scan_to_continue),
            style = MaterialTheme.typography.bodyMedium,
            color = OoredooTheme.colors.onBackground
        )
    }
}

@Preview(name = "Destination details", widthDp = 1080, showBackground = true)
@Composable
private fun DestinationDetailsPreview() {
    Ooredoo_Robot_AppTheme { DestinationDetailsContent(BoothCatalog.destinations[1], onDismiss = {}) }
}
