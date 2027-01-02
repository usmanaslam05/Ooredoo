package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.tooling.preview.Preview
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.domain.remote.http.model.home.HomeCategory
import com.ooredoo_robot_app.utils.PreviewDimen

/**
 * Quick explore: the Home categories as a 3 column grid (same tiles and clicks as Home) and the
 * "At the summit" shortcuts as small pills below it.
 */
@Composable
fun QuickExploreContent(
    categories: List<HomeCategory>,
    onOpenPlans: () -> Unit,
    onOpenAllServices: () -> Unit,
    onOpenBooths: () -> Unit,
    onOpenSelfie: () -> Unit,
    onOpenBestPlan: () -> Unit,
    isObotExpanded: Boolean = false,
    modifier: Modifier
) {
    val spacing = OoredooTheme.spacing
    // the chat takes most of the height when expanded: shorter tiles, tighter gaps and pills
    val tileHeight = if (isObotExpanded) 170.dp else 170.dp
    val gap = if (isObotExpanded) spacing.sm else spacing.lg

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    // "Postpaid plans" tile first, then the other tiles, then "View all services"
    val tiles = buildList {
        categories.filterIsInstance<HomeCategory.MobilePlan>().firstOrNull()?.let {
            add(QuickTile(localized(it.title, it.titleAr, isRtl), R.drawable.ic_sim, onOpenPlans))
        }
        categories.filterIsInstance<HomeCategory.Tile>().forEach {
            add(QuickTile(localized(it.title, it.titleAr, isRtl), quickTileIcon(it.iconKey), onOpenPlans))
        }
    } + QuickTile(stringResource(R.string.home_category_all_services), R.drawable.ic_view_all_services, onOpenAllServices)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        tiles.chunked(3).forEach { rowTiles ->
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.md)) {
                rowTiles.forEach { tile ->
                    CategoryTile(
                        title = tile.title,
                        icon = tile.icon,
                        onClick = tile.onClick,
                        modifier = Modifier.weight(1f).height(tileHeight)
                    )
                }
                // keeps the last tile the same width when the row is not full
                repeat(3 - rowTiles.size) { Spacer(Modifier.weight(1f)) }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.quick_explore_at_the_summit),
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )
            SummitPill(stringResource(R.string.home_find_a_booth), Icons.Filled.LocationOn, isObotExpanded, onOpenBooths)
            // FIXME: Home has no action for the selfie card yet, so this does nothing either
            SummitPill(stringResource(R.string.home_selfie_title), Icons.Filled.Face, isObotExpanded, onOpenSelfie)
            // FIXME: no "Best plan for travel" flow exists yet
//            SummitPill(stringResource(R.string.quick_explore_best_plan_travel), Icons.Filled.Star, isObotExpanded, onOpenBestPlan)
        }
    }
}

/* The Arabic text of a Home category in Arabic, when it has one */
internal fun localized(english: String, arabic: String, isRtl: Boolean): String =
    if (isRtl && arabic.isNotBlank()) arabic else english

private class QuickTile(val title: String, val icon: Int, val onClick: () -> Unit)

// same keys as the Home tiles, with a fallback so an unknown key never crashes
private fun quickTileIcon(iconKey: String): Int = when (iconKey) {
    "home" -> R.drawable.ic_home
    "esim" -> R.drawable.ic_esim
    "business" -> R.drawable.ic_bag_unfilled
    else -> R.drawable.ic_plan
}

@Composable
private fun SummitPill(text: String, icon: ImageVector, compact: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.White,
        border = BorderStroke(1.dp, LineLight),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 28.dp, vertical = if (compact) 10.dp else 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = BrandRed, modifier = Modifier.size(24.dp))
            Text(text, style = MaterialTheme.typography.titleMedium, color = Ink)
        }
    }
}


@Preview(
    showSystemUi = true,
    name = "Quick Explore Preview",
    device = PreviewDimen.device
)
@Composable
fun QuickExploreContentPreview() {
    QuickExploreContent(
        categories = listOf(
            HomeCategory.MobilePlan(
                title = "Postpaid Plans",
                subtitle = "Explore our postpaid offers"
            ),
            HomeCategory.Tile(
                id = "esim",
                title = "eSIM",
                iconKey = "esim",
                style = HomeCategory.Style.Light
            ),
            HomeCategory.Tile(
                id = "business",
                title = "Business",
                iconKey = "business",
                style = HomeCategory.Style.Tinted
            ),
            HomeCategory.Tile(
                id = "home",
                title = "Home Internet",
                iconKey = "home",
                style = HomeCategory.Style.Dark
            ),
            HomeCategory.Tile(
                id = "mobile",
                title = "Mobile Services",
                iconKey = "mobile",
                style = HomeCategory.Style.Light
            ),
            HomeCategory.Tile(
                id = "roaming",
                title = "Roaming",
                iconKey = "roaming",
                style = HomeCategory.Style.Tinted
            )
        ),
        onOpenPlans = {},
        onOpenAllServices = {},
        onOpenBooths = {},
        onOpenSelfie = {},
        onOpenBestPlan = {},
        modifier = Modifier.fillMaxWidth()
            .padding(20.dp)
    )
}
