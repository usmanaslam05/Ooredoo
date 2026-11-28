package com.ooredoo_robot_app.data.remote.web_socket_copy.core

sealed interface WebSocketEvent {

    data object Connected : WebSocketEvent

    data class Disconnected(
        val code: Int,
        val reason: String
    ) : WebSocketEvent

    data class MessageReceived(
        val message: String
    ) : WebSocketEvent

    data class Error(
        val throwable: Throwable
    ) : WebSocketEvent

    data class MessageSent(
        val message: String
    ) : WebSocketEvent

    data class Reconnecting(
        val attempt: Int
    ) : WebSocketEvent
}
