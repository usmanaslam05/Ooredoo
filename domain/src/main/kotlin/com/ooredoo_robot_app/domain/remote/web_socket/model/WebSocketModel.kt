package com.ooredoo_robot_app.domain.remote.web_socket.model

import com.ooredoo_robot_app.domain.remote.web_socket.WebSocketConnectionStatus

data class WebSocketModel(
    val action: WebSocketConnectionStatus,
    val message: String,
    val response: String,
    val timestamp: String
)
