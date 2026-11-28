package com.ooredoo_robot_app.data.remote.web_socket.repository_impl

import android.util.Log
import com.ooredoo_robot_app.data.BuildConfig
import com.ooredoo_robot_app.domain.remote.web_socket.WebSocketConnectionStatus
import com.ooredoo_robot_app.domain.remote.web_socket.model.WebSocketModel
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result
import com.ooredoo_robot_app.data.remote.web_socket.base.BaseWebSocketRemote
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import java.io.IOException
import kotlin.random.Random
import javax.inject.Inject


class WebSocketRepositoryImpl @Inject constructor(
    private val okHttpClient: OkHttpClient
) : BaseWebSocketRemote() {

    private val TAG = WebSocketRepositoryImpl::class.java.simpleName
    private val _connectionStatus =
        MutableStateFlow(WebSocketConnectionStatus.DISCONNECTED)

    private val stateLock = Any()
    private val retryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var webSocket: WebSocket? = null

    private var pendingConnection: CompletableDeferred<Result<WebSocketModel>>? = null
    private var retryJob: Job? = null
    private var retryAttempt = 0
    private var disconnectRequested = false


    override suspend fun performGetConnectionStatus(): Result<WebSocketConnectionStatus> {
        return Result.Success(_connectionStatus.value)
    }

    override suspend fun performConnect(): Result<WebSocketModel> {
        val (pending, ownsAttempt) = synchronized(stateLock) {
            if (_connectionStatus.value == WebSocketConnectionStatus.CONNECTED) {
                return Result.Success(
                    WebSocketModel(
                        action = WebSocketConnectionStatus.CONNECTED,
                        message = "Already connected",
                        response = "",
                        timestamp = ""
                    )
                )
            }

            val activePending = pendingConnection
            if (activePending != null &&
                _connectionStatus.value in setOf(
                    WebSocketConnectionStatus.CONNECTING,
                    WebSocketConnectionStatus.RECONNECTING
                )
            ) {
                activePending to false
            } else {
                disconnectRequested = false
                retryJob?.cancel()
                retryJob = null
                retryAttempt = 0

                val newPending = CompletableDeferred<Result<WebSocketModel>>()
                pendingConnection = newPending
                _connectionStatus.value = WebSocketConnectionStatus.CONNECTING
                startWebSocketLocked()
                newPending to true
            }
        }

        return try {
            pending.await()
        } catch (cancellation: CancellationException) {
            if (ownsAttempt) cancelPendingConnection(pending)
            throw cancellation
        }
    }

    override suspend fun performSendMessage(message: String): Result<Boolean> {
        val socket = synchronized(stateLock) {
            webSocket?.takeIf {
                _connectionStatus.value == WebSocketConnectionStatus.CONNECTED
            }
        }
            ?: return Result.Error(
                Errors.RemoteError(-1, "WebSocket is not connected", null)
            )

        return if (socket.send(message)) {
            Result.Success(true)
        } else {
            Result.Error(
                Errors.RemoteError(-1, "WebSocket could not queue the message", null)
            )
        }
    }

    override suspend fun performDisconnect() {
        val (socket, pending) = synchronized(stateLock) {
            disconnectRequested = true
            retryJob?.cancel()
            retryJob = null
            _connectionStatus.value = WebSocketConnectionStatus.DISCONNECTED

            val activeSocket = webSocket
            webSocket = null
            val activePending = pendingConnection
            pendingConnection = null
            activeSocket to activePending
        }

        pending?.complete(
            Result.Error(
                Errors.RemoteError(-1, "WebSocket disconnected before connecting", null)
            )
        )
        socket?.close(1000, "Closing")
    }

    override fun handleOpen(webSocket: WebSocket, response: Response) {
        Log.d("$TAG On Open", "Web Socket: $webSocket Response: $response")

        synchronized(stateLock) {
            if (this.webSocket !== webSocket || disconnectRequested) return

            retryJob?.cancel()
            retryJob = null
            retryAttempt = 0
            _connectionStatus.value = WebSocketConnectionStatus.CONNECTED
            pendingConnection?.complete(
                Result.Success(
                    WebSocketModel(
                        action = WebSocketConnectionStatus.CONNECTED,
                        message = "Connected",
                        response = response.message,
                        timestamp = ""
                    )
                )
            )
            pendingConnection = null
        }
    }

    override fun handleTextMessage(webSocket: WebSocket, text: String) {
        Log.d("On Message", text)


    }

    override fun handleFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        Log.d("On Failure", "Web Socket: $webSocket Response: $response Exception: $t")

        handleConnectionFailure(webSocket, t, response)
    }

    override fun handleClosed(webSocket: WebSocket, code: Int, reason: String) {
        if (code != NORMAL_CLOSE_CODE) {
            handleConnectionFailure(
                webSocket,
                IOException("WebSocket closed unexpectedly ($code): $reason"),
                null
            )
            return
        }

        synchronized(stateLock) {
            if (this.webSocket !== webSocket) return

            this.webSocket = null
            _connectionStatus.value = WebSocketConnectionStatus.DISCONNECTED
            if (!disconnectRequested) {
                completePendingFailureLocked(
                    code,
                    reason.ifBlank { "WebSocket closed before connecting" },
                    null
                )
            }
        }
    }

    private fun startWebSocketLocked() {
        try {
            val request = Request.Builder()
                .url(BuildConfig.OOREDOO_WEB_SOCKET_URL)
                .build()
            webSocket = okHttpClient.newWebSocket(request, this)
            Log.d(TAG, "WebSocket connection attempt started")
        } catch (e: IllegalArgumentException) {
            webSocket = null
            _connectionStatus.value = WebSocketConnectionStatus.FAILED
            completePendingFailureLocked(-1, e.message ?: "Invalid WebSocket URL", e)
        }
    }

    private fun handleConnectionFailure(
        failedSocket: WebSocket,
        error: Throwable,
        response: Response?
    ) {
        synchronized(stateLock) {
            if (webSocket !== failedSocket) return

            webSocket = null
            if (disconnectRequested) {
                _connectionStatus.value = WebSocketConnectionStatus.DISCONNECTED
                completePendingFailureLocked(
                    response?.code ?: -1,
                    error.message ?: "WebSocket connection failed",
                    error
                )
                return
            }

            if (isRetryable(error, response) && retryAttempt < MAX_RETRIES) {
                retryAttempt++
                _connectionStatus.value = WebSocketConnectionStatus.RECONNECTING
                val delayMillis = retryDelayMillis(retryAttempt)
                Log.d(TAG, "Scheduling WebSocket retry $retryAttempt/$MAX_RETRIES in ${delayMillis}ms")
                retryJob = retryScope.launch {
                    delay(delayMillis)
                    synchronized(stateLock) {
                        retryJob = null
                        if (disconnectRequested ||
                            _connectionStatus.value != WebSocketConnectionStatus.RECONNECTING
                        ) {
                            return@synchronized
                        }
                        _connectionStatus.value = WebSocketConnectionStatus.CONNECTING
                        startWebSocketLocked()
                    }
                }
                return
            }

            _connectionStatus.value = WebSocketConnectionStatus.FAILED
            completePendingFailureLocked(
                response?.code ?: -1,
                error.message ?: "WebSocket connection failed",
                error
            )
        }
    }

    private fun cancelPendingConnection(pending: CompletableDeferred<Result<WebSocketModel>>) {
        val socket = synchronized(stateLock) {
            if (pendingConnection !== pending) return

            disconnectRequested = true
            retryJob?.cancel()
            retryJob = null
            pendingConnection = null
            _connectionStatus.value = WebSocketConnectionStatus.DISCONNECTED
            webSocket.also { webSocket = null }
        }
        socket?.cancel()
    }

    private fun completePendingFailureLocked(code: Int, message: String, cause: Throwable?) {
        pendingConnection?.complete(
            Result.Error(Errors.RemoteError(code, message, cause))
        )
        pendingConnection = null
    }

    private fun isRetryable(error: Throwable, response: Response?): Boolean {
        val statusCode = response?.code
        return if (statusCode != null) {
            statusCode == 408 ||
                statusCode == 425 ||
                statusCode == 429 ||
                statusCode in 500..599
        } else {
            error is IOException
        }
    }

    private fun retryDelayMillis(retryNumber: Int): Long {
        val exponentialDelay = (INITIAL_RETRY_DELAY_MS * (1L shl (retryNumber - 1)))
            .coerceAtMost(MAX_RETRY_DELAY_MS)
        val jitter = exponentialDelay / 5
        return (exponentialDelay - jitter + Random.nextLong(0, jitter * 2 + 1))
            .coerceAtMost(MAX_RETRY_DELAY_MS)
    }

    private companion object {
        const val MAX_RETRIES = 3
        const val INITIAL_RETRY_DELAY_MS = 1_000L
        const val MAX_RETRY_DELAY_MS = 8_000L
        const val NORMAL_CLOSE_CODE = 1000
    }
}








