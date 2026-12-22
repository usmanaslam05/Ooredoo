package com.ooredoo_robot_app.navigation

import com.ooredoo_robot_app.R
import androidx.activity.ComponentActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.ooredoo_robot_app.ui.VoiceCommandViewModel
import android.widget.Toast
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.domain.remote.http.model.feedback.Feedback
import com.ooredoo_robot_app.ui.feedback.FeedbackViewModel
import com.ooredoo_robot_app.ui.components.EndSessionContent
import com.ooredoo_robot_app.ui.components.OoredooDialog
import com.ooredoo_robot_app.ui.components.OoredooTimer
import com.ooredoo_robot_app.ui.components.SessionRatingContent
import com.ooredoo_robot_app.ui.components.ThanksForVisiting
import com.ooredoo_robot_app.ui.components.ThanksForVisitingContent
import com.ooredoo_robot_app.utils.OoredooAppConstants
import kotlin.math.ceil

/** Steps of "End conversation": confirm -> rating -> thanks (then the app goes back to the idle screen). */
enum class SessionEndStep { None, Confirm, Rating, Thanks, Voice_Thanks, Silence }

private const val ThanksSeconds = 3

/** Seconds the "Still there?" timer counts down before the session ends on its own. */
private const val SilenceSeconds = 10

/**
 * Shows the end-of-session dialogs on top of the current screen.
 * [step] is controlled by the caller: set it to [SessionEndStep.Confirm] from any "End conversation" button.
 * [onFinished] is called when the thanks screen has counted down, so the caller can return to the idle screen.
 */
@Composable
fun SessionEndFlow(
    step: SessionEndStep,
    onStepChange: (SessionEndStep) -> Unit,
    onFinished: () -> Unit,
    feedbackViewModel: FeedbackViewModel = hiltViewModel(),
    voiceCommandViewModel: VoiceCommandViewModel =
        hiltViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)
){
    var isFeedBackSubmitted by remember { mutableStateOf(false) }
    when (step) {
        SessionEndStep.None -> Unit

        SessionEndStep.Confirm -> OoredooDialog(onDismissRequest = { onStepChange(SessionEndStep.None) }) {
            EndSessionContent(
                onKeepChattingClick = {
                    voiceCommandViewModel.sendButton("keep_chatting")
                    onStepChange(SessionEndStep.None)
                },
                onEndSessionClick = {
                    // tell the agent first, then stop listening (otherwise a detected voice would reopen the socket)
                    voiceCommandViewModel.sendButton("end_chat")
                    voiceCommandViewModel.stopMicrophone()
                    voiceCommandViewModel.disconnectWebSocket { status, msg ->
                        if(status == OoredooAppConstants.STATUS_OK){
                            onStepChange(SessionEndStep.Rating)
                        }
                    }
                }
            )
        }

        /* Server sent SILENCE_DETECTED: Continue keeps the session, Exit chat (or the timer ending) closes it */
        SessionEndStep.Silence -> {
            val progress = remember { Animatable(1f) }
            val exitChat = {
                // stop listening first, then close the socket, then say thanks (even if the close fails)
                voiceCommandViewModel.sendButton("end_chat")
                voiceCommandViewModel.stopMicrophone()
                voiceCommandViewModel.disconnectWebSocket { _, _ -> }
                onStepChange(SessionEndStep.Voice_Thanks)
            }
            LaunchedEffect(Unit) {
                progress.animateTo(0f, tween(SilenceSeconds * 1000, easing = LinearEasing))
                exitChat()
            }

            OoredooTimer(
                secondsLeft = ceil(SilenceSeconds * progress.value).toInt().coerceAtLeast(1),
                progress = progress.value,
                onStillHereClick = {
                    voiceCommandViewModel.sendButton("continue")
                    onStepChange(SessionEndStep.None)
                },
                onEndSessionClick = exitChat
            )
//            OoredooDialog(onDismissRequest = { onStepChange(SessionEndStep.None) }) {
//
//            }
        }

        SessionEndStep.Rating -> {
            var rating by remember { mutableStateOf<Int?>(null) }
            var comment by remember { mutableStateOf("") }
            val feedBackState by feedbackViewModel.uiState.collectAsStateWithLifecycle()
            val context = LocalContext.current
            OoredooDialog(onDismissRequest = { onStepChange(SessionEndStep.Thanks) }) {
                SessionRatingContent(
                    isLoading = feedBackState == BaseUiState.Loading,
                    selectedRating = rating,
                    comment = comment,
                    onRatingSelected = { rating = it },
                    onCommentChange = { comment = it },
                    onSkipClick = {
                        isFeedBackSubmitted = false
                        onStepChange(SessionEndStep.Thanks)
                    },
                    onSubmitClick = {
                        // rating is the smiley position (0..4), the API gets 1..5
                        feedbackViewModel.submitFeedback(
                            Feedback(
                                transcript = voiceCommandViewModel.lastTranscript,
                                rating = (rating ?: -1) + 1,
                                feedBack = comment,
                                isFeedBack = comment.isNotEmpty(),
                                robotId = ""
                            )
                        ) { isSubmitted ->
                            if (isSubmitted) {
                                isFeedBackSubmitted = true
                                onStepChange(SessionEndStep.Thanks)
                            } else {
                                Toast.makeText(
                                    context, context.getString(R.string.feedback_not_submitted), Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                )
            }
        }

        SessionEndStep.Thanks -> {
            val progress = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                progress.animateTo(1f, tween(ThanksSeconds * 1000, easing = LinearEasing))
                onFinished()
            }
            // full screen, swallows touches so nothing behind it can be tapped
//            Box(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
//            ) {
//                ThanksForVisiting(
//                    progress = progress.value,
//                    secondsLeft = ceil(ThanksSeconds * (1f - progress.value)).toInt().coerceAtLeast(1)
//                )
//            }

            OoredooDialog {
                ThanksForVisitingContent(
                    progress = progress.value,
                    secondsLeft = ceil(ThanksSeconds * (1f - progress.value)).toInt().coerceAtLeast(1),
                    isFeedbackSubmitted = isFeedBackSubmitted
                )
            }
        }

        SessionEndStep.Voice_Thanks -> {
            val progress = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                progress.animateTo(1f, tween(ThanksSeconds * 1000, easing = LinearEasing))
                onFinished()
            }
            ThanksForVisiting(
                progress = progress.value,
                secondsLeft = ceil(ThanksSeconds * (1f - progress.value)).toInt().coerceAtLeast(1)
            )
        }
    }
}
