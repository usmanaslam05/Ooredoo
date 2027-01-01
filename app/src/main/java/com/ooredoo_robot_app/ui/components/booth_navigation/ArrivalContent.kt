package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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

/**
 * Middle of the screen when oBot reaches stop [stopIndex] (0 based) of [stops].
 * On the last stop the "Up next" bar becomes "Finish tour".
 */
@Composable
fun ArrivalContent(
    stops: List<BoothDestination>,
    stopIndex: Int,
    onDetailsClick: () -> Unit,
    onPlayClick: () -> Unit,
    onCancelClick: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier,
    answersTopic: String? = null,
    onAnswersClick: () -> Unit = {},
    onFinishClick: () -> Unit = {}
) {
    val colors = OoredooTheme.colors
    val stop = stops[stopIndex]
    val next = stops.getOrNull(stopIndex + 1)

    ConstraintLayout(modifier = modifier.fillMaxWidth()) {
        val (pill, title, details, video, explore, upNext, answers) = createRefs()

        BoothStatusPill(
            text = stringResource(R.string.booth_arrival_status, stopIndex + 1, stops.size),
            tone = BoothTone.Success,
            showCheck = true,
            modifier = Modifier.constrainAs(pill) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
            }
        )
        BoothHeadline(
            text = stringResource(R.string.booth_arrival_welcome, stringResource(stop.nameRes)),
            modifier = Modifier.constrainAs(title) {
                top.linkTo(pill.bottom, margin = 16.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        )
        Row(
            modifier = Modifier
                .clickable(onClick = onDetailsClick)
                .padding(vertical = 16.dp)
                .constrainAs(details) {
                    top.linkTo(title.bottom)
                    start.linkTo(parent.start)
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md)
        ) {
            Text(
                stringResource(R.string.booth_arrival_view_details),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.primary
            )
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = colors.primary, modifier = Modifier.size(28.dp))
        }
        BoothVideoCard(
            onPlayClick = onPlayClick,
            modifier = Modifier.constrainAs(video) { top.linkTo(details.bottom) }
        )
        ExploreHighlights(
            highlights = highlightsFor(stop.id),
            modifier = Modifier.constrainAs(explore) { top.linkTo(video.bottom, margin = 32.dp) }
        )
        if (next != null) {
            UpNextBar(
                name = stringResource(next.nameRes),
                stopNumber = stopIndex + 2,
                stopCount = stops.size,
                onCancelClick = onCancelClick,
                onSkipClick = onSkipClick,
                modifier = Modifier.constrainAs(upNext) { top.linkTo(explore.bottom, margin = 26.dp) }
            )
        } else {
            FinalStopBar(
                stopCount = stops.size,
                onFinishClick = onFinishClick,
                modifier = Modifier.constrainAs(upNext) { top.linkTo(explore.bottom, margin = 26.dp) }
            )
        }
        if (answersTopic != null) {
            AnswersReadyBar(
                topic = answersTopic,
                count = 1,
                onClick = onAnswersClick,
                modifier = Modifier.constrainAs(answers) {
                    top.linkTo(upNext.bottom, margin = 26.dp)
                }
            )
        }
    }
}

@Preview(name = "1. Arrived at first stop", widthDp = 928, heightDp = 1290, showBackground = true)
@Composable
private fun ArrivalFirstPreview() = ArrivalSample(stopIndex = 0)

@Preview(name = "2. Arrived, answer waiting", widthDp = 928, heightDp = 1290, showBackground = true)
@Composable
private fun ArrivalAnswerPreview() = ArrivalSample(stopIndex = 1, topic = "5G")

@Preview(name = "3. Arrived at last stop", widthDp = 928, heightDp = 1290, showBackground = true)
@Composable
private fun ArrivalLastPreview() = ArrivalSample(stopIndex = 3)

@Composable
private fun ArrivalSample(stopIndex: Int, topic: String? = null) {
    Ooredoo_Robot_AppTheme {
        ArrivalContent(
            stops = listOf("sovereign_ai", "quantum_safe", "gpu_bar", "qatar_industries")
                .mapNotNull(BoothCatalog::find),
            stopIndex = stopIndex,
            onDetailsClick = {},
            onPlayClick = {},
            onCancelClick = {},
            onSkipClick = {},
            answersTopic = topic
        )
    }
}
