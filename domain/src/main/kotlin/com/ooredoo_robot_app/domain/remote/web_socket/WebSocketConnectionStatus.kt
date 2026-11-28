package com.ooredoo_robot_app.domain.remote.web_socket

enum class WebSocketConnectionStatus(val status: Int) {
    CONNECTING(1),
    RECONNECTING(2),
    CONNECTED(3),
    DISCONNECTED(4),
    DISCONNECTING(5),
    FAILED(6),
    UNKNOWN(-1);

    companion object{
        fun fromStatusToConnectionStatus(status: Int): WebSocketConnectionStatus{
            return entries.find { it.status == status } ?: UNKNOWN
        }
    }
}