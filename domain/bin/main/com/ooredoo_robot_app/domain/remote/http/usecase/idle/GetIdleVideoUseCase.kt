package com.ooredoo_robot_app.domain.remote.http.usecase.idle

import com.ooredoo_robot_app.domain.remote.http.model.idle.IdlePromotion
import com.ooredoo_robot_app.domain.remote.http.repository.idle.IdleScreenRepo
import com.ooredoo_robot_app.domain.remote.http.usecase.RemoteBaseUseCase
import com.ooredoo_robot_app.domain.utils.Result
/**
 * This method is used to get promotions for idle screen.
 * */
class GetIdleVideoUseCase(
    private val repo: IdleScreenRepo
): RemoteBaseUseCase<GetIdleVideoUseCase.Params,
       Result<String>> {
    override suspend fun invoke(params: Params): Result<String> {
        return repo.getIdleVide(robotId = params.robotId)
    }

    data class Params(
        val robotId: String
    )
}