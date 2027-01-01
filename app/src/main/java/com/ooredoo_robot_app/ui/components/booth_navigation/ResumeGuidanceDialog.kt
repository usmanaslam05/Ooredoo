package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.ResponsiveScale
import com.ooredoo_robot_app.core.design_system.theme.RoundShape

/** "Resume guidance?" shown when the visitor comes back to the booth screen with a tour in progress. */
@Composable
fun ResumeGuidanceDialog(onContinue: () -> Unit, onStartNewTour: () -> Unit) {
    // tapping outside keeps the tour, nothing is lost by accident
    Dialog(onDismissRequest = onContinue, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        // a Dialog is a new window with the real density, scale it again like OoredooDialog does
        ResponsiveScale {
            ResumeGuidanceContent(onContinue, onStartNewTour, Modifier.padding(horizontal = 76.dp))
        }
    }
}

@Composable
private fun ResumeGuidanceContent(
    onContinue: () -> Unit,
    onStartNewTour: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = OoredooTheme.colors
    val spacing = OoredooTheme.spacing

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(OoredooTheme.radius.lg))
            .background(colors.card)
            .padding(spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.lg)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(96.dp)
                .background(BrandRedTint, RoundShape)
        ) {
            Icon(
                painterResource(R.drawable.ic_booth_resume),
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(OoredooTheme.sizes.iconMd)
            )
        }
        Text(
            text = stringResource(R.string.booth_resume_title),
            style = MaterialTheme.typography.displaySmall,
            color = colors.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.booth_resume_message),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onBackgroundMuted,
            textAlign = TextAlign.Center
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.md)
        ) {
            BoothButton(stringResource(R.string.booth_start_new_tour), onStartNewTour, Modifier.weight(1f), outlined = true)
            BoothButton(stringResource(R.string.booth_yes_continue), onContinue, Modifier.weight(1f))
        }
    }
}

@Preview(name = "Resume guidance", widthDp = 928, showBackground = true)
@Composable
private fun ResumeGuidancePreview() {
    Ooredoo_Robot_AppTheme {
        ResumeGuidanceContent(onContinue = {}, onStartNewTour = {})
    }
}
