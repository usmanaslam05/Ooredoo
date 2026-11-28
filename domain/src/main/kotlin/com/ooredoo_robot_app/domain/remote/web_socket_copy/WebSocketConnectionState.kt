package com.ooredoo_robot_app.domain.remote.web_socket_copy

sealed interface WebSocketConnectionState {

    data object Disconnected : WebSocketConnectionState

    data object Connecting : WebSocketConnectionState

    data object Connected : WebSocketConnectionState

    data class Disconnecting(
        val reason: String? = null
    ) : WebSocketConnectionState

    data class Failed(
        val message: String
    ) : WebSocketConnectionState
}