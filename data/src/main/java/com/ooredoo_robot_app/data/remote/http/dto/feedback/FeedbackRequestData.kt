package com.ooredoo_robot_app.data.remote.http.dto.feedback

import com.google.gson.annotations.SerializedName

/** Body of POST /api/feedback. */
// FIXME: the payload is tentative, only transcript, rating and comments are confirmed (check the field names)
data class FeedbackRequestData(
    @SerializedName("robotId")
    val robotId: String,
    @SerializedName("transcript")
    val transcript: String,
    @SerializedName("feedBack")
    val feedBack: String,
    @SerializedName("rating")
    val rating: Int,
    @SerializedName("isFeedBack")
    val isFeedBack: Boolean
)
