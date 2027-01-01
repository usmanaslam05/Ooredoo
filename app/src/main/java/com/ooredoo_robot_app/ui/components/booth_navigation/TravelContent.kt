package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme

/** Middle of the screen while driving to a stop: heading, map and "Your route". */
@Composable
fun TravelContent(
    stops: List<BoothDestination>,
    visitedCount: Int,
    onPauseClick: () -> Unit,
    onCancelClick: () -> Unit,
    onJumpClick: () -> Unit,
    onSelfieClick: () -> Unit,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier,
    onEditRouteClick: (() -> Unit)? = null,
    rememberedQuestion: String? = null
) {
    // once everything is visited the heading stays on the last stop
    val index = visitedCount.coerceAtMost(stops.lastIndex)
    val completed = visitedCount >= stops.size

    ConstraintLayout(modifier = modifier.fillMaxSize()) {
        val (pill, title, subtitle, map, route, scrim) = createRefs()

        BoothStatusPill(
            text = stringResource(if (completed) R.string.booth_nav_completed else R.string.booth_nav_navigating),
            tone = BoothTone.Alert,
            modifier = Modifier.constrainAs(pill) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
            }
        )
        BoothHeadline(
            text = if (completed) {
                stringResource(R.string.booth_nav_made_it)
            } else {
                stringResource(R.string.booth_nav_follow_me, stringResource(stops[index].nameRes))
            },
            modifier = Modifier.constrainAs(title) {
                top.linkTo(pill.bottom, margin = 16.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )
        Text(
            text = if (completed) {
                stringResource(R.string.booth_nav_all_visited, stops.size, stops.size)
            } else {
                stringResource(R.string.booth_nav_stop_progress, index + 1, stops.size, visitedCount)
            },
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Normal),
            color = OoredooTheme.colors.onBackgroundMuted,
            modifier = Modifier.constrainAs(subtitle) {
                top.linkTo(title.bottom, margin = 16.dp)
                start.linkTo(parent.start)
            }
        )
        RouteProgressCard(
            stops = stops,
            visitedCount = visitedCount,
            onPauseClick = onPauseClick,
            onCancelClick = onCancelClick,
            onJumpClick = onJumpClick,
            onSelfieClick = onSelfieClick,
            onHomeClick = onHomeClick,
            onEditRouteClick = onEditRouteClick,
            modifier = Modifier.constrainAs(route) { bottom.linkTo(parent.bottom) }
        )
        if (rememberedQuestion != null) {
            Box(
                Modifier
                    .constrainAs(scrim) {
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                        height = Dimension.fillToConstraints
                    }
                    .background(BoothScrim)
            )
        }
        BoothNavigationMap(
            destinations = BoothCatalog.destinations,
            stops = stops.map { it.id },
            visitedCount = visitedCount,
            rememberedQuestion = rememberedQuestion,
            dimmed = rememberedQuestion != null,
            modifier = Modifier.constrainAs(map) {
                top.linkTo(subtitle.bottom, margin = 26.dp)
                bottom.linkTo(route.top, margin = 23.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
                height = Dimension.fillToConstraints
            }
        )
    }
}

@Preview(name = "1. Going to stop 1", widthDp = 928, heightDp = 1270, showBackground = true)
@Composable
private fun TravelFirstPreview() = TravelSample(visitedCount = 0)

@Preview(name = "2. Going to stop 2", widthDp = 928, heightDp = 1270, showBackground = true)
@Composable
private fun TravelSecondPreview() = TravelSample(visitedCount = 1)

@Preview(name = "3. Tour completed", widthDp = 928, heightDp = 1270, showBackground = true)
@Composable
private fun TravelDonePreview() = TravelSample(visitedCount = 4)

@Preview(name = "4. Question remembered", widthDp = 928, heightDp = 1270, showBackground = true)
@Composable
private fun TravelQuestionPreview() = TravelSample(visitedCount = 0, question = "5G Experience")

@Composable
private fun TravelSample(visitedCount: Int, question: String? = null) {
    Ooredoo_Robot_AppTheme {
        TravelContent(
            stops = listOf("sovereign_ai", "quantum_safe", "gpu_bar", "qatar_industries")
                .mapNotNull(BoothCatalog::find),
            visitedCount = visitedCount,
            onPauseClick = {},
            onCancelClick = {},
            onJumpClick = {},
            onSelfieClick = {},
            onHomeClick = {},
            onEditRouteClick = if (question != null) ({}) else null,
            rememberedQuestion = question
        )
    }
}
