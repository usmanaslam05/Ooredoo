package com.ooredoo_robot_app.domain.local.usecase

interface LocalBaseUseCase<in Params, out T> {
    suspend fun invoke(params: Params): T
}