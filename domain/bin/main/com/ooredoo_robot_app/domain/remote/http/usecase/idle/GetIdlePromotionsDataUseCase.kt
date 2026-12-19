package com.ooredoo_robot_app.domain.remote.http.usecase.idle

import com.ooredoo_robot_app.domain.remote.http.model.idle.IdlePromotion
import com.ooredoo_robot_app.domain.remote.http.repository.idle.IdleScreenRepo
import com.ooredoo_robot_app.domain.remote.http.usecase.RemoteBaseUseCase
import com.ooredoo_robot_app.domain.utils.Result
/**
 * This method is used to get promotions for idle screen.
 * */
class GetIdlePromotionsDataUseCase(
    private val repo: IdleScreenRepo
): RemoteBaseUseCase<GetIdlePromotionsDataUseCase.Params,
       Result<List<IdlePromotion>>> {
    override suspend fun invoke(params: Params): Result<List<IdlePromotion>> {
        return repo.getIdlePromotions(params.robotId)
    }

    data class Params(
        val robotId: String
    )
}