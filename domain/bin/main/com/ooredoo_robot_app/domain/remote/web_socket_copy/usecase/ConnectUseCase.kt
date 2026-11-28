package com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase

import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import com.ooredoo_robot_app.domain.remote.web_socket_copy.repository.WebSocketRepositoryCopy
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result
import com.ooredoo_robot_app.domain.utils.UseCaseLogger
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Starts a connection and waits until it settles, then returns the resulting state
 * ([WebSocketConnectionState.Connected], [WebSocketConnectionState.Failed], ...) so the
 * caller can show it to the user. If a connection is already open, its state is returned.
 */
class ConnectUseCase(
    private val repository: WebSocketRepositoryCopy,
    logger: UseCaseLogger
) : BaseUseCase<ConnectUseCase.Params, WebSocketConnectionState>(logger) {

    override suspend fun execute(params: Params): Result<WebSocketConnectionState> {
        repository.connect()
        val state = withTimeoutOrNull(SETTLE_TIMEOUT_MS) {
            repository.observeConnectionState().first { it !is WebSocketConnectionState.Connecting }
        } ?: return Result.Error(
            Errors.RemoteError(
                code = -1,
                msg = "Timed out while connecting to the web socket.",
                cause = null
            )
        )
        return Result.Success(state)
    }

    data class Params(val unused: Unit = Unit)

    private companion object {
        const val SETTLE_TIMEOUT_MS = 15_000L
    }
}
