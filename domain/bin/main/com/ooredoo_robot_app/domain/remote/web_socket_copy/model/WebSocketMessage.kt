package com.ooredoo_robot_app.domain.remote.web_socket_copy.model

data class WebSocketMessage(
    val event: String,
    val msg: String? = null,
    val status: String? = null,
    val payload: String? = null,
    val requestId: String? = null,
    val error: String? = null
)