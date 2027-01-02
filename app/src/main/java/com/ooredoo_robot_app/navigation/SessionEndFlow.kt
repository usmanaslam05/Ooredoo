package com.ooredoo_robot_app.navigation

import androidx.compose.runtime.compositionLocalOf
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
import androidx.compose.ui.res.stringResource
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
import com.ooredoo_robot_app.ui.components.RatingOption
import com.ooredoo_robot_app.ui.components.defaultRatingOptions
import com.ooredoo_robot_app.ui.components.ThanksForVisiting
import com.ooredoo_robot_app.ui.components.ThanksForVisitingContent
import kotlin.math.ceil

/**
 * Steps of the end of a session, after which the app goes back to the idle screen.
 * Ended by the visitor: Confirm -> Rating -> Thanks (dialog).
 * Ended on "Still there?": Silence -> InactivityRating -> InactivityThanks (full screen).
 */
enum class SessionEndStep {
    None, Confirm, Rating, Thanks, Voice_Thanks, Silence, InactivityRating, InactivityThanks
}

/**
 * True while "Still there?" is on screen. Bottom sheets are windows of their own and can cover
 * the dialog, so screens close their sheets when it appears.
 */
val LocalStillTherePrompt = compositionLocalOf { false }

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
    val feedbackPrompt by voiceCommandViewModel.feedbackPrompt.collectAsStateWithLifecycle()
    val inactivityState by voiceCommandViewModel.inactivityState.collectAsStateWithLifecycle()
    val confirmEndButtons by voiceCommandViewModel.confirmEndButtons.collectAsStateWithLifecycle()
    LaunchedEffect(feedbackPrompt?.sessionId) { isFeedBackSubmitted = false }
    when (step) {
        SessionEndStep.None -> Unit

        SessionEndStep.Confirm -> OoredooDialog(onDismissRequest = {
            voiceCommandViewModel.sendButton("keep_chatting")
            onStepChange(SessionEndStep.None)
        }) {
            EndSessionContent(
                keepChattingText = confirmEndButtons
                    .firstOrNull { it.id == "keep_chatting" }?.label
                    ?: stringResource(R.string.end_session_keep_chatting),
                endSessionText = confirmEndButtons
                    .firstOrNull { it.id == "end_session" }?.label
                    ?: stringResource(R.string.end_session_end),
                onKeepChattingClick = {
                    voiceCommandViewModel.sendButton("keep_chatting")
                    onStepChange(SessionEndStep.None)
                },
                onEndSessionClick = {
                    voiceCommandViewModel.sendButton("end_session")
                }
            )
        }

        /* Server inactivity owns the countdown and ends the session through ui.session. */
        SessionEndStep.Silence -> {
            val progress = remember { Animatable(1f) }
            val seconds = inactivityState?.seconds?.coerceAtLeast(1) ?: SilenceSeconds
            val remoteInactivity = inactivityState != null
            val inactivityStatus = inactivityState?.status
            val exitChat = {
                voiceCommandViewModel.sendButton("end_chat")
                voiceCommandViewModel.stopMicrophone()
                voiceCommandViewModel.disconnectWebSocket { _, _ -> }
                onStepChange(SessionEndStep.InactivityRating)
            }
            val continueButton = inactivityState?.buttons
                ?.firstOrNull { it.id == "continue" || it.id == "keep_chatting" }
            val endButton = inactivityState?.buttons
                ?.firstOrNull { it.id == "end_chat" || it.id == "end_session" }
            val continueButtonId = continueButton?.id ?: "continue"
            val endButtonId = endButton?.id ?: "end_chat"
            LaunchedEffect(remoteInactivity, inactivityStatus, seconds) {
                if (!remoteInactivity) {
                    progress.snapTo(1f)
                    progress.animateTo(0f, tween(seconds * 1000, easing = LinearEasing))
                    exitChat()
                } else {
                    when (inactivityStatus) {
                        "countdown" -> {
                            progress.snapTo(1f)
                            progress.animateTo(0f, tween(seconds * 1000, easing = LinearEasing))
                        }
                        "expired" -> progress.snapTo(0f)
                        else -> progress.snapTo(1f)
                    }
                }
            }

            OoredooTimer(
                secondsLeft = ceil(seconds * progress.value).toInt().coerceAtLeast(1),
                progress = progress.value,
                stillHereLabel = continueButton?.label ?: stringResource(R.string.common_continue),
                endSessionLabel = endButton?.label ?: stringResource(R.string.timer_exit_chat),
                onStillHereClick = {
                    voiceCommandViewModel.sendButton(continueButtonId)
                    onStepChange(SessionEndStep.None)
                },
                onEndSessionClick = {
                    if (remoteInactivity) {
                        // the server ends the session; the rating does not wait for it
                        voiceCommandViewModel.sendButton(endButtonId)
                        voiceCommandViewModel.stopMicrophone()
                        onStepChange(SessionEndStep.InactivityRating)
                    } else exitChat()
                }
            )
//            OoredooDialog(onDismissRequest = { onStepChange(SessionEndStep.None) }) {
//
//            }
        }

        SessionEndStep.Rating, SessionEndStep.InactivityRating -> {
            val thanksStep = if (step == SessionEndStep.InactivityRating) SessionEndStep.InactivityThanks
            else SessionEndStep.Thanks
            LaunchedEffect(Unit) { isFeedBackSubmitted = false }
            var rating by remember { mutableStateOf<Int?>(null) }
            var comment by remember { mutableStateOf("") }
            val feedBackState by feedbackViewModel.uiState.collectAsStateWithLifecycle()
            val context = LocalContext.current
            val smileyIcons = listOf(
                R.drawable.ic_angry,
                R.drawable.ic_sad_1,
                R.drawable.ic_neutral,
                R.drawable.ic_happy,
                R.drawable.ic_very_happy
            )
            val ratings = feedbackPrompt?.options?.takeIf { it.isNotEmpty() }?.mapIndexed { index, option ->
                RatingOption(option.label, smileyIcons[index.coerceAtMost(smileyIcons.lastIndex)])
            } ?: defaultRatingOptions()
            val question = feedbackPrompt?.question?.joinToString("\n")
                ?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.rating_subtitle)
            OoredooDialog(onDismissRequest = { onStepChange(thanksStep) }) {
                SessionRatingContent(
                    isLoading = feedBackState == BaseUiState.Loading,
                    ratings = ratings,
                    subtitle = question,
                    selectedRating = rating,
                    comment = comment,
                    onRatingSelected = { rating = it },
                    onCommentChange = { comment = it },
                    onSkipClick = {
                        isFeedBackSubmitted = false
                        onStepChange(thanksStep)
                    },
                    onSubmitClick = {
                        val serverRating = rating?.let { selected ->
                            feedbackPrompt?.options?.getOrNull(selected)?.value?.toIntOrNull()
                                ?: selected + 1
                        } ?: 0
                        feedbackViewModel.submitFeedback(
                            Feedback(
                                transcript = voiceCommandViewModel.lastTranscript,
                                rating = serverRating,
                                feedBack = comment,
                                isFeedBack = comment.isNotEmpty(),
                                robotId = ""
                            )
                        ) { isSubmitted ->
                            if (isSubmitted) {
                                isFeedBackSubmitted = true
                                onStepChange(thanksStep)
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
                val acknowledgement = feedbackPrompt?.acknowledgement?.joinToString("\n")
                    ?.takeIf { isFeedBackSubmitted && it.isNotBlank() }
                ThanksForVisitingContent(
                    progress = progress.value,
                    secondsLeft = ceil(ThanksSeconds * (1f - progress.value)).toInt().coerceAtLeast(1),
                    isFeedbackSubmitted = isFeedBackSubmitted,
                    message = acknowledgement ?: if (isFeedBackSubmitted) {
                        stringResource(R.string.thanks_message_feedback)
                    } else {
                        stringResource(R.string.thanks_privacy)
                    }
                )
            }
        }

        SessionEndStep.Voice_Thanks, SessionEndStep.InactivityThanks -> {
            val progress = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                progress.animateTo(1f, tween(ThanksSeconds * 1000, easing = LinearEasing))
                onFinished()
            }
            ThanksForVisiting(
                progress = progress.value,
                secondsLeft = ceil(ThanksSeconds * (1f - progress.value)).toInt().coerceAtLeast(1),
                message = feedbackPrompt?.acknowledgement?.joinToString("\n")
                    // after a skipped rating there is no feedback to thank for
                    ?.takeIf { it.isNotBlank() && (step == SessionEndStep.Voice_Thanks || isFeedBackSubmitted) }
                    ?: stringResource(R.string.thanks_message_day)
            )
        }
    }
}
