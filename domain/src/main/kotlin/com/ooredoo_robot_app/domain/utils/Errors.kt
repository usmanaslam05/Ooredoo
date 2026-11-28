package com.ooredoo_robot_app.domain.utils

sealed class Errors(
    val msg: String,
    val cause: Throwable? = null
) {
    class RemoteError(
        val code: Int,
        msg: String,
        cause: Throwable?
    ): Errors(
        msg = msg,
        cause = cause
    )
    class LocalError(
        msg: String,
        cause: Throwable?
    ): Errors(
        msg = msg,
        cause = cause
    )
    class UnknownError(cause: Throwable?): Errors(
        msg = "Unknown Error",
        cause = cause
    )
}