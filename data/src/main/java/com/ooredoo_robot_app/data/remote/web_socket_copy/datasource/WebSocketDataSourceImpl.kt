package com.ooredoo_robot_app.data.remote.web_socket_copy.datasource

import com.ooredoo_robot_app.data.remote.web_socket_copy.core.WebSocketClient
import com.ooredoo_robot_app.data.remote.web_socket_copy.core.WebSocketEvent
import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WebSocketDataSourceImpl(
    private val webSocketClient: WebSocketClient
) : WebSocketDataSource {

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private val _connectionState =
        MutableStateFlow<WebSocketConnectionState>(
            WebSocketConnectionState.Disconnected
        )

    override fun observeConnectionState() =
        _connectionState.asStateFlow()

    private val _events = MutableSharedFlow<WebSocketEvent>(
        extraBufferCapacity = 64
    )

    override fun observeEvents() = _events.asSharedFlow()

    init {
        observeClientMessages()
        observeClientEvents()
    }

    override fun connect() {
        // Ignore while connecting, connected or closing; callers read the current state.
        when (_connectionState.value) {
            WebSocketConnectionState.Connecting,
            WebSocketConnectionState.Connected,
            is WebSocketConnectionState.Disconnecting -> return
            else -> Unit
        }
        _connectionState.value = WebSocketConnectionState.Connecting
        webSocketClient.connect()
    }

    override fun disconnect() {
        if (!webSocketClient.isConnected) {
            _connectionState.value = WebSocketConnectionState.Disconnected
            return
        }
        // The final Disconnected state is set when the client reports the socket closed.
        _connectionState.value = WebSocketConnectionState.Disconnecting()
        webSocketClient.disconnect()
    }

    override fun sendMessage(message: String): Boolean {
        val sent = webSocketClient.sendMessage(message)

        if (sent) {
            scope.launch {
                _events.emit(
                    WebSocketEvent.MessageSent(message)
                )
            }
        }

        return sent
    }

    private fun observeClientMessages() {
        scope.launch {
            webSocketClient.incomingMessages.collect { message ->
                _events.emit(
                    WebSocketEvent.MessageReceived(message)
                )
            }
        }
    }

    private fun observeClientEvents() {
        scope.launch {
            webSocketClient.events.collect { event ->
                _connectionState.value = when (event) {
                    WebSocketEvent.Connected -> WebSocketConnectionState.Connected
                    is WebSocketEvent.Disconnected -> WebSocketConnectionState.Disconnected
                    is WebSocketEvent.Error ->
                        // A failure while we are closing the socket still means "closed".
                        if (_connectionState.value is WebSocketConnectionState.Disconnecting) {
                            WebSocketConnectionState.Disconnected
                        } else {
                            WebSocketConnectionState.Failed(
                                event.throwable.message ?: "Connection failed"
                            )
                        }
                    else -> _connectionState.value
                }
                _events.emit(event)
            }
        }
    }
}
