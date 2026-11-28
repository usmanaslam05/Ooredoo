package com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase

import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result
import com.ooredoo_robot_app.domain.utils.UseCaseLogger
import kotlin.coroutines.cancellation.CancellationException

/**
 * Base class for web socket use cases.
 *
 * Subclasses only implement [execute]. [invoke] logs the request and the response and
 * converts any thrown exception into [Result.Error].
 */
abstract class BaseUseCase<in Params, out T>(
    private val logger: UseCaseLogger
) {
    private val tag: String = this::class.simpleName ?: "BaseUseCase"

    protected abstract suspend fun execute(params: Params): Result<T>

    suspend operator fun invoke(params: Params): Result<T> {
        logger.i(tag, "Request: $params")
        return try {
            execute(params).also { result ->
                when (result) {
                    is Result.Success -> logger.i(tag, "Response: $result")
                    is Result.Error -> logger.e(
                        tag,
                        "Response: error - ${result.error.msg}",
                        result.error.cause
                    )
                }
            }
        } catch (cancellation: CancellationException) {
            // Never swallow coroutine cancellation.
            throw cancellation
        } catch (exception: Exception) {
            logger.e(tag, "Execution failed", exception)
            Result.Error(Errors.UnknownError(exception))
        }
    }
}
