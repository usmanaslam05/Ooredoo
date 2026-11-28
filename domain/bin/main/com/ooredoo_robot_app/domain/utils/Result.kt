package com.ooredoo_robot_app.domain.utils

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val error: Errors) : Result<Nothing>()
}