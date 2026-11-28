package com.ooredoo_robot_app.domain.remote.web_socket.usecase

import com.ooredoo_robot_app.domain.remote.web_socket.WebSocketConnectionStatus
import com.ooredoo_robot_app.domain.remote.web_socket.model.WebSocketModel
import com.ooredoo_robot_app.domain.remote.web_socket.repository.WebSocketRepository
import com.ooredoo_robot_app.domain.utils.Result

class SendMessageUseCase(
    private val webSocketRepo: WebSocketRepository
): BaseUseCase<SendMessageUseCase.Params,Result<Boolean>>{
    override suspend fun invoke(params: Params): Result<Boolean> {
        return webSocketRepo.sendMessage(params.msg)
    }

    data class Params(
        val msg: String
    )
}