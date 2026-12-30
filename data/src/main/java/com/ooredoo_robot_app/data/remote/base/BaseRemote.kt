package com.ooredoo_robot_app.data.remote.base

import com.ooredoo_robot_app.data.BuildConfig
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.logging.AppLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import retrofit2.Response
import java.io.IOException
import com.ooredoo_robot_app.domain.utils.Result
import okhttp3.WebSocketListener

abstract class BaseRemote {
    protected suspend fun <T> getResult(
        call: suspend () -> Response<T>
    ): Result<T> {
        var currentAttempt = 0L

        while (true) {
            try {
                val response = call()

                if (response.isSuccessful) {
                    val body = response.body()
                    return if (body != null) {
                        Result.Success(body)
                    } else {
                        Result.Error(Errors.RemoteError(
                            code = response.code(),
                            msg = response.message(),
                            cause = Throwable(message = response.message())
                        ))
                    }
                } else {
                    return Result.Error(Errors.RemoteError(response.code(),response.message(), null))
                }

            } catch (e: IOException) {
                if (++currentAttempt <= MAX_RETRIES) {
                    delay(getBackoffDelay(currentAttempt))
                } else {
                    return Result.Error(Errors.RemoteError(code = -1, msg = "${e.message}", cause = e.cause))
                }
            } catch (e: Exception) {
                // The call itself went through: this is mostly a response that does not match the model
                if (BuildConfig.DEBUG && e !is CancellationException) {
                    AppLog.e("Api", "FAILED to read the response: ${e.javaClass.simpleName}: ${e.message}")
                }
                return Result.Error(Errors.RemoteError(code = -1, msg = "${e.message}", cause = e.cause))
            }
        }
    }

}