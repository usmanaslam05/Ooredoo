package com.ooredoo_robot_app.domain.remote.web_socket.usecase

import com.ooredoo_robot_app.domain.remote.web_socket.WebSocketConnectionStatus
import com.ooredoo_robot_app.domain.remote.web_socket.model.WebSocketModel
import com.ooredoo_robot_app.domain.remote.web_socket.repository.WebSocketRepository
import com.ooredoo_robot_app.domain.utils.Result

class ConnectUseCase(
    private val webSocketRepo: WebSocketRepository
): BaseUseCase<ConnectUseCase.Params,Result<WebSocketModel>>{
    override suspend fun invoke(params: Params): Result<WebSocketModel> {
        return webSocketRepo.connect()
    }

    data class Params(
        val code: Int
    )
}