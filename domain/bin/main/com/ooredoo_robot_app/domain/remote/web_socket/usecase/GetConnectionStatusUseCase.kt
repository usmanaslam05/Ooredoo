package com.ooredoo_robot_app.domain.remote.web_socket.usecase

import com.ooredoo_robot_app.domain.remote.web_socket.WebSocketConnectionStatus
import com.ooredoo_robot_app.domain.remote.web_socket.repository.WebSocketRepository
import com.ooredoo_robot_app.domain.utils.Result

class GetConnectionStatusUseCase(
    private val webSocketRepo: WebSocketRepository
): BaseUseCase<GetConnectionStatusUseCase.Params,Result<WebSocketConnectionStatus>>{
    override suspend fun invoke(params: Params): Result<WebSocketConnectionStatus> {
        return webSocketRepo.getConnectionStatus()
    }

    data class Params(
        val code: Int
    )
}