package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.Night
import com.ooredoo_robot_app.core.design_system.theme.NightMuted
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.White

/** "Discover the booth your way": full tour and recommended tour. */
@Composable
fun TourOptionCards(
    onFullTourClick: () -> Unit,
    onRecommendedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md)) {
        Text(
            text = stringResource(R.string.booth_discover_title),
            style = MaterialTheme.typography.titleSmall,
            color = OoredooTheme.colors.onBackground
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.lg)
        ) {
            TourCard(
                title = stringResource(R.string.booth_full_tour_title),
                subtitle = stringResource(R.string.booth_full_tour_subtitle),
                icon = R.drawable.ic_booth_map,
                action = stringResource(R.string.booth_start_now),
                dark = true,
                onClick = onFullTourClick,
                modifier = Modifier.weight(1f)
            )
            TourCard(
                title = stringResource(R.string.booth_recommended_title),
                subtitle = stringResource(R.string.booth_recommended_subtitle),
                icon = R.drawable.ic_booth_recommended,
                action = stringResource(R.string.booth_explore_more),
                dark = false,
                onClick = onRecommendedClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TourCard(
    title: String,
    subtitle: String,
    icon: Int,
    action: String,
    dark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val colors = OoredooTheme.colors
    val shape = RoundedCornerShape(OoredooTheme.radius.md)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (dark) Night else colors.card)
            .border(OoredooTheme.sizes.divider, LineLight, shape)
            .padding(OoredooTheme.spacing.md)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.xs)
        ) {
            Icon(painterResource(icon), null, tint = colors.primary, modifier = Modifier.size(OoredooTheme.sizes.iconSm))
            Text(title, style = MaterialTheme.typography.titleSmall, color = if (dark) White else colors.onBackground, maxLines = 1)
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = if (dark) NightMuted else colors.onBackgroundMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(OoredooTheme.spacing.sm))
        BoothButton(action, onClick, Modifier.fillMaxWidth(), compact = true)
    }
}
