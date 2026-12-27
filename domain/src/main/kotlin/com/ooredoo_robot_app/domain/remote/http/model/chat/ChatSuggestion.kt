package com.ooredoo_robot_app.domain.remote.http.model.chat

/** A follow-up the visitor can tap (ui.suggestions); only [id] is sent back to the server. */
data class ChatSuggestion(
    val id: String,
    val type: String,
    val text: String
)
