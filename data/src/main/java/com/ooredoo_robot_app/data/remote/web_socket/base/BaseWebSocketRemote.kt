package com.ooredoo_robot_app.data.remote.web_socket.base

import android.util.Log
import com.ooredoo_robot_app.domain.remote.web_socket.WebSocketConnectionStatus
import com.ooredoo_robot_app.domain.remote.web_socket.model.WebSocketModel
import com.ooredoo_robot_app.domain.remote.web_socket.repository.WebSocketRepository
import com.ooredoo_robot_app.domain.utils.Result
import kotlinx.coroutines.CancellationException
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString

abstract class BaseWebSocketRemote : WebSocketListener(), WebSocketRepository {
    final override suspend fun getConnectionStatus(): Result<WebSocketConnectionStatus> =
        logOperation("getConnectionStatus") { performGetConnectionStatus() }

    final override suspend fun connect(): Result<WebSocketModel> =
        logOperation("connect") { performConnect() }

    final override suspend fun sendMessage(message: String): Result<Boolean> =
        logOperation("sendMessage") { performSendMessage(message) }

    final override suspend fun disconnect() =
        logOperation("disconnect") { performDisconnect() }

    protected abstract suspend fun performGetConnectionStatus():
        Result<WebSocketConnectionStatus>

    protected abstract suspend fun performConnect(): Result<WebSocketModel>

    protected abstract suspend fun performSendMessage(message: String): Result<Boolean>

    protected abstract suspend fun performDisconnect()

    final override fun onOpen(webSocket: WebSocket, response: Response) =
        logCallback("onOpen") { handleOpen(webSocket, response) }

    final override fun onMessage(webSocket: WebSocket, text: String) =
        logCallback("onMessage(text)") { handleTextMessage(webSocket, text) }

    final override fun onMessage(webSocket: WebSocket, bytes: ByteString) =
        logCallback("onMessage(binary, ${bytes.size} bytes)") {
            handleBinaryMessage(webSocket, bytes)
        }

    final override fun onClosing(webSocket: WebSocket, code: Int, reason: String) =
        logCallback("onClosing") { handleClosing(webSocket, code, reason) }

    final override fun onClosed(webSocket: WebSocket, code: Int, reason: String) =
        logCallback("onClosed") { handleClosed(webSocket, code, reason) }

    final override fun onFailure(
        webSocket: WebSocket,
        t: Throwable,
        response: Response?
    ) = logCallback("onFailure") { handleFailure(webSocket, t, response) }

    protected open fun handleOpen(webSocket: WebSocket, response: Response) = Unit

    protected open fun handleTextMessage(webSocket: WebSocket, text: String) = Unit

    protected open fun handleBinaryMessage(webSocket: WebSocket, bytes: ByteString) = Unit

    protected open fun handleClosing(webSocket: WebSocket, code: Int, reason: String) = Unit

    protected open fun handleClosed(webSocket: WebSocket, code: Int, reason: String) = Unit

    protected open fun handleFailure(
        webSocket: WebSocket,
        error: Throwable,
        response: Response?
    ) = Unit

    private suspend fun <T> logOperation(name: String, operation: suspend () -> T): T {
        Log.d(TAG, "$name called")
        return try {
            val result = operation()
            when (result) {
                is Result.Success<*> -> Log.d(TAG, "$name succeeded")
                is Result.Error -> {
                    val cause = result.error.cause
                    if (cause == null) {
                        Log.e(TAG, "$name failed: ${result.error.msg}")
                    } else {
                        Log.e(TAG, "$name failed: ${result.error.msg}", cause)
                    }
                }
                else -> Log.d(TAG, "$name completed")
            }
            result
        } catch (cancellation: CancellationException) {
            Log.d(TAG, "$name cancelled")
            throw cancellation
        } catch (exception: Exception) {
            Log.e(TAG, "$name threw an exception", exception)
            throw exception
        }
    }

    private inline fun logCallback(name: String, callback: () -> Unit) {
        Log.d(TAG, "$name callback")
        callback()
    }

    private companion object {
        val TAG: String = BaseWebSocketRemote::class.java.simpleName
    }
}
