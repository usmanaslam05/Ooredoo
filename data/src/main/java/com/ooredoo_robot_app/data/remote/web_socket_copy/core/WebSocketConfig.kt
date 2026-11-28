package com.ooredoo_robot_app.data.remote.web_socket_copy.core

data class WebSocketConfig(
    val url: String,
    val connectTimeoutSeconds: Long = 30,
    val readTimeoutSeconds: Long = 30,
    val writeTimeoutSeconds: Long = 30,
    val pingIntervalSeconds: Long = 30,
    val reconnectEnabled: Boolean = true,
    val reconnectIntervalSeconds: Long = 5,
    val maxReconnectAttempts: Int = 5
)
