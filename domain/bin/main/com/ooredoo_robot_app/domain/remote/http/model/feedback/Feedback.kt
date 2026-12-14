package com.ooredoo_robot_app.domain.remote.http.model.feedback

/** What the visitor gives at the end of a session. */
data class Feedback(
    /** The whole conversation, one line per message. */
    val transcript: String,
    /** 1 (very bad) to 5 (great). */
    val rating: Int,
    val comments: String
)
