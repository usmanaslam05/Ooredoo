package com.ooredoo_robot_app.navigation

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ooredoo_robot_app.core.design_system.theme.ResponsiveScale
import com.ooredoo_robot_app.ui.VoiceCommandViewModel
import com.ooredoo_robot_app.ui.components.ChatFallBack

/**
 * Shows the "outside my circuits" card on top of the current screen when the server sends I_DONT_KNOW.
 * The card draws its own surface (and the sad obot), so it is shown in a plain Dialog.
 */
@Composable
fun ChatFallBackFlow(
    onFindBooth: () -> Unit,
    voiceCommandViewModel: VoiceCommandViewModel =
        hiltViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)
) {
    val question by voiceCommandViewModel.fallbackQuestion.collectAsStateWithLifecycle()
    val isRepeatedSpeech by voiceCommandViewModel.isRepeatedSpeech.collectAsStateWithLifecycle()
    val dismiss = voiceCommandViewModel::dismissFallback

    question?.let {
        Dialog(
            onDismissRequest = dismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            // a Dialog is a new window with the real density, so scale it like OoredooDialog does
            ResponsiveScale {
                ChatFallBack(
                    question = it,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp),
                    onKeepChattingClick = dismiss,
                    onFindBoothClick = {
                        dismiss()
                        onFindBooth()
                    },
                    // FIXME: there is no selfie screen yet, it only closes the card
                    onSelfieClick = dismiss,
                    isRepeatedSpeech = isRepeatedSpeech,
                    // listen again (does nothing when the microphone is still running)
                    onTryAgainClick = {
                        dismiss()
                        voiceCommandViewModel.connectAndStartListening()
                    },
                    // FIXME: no typing screen to open from here, it only closes the card (chat screens have the input)
                    onTypeInsteadClick = dismiss
                )
            }
        }
    }
}
