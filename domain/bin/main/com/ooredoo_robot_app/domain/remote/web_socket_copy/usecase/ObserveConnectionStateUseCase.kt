package com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase

import com.ooredoo_robot_app.domain.remote.web_socket_copy.WebSocketConnectionState
import com.ooredoo_robot_app.domain.remote.web_socket_copy.repository.WebSocketRepositoryCopy
import com.ooredoo_robot_app.domain.utils.Result
import com.ooredoo_robot_app.domain.utils.UseCaseLogger
import kotlinx.coroutines.flow.StateFlow

class ObserveConnectionStateUseCase(
    private val repository: WebSocketRepositoryCopy,
    logger: UseCaseLogger
) : BaseUseCase<ObserveConnectionStateUseCase.Params, StateFlow<WebSocketConnectionState>>(logger) {

    override suspend fun execute(params: Params): Result<StateFlow<WebSocketConnectionState>> =
        Result.Success(repository.observeConnectionState())

    data class Params(val unused: Unit = Unit)
}
