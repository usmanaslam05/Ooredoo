package com.ooredoo_robot_app.domain.remote.http.usecase.feedback

import com.ooredoo_robot_app.domain.remote.http.model.feedback.Feedback
import com.ooredoo_robot_app.domain.remote.http.repository.feedback.FeedbackRepository
import com.ooredoo_robot_app.domain.remote.http.usecase.RemoteBaseUseCase
import com.ooredoo_robot_app.domain.utils.Result

class SubmitFeedbackUseCase(
    private val repository: FeedbackRepository
) : RemoteBaseUseCase<SubmitFeedbackUseCase.Params, Result<Unit>> {
    override suspend fun invoke(params: Params): Result<Unit> =
        repository.submitFeedback(params.feedback)

    data class Params(val feedback: Feedback)
}
