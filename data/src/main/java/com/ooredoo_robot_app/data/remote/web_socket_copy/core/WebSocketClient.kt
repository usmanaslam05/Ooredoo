package com.ooredoo_robot_app.data.remote.web_socket_copy.core

import okhttp3.OkHttpClient
import okhttp3.Request

class WebSocketClient(
    okHttpClient: OkHttpClient,
    request: Request
) : BaseWebSocketClient(
    okHttpClient = okHttpClient,
    request = request
) {

    override fun onConnected() {
        // Handle successful connection
    }

    override fun onDisconnected(
        code: Int,
        reason: String
    ) {
        // Handle disconnection
    }

    override fun onError(
        throwable: Throwable
    ) {
        // Handle connection failure
    }
}
