package com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase

import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.WebSocketMessage
import com.ooredoo_robot_app.domain.remote.web_socket_copy.repository.WebSocketRepositoryCopy
import com.ooredoo_robot_app.domain.utils.Result
import com.ooredoo_robot_app.domain.utils.UseCaseLogger

/** Sends a message. The result is true if it was queued for sending, false if the socket is not connected. */
class SendMessageUseCase(
    private val repository: WebSocketRepositoryCopy,
    logger: UseCaseLogger
) : BaseUseCase<SendMessageUseCase.Params, Boolean>(logger) {

    override suspend fun execute(params: Params): Result<Boolean> =
        Result.Success(repository.sendMessage(params.message))

    data class Params(val message: WebSocketMessage)
}
