package com.ooredoo_robot_app.domain.remote.http.usecase

interface RemoteBaseUseCase<in Params, out T> {
    suspend operator fun invoke(params: Params): T
}