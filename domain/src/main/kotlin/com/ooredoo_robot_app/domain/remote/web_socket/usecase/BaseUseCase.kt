package com.ooredoo_robot_app.domain.remote.web_socket.usecase

interface BaseUseCase<in Params, out T> {
    suspend operator fun invoke(params: Params): T
}