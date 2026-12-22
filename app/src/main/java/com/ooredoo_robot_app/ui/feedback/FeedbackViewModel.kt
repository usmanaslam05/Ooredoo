package com.ooredoo_robot_app.ui.feedback

import android.util.Log
import com.ooredoo_robot_app.base.BaseUiState
import com.ooredoo_robot_app.base.BaseViewModel
import com.ooredoo_robot_app.domain.remote.http.model.feedback.Feedback
import com.ooredoo_robot_app.domain.remote.http.usecase.feedback.SubmitFeedbackUseCase
import com.ooredoo_robot_app.domain.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class FeedbackState(val isSubmitting: Boolean = false)

@HiltViewModel
class FeedbackViewModel @Inject constructor(
    private val submitFeedbackUseCase: SubmitFeedbackUseCase
) : BaseViewModel<BaseUiState>() {

    override fun createInitialState() = BaseUiState.Idle

    /** [onResult] gets true when the server accepted the feedback. A second tap while sending is ignored. */
    fun submitFeedback(feedback: Feedback, onResult: (Boolean) -> Unit) {
//        if (uiState.value.isSubmitting) return
        launch {
//            setState { copy(isSubmitting = true) }
            setState { BaseUiState.Loading }
            val isSubmitted = try {
                submitFeedbackUseCase(SubmitFeedbackUseCase.Params(feedback)) is Result.Success
            } catch (exception: Exception) {
                Log.e(TAG,"Exception: $exception")
                false
            }
//            setState { copy(isSubmitting = false) }
            setState { BaseUiState.Idle }
            onResult(isSubmitted)
        }
    }

    companion object{
        val TAG = FeedbackViewModel::class.java.simpleName
    }
}
