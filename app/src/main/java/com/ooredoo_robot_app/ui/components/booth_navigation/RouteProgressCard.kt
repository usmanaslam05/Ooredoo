package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.core.design_system.theme.TabTextColor

private val CardBorder = Color(0xFFAAAAAA)
private val VisitedBackground = Color(0xFFC3EFD5)
private val VisitedCheck = Color(0xFF1F8A50)
private val UpNextBackground = Color(0xFFEEF4F8)
private val PendingBackground = Color(0xFFEBF0F0)

/**
 * "Your route" while guiding: every stop with its status, then pause, cancel and jump.
 * Once every stop is visited the buttons become "Take a Selfie" and "Back to home".
 */
@Composable
fun RouteProgressCard(
    stops: List<BoothDestination>,
    visitedCount: Int,
    onPauseClick: () -> Unit,
    onCancelClick: () -> Unit,
    onJumpClick: () -> Unit,
    onSelfieClick: () -> Unit,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier,
    onEditRouteClick: (() -> Unit)? = null
) {
    val colors = OoredooTheme.colors
    val shape = RoundedCornerShape(OoredooTheme.radius.md)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.card)
            .border(2.dp, CardBorder, shape)
            .padding(23.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm)) {
            Text(
                text = stringResource(R.string.booth_nav_your_route),
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 34.sp, lineHeight = 48.sp),
                color = colors.onBackground,
                modifier = Modifier.alignByBaseline()
            )
            Text(
                text = stringResource(R.string.booth_nav_visited_count, visitedCount, stops.size),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onBackgroundMuted,
                modifier = Modifier.alignByBaseline()
            )
            if (onEditRouteClick != null) {
                Spacer(Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.booth_nav_edit_route),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.primary,
                    modifier = Modifier
                        .alignByBaseline()
                        .clickable(onClick = onEditRouteClick)
                )
            }
        }

        Column(
            modifier = Modifier.padding(top = 11.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            // two stops per row
            stops.withIndex().chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { (index, stop) ->
                        StopProgressItem(
                            number = index + 1,
                            name = stringResource(shortNameRes(stop)),
                            status = stopStatus(index, visitedCount),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = OoredooTheme.spacing.xl),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (visitedCount >= stops.size) {
                ActionPill(
                    text = stringResource(R.string.booth_nav_take_selfie),
                    onClick = onSelfieClick,
                    outlined = true,
                    modifier = Modifier.weight(1f)
                )
                ActionPill(
                    text = stringResource(R.string.booth_nav_back_home),
                    onClick = onHomeClick,
                    modifier = Modifier.weight(1f)
                )
            } else {
                ActionPill(
                    text = stringResource(R.string.booth_nav_pause),
                    icon = painterResource(R.drawable.ic_booth_pause),
                    onClick = onPauseClick,
                    outlined = true,
                    modifier = Modifier.width(164.dp)
                )
                ActionPill(
                    text = stringResource(R.string.booth_nav_cancel),
                    icon = rememberVectorPainter(Icons.Default.Close),
                    onClick = onCancelClick,
                    outlined = true,
                    modifier = Modifier.width(164.dp)
                )
                Spacer(Modifier.weight(1f))
                ActionPill(
                    text = stringResource(R.string.booth_nav_jump),
                    icon = painterResource(R.drawable.ic_booth_resume),
                    onClick = onJumpClick,
                    modifier = Modifier.width(358.dp)
                )
            }
        }
    }
}

@Composable
private fun StopProgressItem(number: Int, name: String, status: StopStatus, modifier: Modifier = Modifier) {
    val colors = OoredooTheme.colors
    val background = when (status) {
        StopStatus.Visited -> VisitedBackground
        StopStatus.UpNext -> UpNextBackground
        StopStatus.Pending -> PendingBackground
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(32.dp)
                .background(if (status == StopStatus.UpNext) TabTextColor else colors.card, RoundShape)
        ) {
            if (status == StopStatus.Visited) {
                Icon(Icons.Default.Check, null, tint = VisitedCheck, modifier = Modifier.size(18.dp))
            } else {
                Text(
                    number.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (status == StopStatus.UpNext) colors.onPrimary else colors.onBackground
                )
            }
        }
        Text(
            text = if (status == StopStatus.UpNext) stringResource(R.string.booth_nav_up_next, name) else name,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 22.sp, lineHeight = 30.sp),
            color = colors.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActionPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    outlined: Boolean = false,
    icon: Painter? = null
) {
    val colors = OoredooTheme.colors
    val content = if (outlined) colors.primary else colors.onPrimary
    Row(
        modifier = modifier
            .height(OoredooTheme.sizes.button)
            .clip(PillShape)
            .background(if (outlined) colors.card else colors.primary)
            .border(3.dp, colors.primary, PillShape)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.xs, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(28.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = content,
            maxLines = 1
        )
    }
}

@Preview(name = "1. Going to stop 1", widthDp = 928)
@Composable
private fun RouteStop1Preview() = RouteProgressSample(visitedCount = 0)

@Preview(name = "2. Going to stop 2", widthDp = 928)
@Composable
private fun RouteStop2Preview() = RouteProgressSample(visitedCount = 1)

@Preview(name = "3. Going to stop 3", widthDp = 928)
@Composable
private fun RouteStop3Preview() = RouteProgressSample(visitedCount = 2)

@Preview(name = "4. Going to stop 4", widthDp = 928)
@Composable
private fun RouteStop4Preview() = RouteProgressSample(visitedCount = 3)

@Preview(name = "5. Tour completed", widthDp = 928)
@Composable
private fun RouteCompletedPreview() = RouteProgressSample(visitedCount = 4)

@Composable
private fun RouteProgressSample(visitedCount: Int) {
    Ooredoo_Robot_AppTheme {
        RouteProgressCard(
            stops = listOf("sovereign_ai", "quantum_safe", "gpu_bar", "qatar_industries")
                .mapNotNull(BoothCatalog::find),
            visitedCount = visitedCount,
            onPauseClick = {},
            onCancelClick = {},
            onJumpClick = {},
            onSelfieClick = {},
            onHomeClick = {}
        )
    }
}
