package com.ooredoo_robot_app.data.remote.web_socket_copy.core

import android.util.Log
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.receiveAsFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

abstract class BaseWebSocketClient(
    private val okHttpClient: OkHttpClient,
    private val request: Request
) {

    private var webSocket: WebSocket? = null

    private val _incomingMessages = Channel<String>(
        capacity = Channel.BUFFERED
    )

    val incomingMessages = _incomingMessages.receiveAsFlow()

    private val _events = MutableSharedFlow<WebSocketEvent>(extraBufferCapacity = 16)

    /** Lifecycle events: [WebSocketEvent.Connected], [WebSocketEvent.Disconnected] and [WebSocketEvent.Error]. */
    val events = _events.asSharedFlow()

    /** True while a socket exists, from the moment it is opened until it is closed or fails. */
    val isConnected: Boolean
        get() = webSocket != null

    protected abstract fun onConnected()

    protected abstract fun onDisconnected(
        code: Int,
        reason: String
    )

    protected abstract fun onError(
        throwable: Throwable
    )

    fun connect() {
        if (webSocket != null) return

        webSocket = okHttpClient.newWebSocket(
            request,
            createWebSocketListener()
        )
    }

    /**
     * Starts a graceful close. The socket is cleared when OkHttp reports it closed or failed.
     * @return false if there was no socket to close.
     */
    fun disconnect(): Boolean {
        val socket = webSocket ?: return false
        socket.close(
            NORMAL_CLOSURE,
            "Client disconnected"
        )
        return true
    }

    fun sendMessage(message: String): Boolean {
        return webSocket?.send(message) ?: false
    }

    private fun createWebSocketListener() =
        object : WebSocketListener() {

            override fun onOpen(
                webSocket: WebSocket,
                response: Response
            ) {
                Log.i(TAG, "WebSocket opened (HTTP ${response.code})")
                onConnected()
                _events.tryEmit(WebSocketEvent.Connected)
            }

            override fun onMessage(
                webSocket: WebSocket,
                text: String
            ) {
                val result = _incomingMessages.trySend(text)
                if (result.isSuccess) {
                    Log.d(TAG, "WebSocket frame received (${text.length} characters)")
                } else {
                    Log.e(TAG, "Could not queue incoming WebSocket frame", result.exceptionOrNull())
                }
            }

            override fun onClosing(
                webSocket: WebSocket,
                code: Int,
                reason: String
            ) {
                webSocket.close(code, reason)
            }

            override fun onClosed(
                webSocket: WebSocket,
                code: Int,
                reason: String
            ) {
                Log.i(TAG, "WebSocket closed (code=$code, reason=$reason)")
                clearIfCurrent(webSocket)
                onDisconnected(code, reason)
                _events.tryEmit(WebSocketEvent.Disconnected(code, reason))
            }

            override fun onFailure(
                webSocket: WebSocket,
                t: Throwable,
                response: Response?
            ) {
                Log.e(TAG, "WebSocket failure (HTTP ${response?.code ?: "no response"})", t)
                clearIfCurrent(webSocket)
                onError(t)
                _events.tryEmit(WebSocketEvent.Error(t))
            }
        }

    /** Ignores callbacks of an old socket so they cannot clear a newer connection. */
    private fun clearIfCurrent(socket: WebSocket) {
        if (webSocket === socket) webSocket = null
    }

    companion object {
        private const val TAG = "WebSocketClient"
        private const val NORMAL_CLOSURE = 1000
    }
}
