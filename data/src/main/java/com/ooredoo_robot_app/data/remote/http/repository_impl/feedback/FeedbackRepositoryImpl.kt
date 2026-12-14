package com.ooredoo_robot_app.data.remote.http.repository_impl.feedback

import com.ooredoo_robot_app.data.remote.base.BaseRemote
import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import com.ooredoo_robot_app.data.remote.http.mapper.feedback.toRequest
import com.ooredoo_robot_app.domain.remote.http.model.feedback.Feedback
import com.ooredoo_robot_app.domain.remote.http.repository.feedback.FeedbackRepository
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result

class FeedbackRepositoryImpl(
    private val feedbackApi: OoredooApi
) : BaseRemote(), FeedbackRepository {

    override suspend fun submitFeedback(feedback: Feedback): Result<Unit> = try {
        when (val result = getResult { feedbackApi.submitFeedback(feedback.toRequest()) }) {
            is Result.Error -> result
            is Result.Success -> {
                val response = result.data
                // the body has its own status: "Success": true, "StatusCode": 200
                if (response.isSuccess) {
                    Result.Success(Unit)
                } else {
                    Result.Error(
                        Errors.RemoteError(
                            code = response.statusCode?.toIntOrNull() ?: -1,
                            msg = response.message.orEmpty(),
                            cause = null
                        )
                    )
                }
            }
        }
    } catch (exception: Exception) {
        Result.Error(Errors.UnknownError(exception))
    }
}
