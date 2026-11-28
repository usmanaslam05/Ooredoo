package com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase

import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.WebSocketMessage
import com.ooredoo_robot_app.domain.remote.web_socket_copy.repository.WebSocketRepositoryCopy
import com.ooredoo_robot_app.domain.utils.Result
import com.ooredoo_robot_app.domain.utils.UseCaseLogger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter

class ObserveMessagesUseCase(
    private val repository: WebSocketRepositoryCopy,
    logger: UseCaseLogger
) : BaseUseCase<ObserveMessagesUseCase.Params, Flow<WebSocketMessage>>(logger) {

    override suspend fun execute(params: Params): Result<Flow<WebSocketMessage>> {
        val messages = repository.observeMessages()
        val filtered = params.event?.let { event ->
            messages.filter { it.event == event }
        } ?: messages
        return Result.Success(filtered)
    }

    /** @property event When set, only messages with this event name are emitted. */
    data class Params(val event: String? = null)
}
