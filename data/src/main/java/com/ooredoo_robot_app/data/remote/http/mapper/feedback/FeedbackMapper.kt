package com.ooredoo_robot_app.data.remote.http.mapper.feedback

import com.ooredoo_robot_app.data.remote.http.dto.feedback.FeedbackRequestData
import com.ooredoo_robot_app.domain.remote.http.model.feedback.Feedback

fun Feedback.toRequest() = FeedbackRequestData(
    robotId = robotId,
    transcript = transcript,
    feedBack = feedBack,
    rating = rating,
    isFeedBack = isFeedBack,
)
