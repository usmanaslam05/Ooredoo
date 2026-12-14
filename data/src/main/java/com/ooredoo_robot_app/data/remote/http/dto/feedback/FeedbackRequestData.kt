package com.ooredoo_robot_app.data.remote.http.dto.feedback

import com.google.gson.annotations.SerializedName

/** Body of POST /api/feedback. */
// FIXME: the payload is tentative, only transcript, rating and comments are confirmed (check the field names)
data class FeedbackRequestData(
    @SerializedName("transcript") val transcript: String,
    @SerializedName("rating") val rating: Int,
    @SerializedName("comments") val comments: String
)
