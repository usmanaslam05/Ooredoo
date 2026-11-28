package com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase

import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import com.ooredoo_robot_app.domain.remote.web_socket_copy.repository.WebSocketRepositoryCopy
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result
import com.ooredoo_robot_app.domain.utils.UseCaseLogger
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Closes the connection and waits until it is closed, then returns the resulting state
 * (normally [WebSocketConnectionState.Disconnected]) so the caller can show it to the user.
 */
class DisconnectUseCase(
    private val repository: WebSocketRepositoryCopy,
    logger: UseCaseLogger
) : BaseUseCase<DisconnectUseCase.Params, WebSocketConnectionState>(logger) {

    override suspend fun execute(params: Params): Result<WebSocketConnectionState> {
        repository.disconnect()
        val state = withTimeoutOrNull(SETTLE_TIMEOUT_MS) {
            repository.observeConnectionState().first { it !is WebSocketConnectionState.Disconnecting }
        } ?: return Result.Error(
            Errors.RemoteError(
                code = -1,
                msg = "Timed out while disconnecting from the web socket.",
                cause = null
            )
        )
        return Result.Success(state)
    }

    data class Params(val reason: String? = null)

    private companion object {
        const val SETTLE_TIMEOUT_MS = 15_000L
    }
}
