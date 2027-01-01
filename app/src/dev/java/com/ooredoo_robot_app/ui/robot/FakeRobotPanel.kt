package com.ooredoo_robot_app.ui.robot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme

// SDK error codes the agent understands, see tool.result in the socket contract
private const val PATH_BLOCKED = 30030004
private const val LOCALIZATION_LOST = 30030001

/** Developer tool, shown over every screen while the pretend robot is driving. English only. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FakeRobotPanel() {
    val current by FakeRobotNavigator.drive.collectAsStateWithLifecycle()
    val drive = current ?: return

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Surface(
            modifier = Modifier.padding(OoredooTheme.spacing.lg),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = OoredooTheme.spacing.sm
        ) {
            Column(
                modifier = Modifier.padding(OoredooTheme.spacing.lg),
                verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm)
            ) {
                val state = when {
                    drive.isPaused -> "paused"
                    drive.isBlocked -> "blocked"
                    else -> "driving"
                }
                Text("Fake robot $state: ${drive.destination}", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm)) {
                    Button(onClick = { FakeRobotNavigator.finish(DriveResult.Arrived) }) { Text("Arrived") }
                    Button(onClick = { FakeRobotNavigator.setBlocked(!drive.isBlocked) }) {
                        Text(if (drive.isBlocked) "Path clear" else "Blocked")
                    }
                    Button(onClick = { FakeRobotNavigator.finish(DriveResult.Failed(PATH_BLOCKED)) }) { Text("Fail") }
                    Button(onClick = { FakeRobotNavigator.finish(DriveResult.Failed(LOCALIZATION_LOST)) }) {
                        Text("Lost")
                    }
                    Button(onClick = { FakeRobotNavigator.finish(DriveResult.Cancelled) }) { Text("Cancel") }
                }
            }
        }
    }
}
