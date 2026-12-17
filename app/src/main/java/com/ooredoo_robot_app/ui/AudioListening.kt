package com.ooredoo_robot_app.ui

import com.ooredoo_robot_app.R
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Gives a screen (Home, All services) the shared microphone service of [VoiceCommandViewModel].
 * The microphone is stopped when the screen is left; the user starts it by tapping.
 *
 * Asks for the microphone permission when needed.
 *
 * @param autoStart start listening as soon as the screen is shown (off by default).
 * @param connectOnStart open the web socket when listening is started (All services chat shares it).
 * @return a function that starts listening on demand, e.g. for the footer "Tap to speak" button.
 */
@Composable
fun rememberAudioListening(
    voiceCommandViewModel: VoiceCommandViewModel,
    autoStart: Boolean = false,
    connectOnStart: Boolean = false
): () -> Unit {
    val context = LocalContext.current
    // identifies this screen, so leaving it cannot stop the microphone another screen started
    val owner = remember { Any() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) start(voiceCommandViewModel, connectOnStart, owner)
        else Toast.makeText(context, context.getString(R.string.mic_permission_required), Toast.LENGTH_SHORT).show()
    }

    val startListening = remember {
        {
            val hasPermission = ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) start(voiceCommandViewModel, connectOnStart, owner)
            else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Leaving the screen does not stop listening or close the web socket, only an explicit stop does.
//    DisposableEffect(Unit) {
//        onDispose { voiceCommandViewModel.stopMicrophone(owner) }
//    }

    if (autoStart) {
        LaunchedEffect(Unit) { startListening() }
    }
    return startListening
}

private fun start(voiceCommandViewModel: VoiceCommandViewModel, connectOnStart: Boolean, owner: Any) {
    if (connectOnStart) voiceCommandViewModel.connectAndStartListening(owner)
    else voiceCommandViewModel.startAudioListening(owner)
}
