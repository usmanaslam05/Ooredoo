package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme

data class BoothHighlight(
    @StringRes val titleRes: Int,
    @StringRes val bodyRes: Int,
    @DrawableRes val iconRes: Int
)

private fun highlight(title: Int, body: Int, icon: Int) = BoothHighlight(title, body, icon)

private val IndustryHighlights = listOf(
    highlight(R.string.booth_highlight_industry, R.string.booth_highlight_industry_body, R.drawable.ic_booth_chip),
    highlight(R.string.booth_highlight_logistics, R.string.booth_highlight_logistics_body, R.drawable.ic_booth_map)
)

/**
 * Cards shown for each booth, as in the mock-ups. A booth without its own has none: another booth's
 * facts are never shown for it.
 * FIXME: the texts must come from Ooredoo.
 */
fun highlightsFor(boothId: String): List<BoothHighlight> = when (boothId) {
    "gpu_bar" -> listOf(
        highlight(R.string.booth_highlight_gpu, R.string.booth_highlight_gpu_body, R.drawable.ic_booth_chip),
        highlight(R.string.booth_highlight_training, R.string.booth_highlight_training_body, R.drawable.ic_booth_cloud)
    )
    "quantum_safe" -> listOf(
        highlight(R.string.booth_highlight_qkd, R.string.booth_highlight_qkd_body, R.drawable.ic_booth_chip),
        highlight(R.string.booth_highlight_qsafe, R.string.booth_highlight_qsafe_body, R.drawable.ic_booth_shield)
    )
    "qatar_industries" -> IndustryHighlights
    else -> emptyList()
}

/** "What you can explore": cards that scroll sideways. */
@Composable
fun ExploreHighlights(highlights: List<BoothHighlight>, modifier: Modifier = Modifier) {
    if (highlights.isEmpty()) {
        // still placed, what is below is constrained to it
        Box(modifier)
        return
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md)
    ) {
        Text(
            text = stringResource(R.string.booth_arrival_explore),
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 44.sp),
            color = OoredooTheme.colors.onBackground
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(21.dp)) {
            items(highlights) { HighlightCard(it) }
        }
    }
}

@Composable
private fun HighlightCard(highlight: BoothHighlight) {
    val colors = OoredooTheme.colors
    val shape = RoundedCornerShape(OoredooTheme.radius.md)
    Column(
        modifier = Modifier
            .width(453.dp)
            .height(218.dp)
            .clip(shape)
            .background(colors.card)
            .border(OoredooTheme.sizes.divider, LineLight, shape)
            .padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(64.dp).background(BrandRedTint, RoundedCornerShape(18.dp))
            ) {
                Icon(painterResource(highlight.iconRes), null, tint = colors.primary, modifier = Modifier.size(32.dp))
            }
            Text(
                text = stringResource(highlight.titleRes),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onBackground,
                maxLines = 2
            )
        }
        Text(
            text = stringResource(highlight.bodyRes),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onBackgroundMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(name = "Explore highlights", widthDp = 928)
@Composable
private fun ExploreHighlightsPreview() {
    Ooredoo_Robot_AppTheme { ExploreHighlights(highlightsFor("quantum_safe")) }
}
