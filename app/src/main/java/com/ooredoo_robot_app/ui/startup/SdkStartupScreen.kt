package com.ooredoo_robot_app.ui.startup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme

/** Shown while the Robot SDK starts. */
@Composable
fun SdkStartupScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.xl, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(R.drawable.ooredoo_logo),
            contentDescription = stringResource(R.string.header_ooredoo_logo_description),
            tint = OoredooTheme.colors.primary
        )
        CircularProgressIndicator(color = OoredooTheme.colors.primary)
        Text(
            text = stringResource(R.string.sdk_starting),
            style = MaterialTheme.typography.titleLarge,
            color = OoredooTheme.colors.onBackground
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SdkStartupScreenPreview() {
    Ooredoo_Robot_AppTheme {
        SdkStartupScreen()
    }
}
