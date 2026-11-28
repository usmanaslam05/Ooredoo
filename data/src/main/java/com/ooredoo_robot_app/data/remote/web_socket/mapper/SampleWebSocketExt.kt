package com.ooredoo_robot_app.data.remote.web_socket.mapper

import com.ooredoo_robot_app.data.remote.web_socket.dto.WebSocketMessageData
import com.ooredoo_robot_app.domain.remote.web_socket.WebSocketConnectionStatus
import com.ooredoo_robot_app.domain.remote.web_socket.model.WebSocketModel

fun WebSocketMessageData.toDomain() = WebSocketModel(
    action = WebSocketConnectionStatus.fromStatusToConnectionStatus(action),
    message = message,
    response = response,
    timestamp = timestamp
)