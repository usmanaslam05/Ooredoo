package com.ooredoo_robot_app.domain.remote.web_socket_copy.repository

import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.WebSocketMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface WebSocketRepositoryCopy {

    fun connect()

    fun disconnect()

    fun sendMessage(message: WebSocketMessage): Boolean
    fun sendAudio(audio: WebSocketMessage): Boolean

    fun observeConnectionState(): StateFlow<WebSocketConnectionState>

    fun observeMessages(): Flow<WebSocketMessage>
}
