package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.ui.components.OoredooDialog
import com.ooredoo_robot_app.ui.components.OoredooDialogContent
import androidx.compose.ui.tooling.preview.Preview
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme

/** Asked before the full tour replaces the visitor's own route. */
@Composable
fun ReplaceRouteDialog(onReplace: () -> Unit, onKeep: () -> Unit) {
    BoothDialog(
        title = stringResource(R.string.booth_replace_title),
        message = stringResource(R.string.booth_replace_message),
        onDismiss = onKeep
    ) {
        BoothButton(stringResource(R.string.booth_keep_route), onKeep, Modifier.weight(1f), outlined = true)
        BoothButton(stringResource(R.string.booth_replace_route), onReplace, Modifier.weight(1f))
    }
}

/** FIXME: shown until recommendations come from the server (user story 1.6). */
@Composable
fun NoRecommendationDialog(onDismiss: () -> Unit) {
    BoothDialog(
        title = stringResource(R.string.booth_no_recommendation_title),
        message = stringResource(R.string.booth_no_recommendation_message),
        onDismiss = onDismiss
    ) {
        BoothButton(stringResource(R.string.booth_keep_exploring), onDismiss, Modifier.weight(1f))
    }
}

@Composable
private fun BoothDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    buttons: @Composable RowScope.() -> Unit
) {
    OoredooDialog(onDismissRequest = onDismiss) {
        BoothDialogBody(title, message, buttons)
    }
}

/** The card of a dialog without its window, so it can also be previewed. */
@Composable
private fun BoothDialogBody(title: String, message: String, buttons: @Composable RowScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(OoredooTheme.spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.lg)
    ) {
        Text(title, style = MaterialTheme.typography.headlineLarge, color = OoredooTheme.colors.onBackground, textAlign = TextAlign.Center)
        Text(message, style = MaterialTheme.typography.bodyLarge, color = OoredooTheme.colors.onBackgroundMuted, textAlign = TextAlign.Center)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md),
            content = buttons
        )
    }
}

@Preview(name = "Replace route", widthDp = 1080, showBackground = true, backgroundColor = 0xFFB0B0B0)
@Composable
private fun ReplaceRoutePreview() {
    Ooredoo_Robot_AppTheme {
        OoredooDialogContent {
            BoothDialogBody(
                stringResource(R.string.booth_replace_title),
                stringResource(R.string.booth_replace_message)
            ) {
                BoothButton(stringResource(R.string.booth_keep_route), {}, Modifier.weight(1f), outlined = true)
                BoothButton(stringResource(R.string.booth_replace_route), {}, Modifier.weight(1f))
            }
        }
    }
}

@Preview(name = "No recommendation", widthDp = 1080, showBackground = true, backgroundColor = 0xFFB0B0B0)
@Composable
private fun NoRecommendationPreview() {
    Ooredoo_Robot_AppTheme {
        OoredooDialogContent {
            BoothDialogBody(
                stringResource(R.string.booth_no_recommendation_title),
                stringResource(R.string.booth_no_recommendation_message)
            ) {
                BoothButton(stringResource(R.string.booth_keep_exploring), {}, Modifier.weight(1f))
            }
        }
    }
}
