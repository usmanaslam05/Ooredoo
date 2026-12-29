package com.ooredoo_robot_app.ui.sdk_demo

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.utils.PreviewDimen

/** Temporary screen to try Robot SDK V3: controls on top, event log below. */
@Composable
fun SdkDemoScreen(viewModel: SdkDemoViewModel = viewModel()) {
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val isListening by viewModel.isListening.collectAsStateWithLifecycle()

    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val levels by viewModel.levels.collectAsStateWithLifecycle()
    val isEmergencyStopped by viewModel.isEmergencyStopped.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val recordingDir = "${context.getExternalFilesDir(null)?.absolutePath}/audio"
    val microphonePermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) viewModel.toggleListening(recordingDir) else viewModel.onMicrophoneDenied()
        }
    val onListenClick = {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) viewModel.toggleListening(recordingDir)
        else microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(OoredooTheme.spacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.lg)
    ) {
        // Upper section: controls, as tall as needed so the emergency stop button is never cut off
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "ROBOTSDK V3", style = MaterialTheme.typography.displayMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.lg)
            ) {
                DemoButton("Rotate left 60°", viewModel::rotateLeft, Modifier.weight(1f))
                DemoButton("Rotate right 60°", viewModel::rotateRight, Modifier.weight(1f))
            }
            DemoButton(
                text = if (isListening) "Stop listening" else "Start listening for \"Hi Obot\"",
                onClick = onListenClick,
                modifier = Modifier.fillMaxWidth()
            )
            DemoButton(
                text = if (isSpeaking) "Speaking…" else "Speak",
                onClick = viewModel::speak,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSpeaking
            )
            SoundBars(levels, Modifier.fillMaxWidth())
            if (isEmergencyStopped) {
                DemoButton(
                    text = "Release emergency stop",
                    onClick = viewModel::releaseEmergencyStop,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        HorizontalDivider()

        // Lower section: logs, always scrolled to the newest
        val listState = rememberLazyListState()
        LaunchedEffect(logs) {
            if (logs.isNotEmpty()) listState.scrollToItem(logs.lastIndex)
        }
        Text(text = "Logs", style = MaterialTheme.typography.headlineMedium)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.xs)
        ) {
            items(logs) { line ->
                Text(text = line, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** One bar per microphone sample, growing from the middle; newest on the right. */
@Composable
private fun SoundBars(levels: List<Float>, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val gap = OoredooTheme.spacing.xxs
    Canvas(modifier = modifier.height(OoredooTheme.sizes.buttonLarge)) {
        val gapPx = gap.toPx()
        val barWidth = (size.width - gapPx * (levels.size - 1)) / levels.size
        levels.forEachIndexed { index, level ->
            val barHeight = (size.height * level).coerceAtLeast(gapPx)
            drawRect(
                color = color,
                topLeft = Offset(index * (barWidth + gapPx), (size.height - barHeight) / 2),
                size = Size(barWidth, barHeight)
            )
        }
    }
}

@Composable
private fun DemoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(OoredooTheme.sizes.buttonLarge)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Preview(
    showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun SdkDemoScreenPreview(){
    SdkDemoScreen()
}
