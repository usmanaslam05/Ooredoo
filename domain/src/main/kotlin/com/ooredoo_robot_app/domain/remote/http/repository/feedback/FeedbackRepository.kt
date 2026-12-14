package com.ooredoo_robot_app.domain.remote.http.repository.feedback

import com.ooredoo_robot_app.domain.remote.http.model.feedback.Feedback
import com.ooredoo_robot_app.domain.utils.Result

interface FeedbackRepository {
    /** Sends the feedback to the server, success means the server accepted it. */
    suspend fun submitFeedback(feedback: Feedback): Result<Unit>
}
