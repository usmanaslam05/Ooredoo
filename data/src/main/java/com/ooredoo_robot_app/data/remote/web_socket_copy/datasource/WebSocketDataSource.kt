package com.ooredoo_robot_app.data.remote.web_socket_copy.datasource

import com.ooredoo_robot_app.data.remote.web_socket_copy.core.WebSocketEvent
import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface WebSocketDataSource {

    fun connect()

    fun disconnect()

    fun sendMessage(message: String): Boolean

    fun observeConnectionState(): StateFlow<WebSocketConnectionState>

    fun observeEvents(): Flow<WebSocketEvent>
}
