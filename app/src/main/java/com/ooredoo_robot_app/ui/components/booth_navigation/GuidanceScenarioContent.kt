package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme

/** What stopped the robot, and the [stops] (agent names) it was guiding to. */
data class BoothAlert(val scenario: GuidanceScenario, val stops: List<String>, val visitedCount: Int)

sealed interface GuidanceScenario {
    data class Blocked(val secondsLeft: Int, val attempt: Int, val maxAttempts: Int = 3) : GuidanceScenario

    /** [resumeProgress] from 0 to 1 while guidance is resuming, null before that. */
    data class Cleared(val resumeProgress: Float? = null) : GuidanceScenario
    data object NeedsHelp : GuidanceScenario
    data object Ended : GuidanceScenario
}

/**
 * Middle of the screen when something stops the robot.
 *
 * [onPrimaryClick] is Request assistance, Resume now, Continue guidance or Explore destinations.
 * [onSecondaryClick] is Cancel guidance, or Take a selfie once guidance has ended.
 */
@Composable
fun GuidanceScenarioContent(
    scenario: GuidanceScenario,
    stops: List<BoothDestination>,
    visitedCount: Int,
    onPrimaryClick: () -> Unit,
    /** Null hides the button. */
    onSecondaryClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    // FIXME: placeholder, part way down the first leg as in the mock-ups; must come from the robot
    robotPosition: Offset = Offset(491f, 512f)
) {
    val next = stops[visitedCount.coerceAtMost(stops.lastIndex)]
    val ended = scenario is GuidanceScenario.Ended

    val pill: Int
    val tone: BoothTone
    val headline: Int
    val marker: MapMarker
    val primary: Int
    when (scenario) {
        is GuidanceScenario.Blocked -> {
            pill = R.string.booth_guide_paused
            tone = BoothTone.Warning
            headline = R.string.booth_guide_blocked_headline
            marker = MapMarker.Blocked
            primary = R.string.booth_guide_request_help
        }
        is GuidanceScenario.Cleared -> {
            pill = R.string.booth_guide_ready
            tone = BoothTone.Success
            headline = R.string.booth_guide_cleared_headline
            marker = MapMarker.Cleared
            primary = R.string.booth_guide_resume_now
        }
        GuidanceScenario.NeedsHelp -> {
            pill = R.string.booth_guide_paused
            tone = BoothTone.Warning
            headline = R.string.booth_guide_help_headline
            marker = MapMarker.Help
            primary = R.string.booth_guide_continue
        }
        GuidanceScenario.Ended -> {
            pill = R.string.booth_guide_ended
            tone = BoothTone.Alert
            headline = R.string.booth_guide_ended_headline
            marker = MapMarker.Stopped
            primary = R.string.booth_guide_explore
        }
    }

    // scrolls rather than cuts the buttons off on a shorter body
    ConstraintLayout(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        val (pillRef, title, map, card, secondaryButton, primaryButton, progress) = createRefs()

        BoothStatusPill(
            text = stringResource(pill),
            tone = tone,
            modifier = Modifier.constrainAs(pillRef) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
            }
        )
        BoothHeadline(
            text = stringResource(headline),
            modifier = Modifier.constrainAs(title) {
                top.linkTo(pillRef.bottom, margin = 16.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )
        BoothNavigationMap(
            destinations = BoothCatalog.destinations,
            stops = stops.map { it.id },
            visitedCount = visitedCount,
            marker = marker,
            robotPosition = robotPosition,
            modifier = Modifier.constrainAs(map) {
                top.linkTo(title.bottom, margin = 26.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
                height = Dimension.value(615.dp)
            }
        )

        val cardModifier = Modifier.constrainAs(card) { top.linkTo(map.bottom, margin = 23.dp) }
        when (scenario) {
            is GuidanceScenario.Blocked -> GuidanceStatusCard(
                title = stringResource(R.string.booth_guide_blocked_title),
                message = stringResource(R.string.booth_guide_blocked_message),
                iconBackground = BoothTone.Warning.background,
                icon = rememberVectorPainter(Icons.Default.Warning),
                iconTint = BoothTone.Warning.content,
                modifier = cardModifier
            ) {
                GuidanceFooterRow(
                    stringResource(R.string.booth_guide_checking_again, scenario.secondsLeft),
                    stringResource(R.string.booth_guide_attempt, scenario.attempt, scenario.maxAttempts)
                )
            }
            is GuidanceScenario.Cleared -> GuidanceStatusCard(
                title = stringResource(R.string.booth_guide_cleared_title),
                message = stringResource(R.string.booth_guide_cleared_message),
                iconBackground = BoothTone.Success.background,
                icon = rememberVectorPainter(Icons.Default.Check),
                iconTint = BoothTone.Success.content,
                modifier = cardModifier
            ) {
                GuidanceFooterRow(
                    stringResource(R.string.booth_guide_next_stop, stringResource(shortNameRes(next)))
                )
            }
            GuidanceScenario.NeedsHelp -> GuidanceStatusCard(
                title = stringResource(R.string.booth_guide_help_title),
                message = stringResource(R.string.booth_guide_help_message),
                // FIXME: the design shows a photo of a staff member here
                iconBackground = Color(0xFFCBDAF2),
                icon = rememberVectorPainter(Icons.Default.Person),
                iconTint = Color.White,
                modifier = cardModifier
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md)
                ) {
                    Icon(Icons.Default.Info, null, tint = OoredooTheme.colors.onBackgroundMuted)
                    GuidanceFooterRow(stringResource(R.string.booth_guide_help_info))
                }
            }
            GuidanceScenario.Ended -> GuidanceStatusCard(
                title = stringResource(R.string.booth_guide_ended_title),
                message = stringResource(R.string.booth_guide_ended_message),
                iconBackground = BoothTone.Success.background,
                icon = painterResource(R.drawable.ic_booth_shield),
                iconTint = BoothTone.Success.content,
                modifier = cardModifier
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        stringResource(R.string.booth_guide_previous),
                        style = MaterialTheme.typography.bodyLarge,
                        color = OoredooTheme.colors.onBackgroundMuted
                    )
                    Text(
                        stringResource(shortNameRes(next)),
                        style = MaterialTheme.typography.titleMedium,
                        color = OoredooTheme.colors.onBackground
                    )
                }
            }
        }

        if (onSecondaryClick != null) {
            BoothButton(
                text = stringResource(if (ended) R.string.booth_nav_take_selfie else R.string.booth_guide_cancel),
                onClick = onSecondaryClick,
                outlined = true,
                modifier = Modifier.constrainAs(secondaryButton) {
                    top.linkTo(card.bottom, margin = 40.dp)
                    start.linkTo(parent.start)
                    end.linkTo(primaryButton.start, margin = 8.dp)
                    width = Dimension.fillToConstraints
                }
            )
        }
        BoothButton(
            text = stringResource(primary),
            onClick = onPrimaryClick,
            modifier = Modifier.constrainAs(primaryButton) {
                top.linkTo(card.bottom, margin = 40.dp)
                if (onSecondaryClick != null) start.linkTo(secondaryButton.end, margin = 8.dp)
                else start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )

        val resumeProgress = (scenario as? GuidanceScenario.Cleared)?.resumeProgress
        if (resumeProgress != null) {
            Column(
                modifier = Modifier.constrainAs(progress) { top.linkTo(primaryButton.bottom, margin = 44.dp) },
                verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.lg)
            ) {
                GuidanceFooterRow(
                    stringResource(R.string.booth_guide_resuming),
                    stringResource(R.string.booth_guide_please_wait)
                )
                LinearProgressIndicator(
                    progress = { resumeProgress },
                    color = OoredooTheme.colors.primary,
                    trackColor = Color(0xFFEBF0F0),
                    modifier = Modifier.fillMaxWidth().height(8.dp)
                )
            }
        }
    }
}

@Preview(name = "1. Path blocked", widthDp = 928, heightDp = 1270, showBackground = true)
@Composable
private fun BlockedPreview() = ScenarioSample(GuidanceScenario.Blocked(secondsLeft = 5, attempt = 3), 0)

@Preview(name = "2. Path cleared", widthDp = 928, heightDp = 1270, showBackground = true)
@Composable
private fun ClearedPreview() = ScenarioSample(GuidanceScenario.Cleared(), 0)

@Preview(name = "3. Resuming", widthDp = 928, heightDp = 1270, showBackground = true)
@Composable
private fun ResumingPreview() = ScenarioSample(GuidanceScenario.Cleared(resumeProgress = 0.32f), 0)

@Preview(name = "4. Assistance required", widthDp = 928, heightDp = 1270, showBackground = true)
@Composable
private fun NeedsHelpPreview() = ScenarioSample(GuidanceScenario.NeedsHelp, 0)

@Preview(name = "5. Guidance ended", widthDp = 928, heightDp = 1270, showBackground = true)
@Composable
private fun EndedPreview() = ScenarioSample(GuidanceScenario.Ended, 0)

@Composable
private fun ScenarioSample(scenario: GuidanceScenario, visitedCount: Int) {
    Ooredoo_Robot_AppTheme {
        GuidanceScenarioContent(
            scenario = scenario,
            stops = listOf("sovereign_ai", "quantum_safe", "gpu_bar", "qatar_industries")
                .mapNotNull(BoothCatalog::find),
            visitedCount = visitedCount,
            onPrimaryClick = {},
            onSecondaryClick = {}
        )
    }
}
