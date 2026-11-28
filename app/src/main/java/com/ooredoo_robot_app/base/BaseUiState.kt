package com.ooredoo_robot_app.base

sealed class BaseUiState {
    object Idle: BaseUiState()
    object Loading: BaseUiState()
    class Success<T>(val status: Int, val msg: String, val response: T): BaseUiState()
    class Error<T>(val status: Int, val msg: String, val response: T): BaseUiState()
}