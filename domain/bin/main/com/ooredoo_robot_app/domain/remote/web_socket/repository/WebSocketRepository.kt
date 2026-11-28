package com.ooredoo_robot_app.domain.remote.web_socket.repository

import com.ooredoo_robot_app.domain.remote.web_socket.WebSocketConnectionStatus
import com.ooredoo_robot_app.domain.remote.web_socket.model.WebSocketModel
import com.ooredoo_robot_app.domain.utils.Result

interface WebSocketRepository {
    suspend fun getConnectionStatus(): Result<WebSocketConnectionStatus>
    suspend fun connect(): Result<WebSocketModel>
    suspend fun sendMessage(message: String): Result<Boolean>
    suspend fun disconnect()
}