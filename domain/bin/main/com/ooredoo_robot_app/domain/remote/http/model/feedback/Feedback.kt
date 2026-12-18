package com.ooredoo_robot_app.domain.remote.http.model.feedback

/** What the visitor gives at the end of a session. */
data class Feedback(
    /** The whole conversation, one line per message. */
    val robotId: String,
    val transcript: String,
    val feedBack: String,
    val rating: Int,
    val isFeedBack: Boolean
)
