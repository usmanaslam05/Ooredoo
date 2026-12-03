package com.ooredoo_robot_app.domain.remote.http.usecase.home

import com.ooredoo_robot_app.domain.remote.http.model.home.HomePromotion
import com.ooredoo_robot_app.domain.remote.http.repository.home.HomeScreenRepo
import com.ooredoo_robot_app.domain.remote.http.usecase.RemoteBaseUseCase
import com.ooredoo_robot_app.domain.utils.Result

class GetHomePromotionsDataUseCase(
    private val repo: HomeScreenRepo
) : RemoteBaseUseCase<GetHomePromotionsDataUseCase.Params, Result<List<HomePromotion>>> {
    override suspend fun invoke(params: Params): Result<List<HomePromotion>> =
        repo.getHomePromotions()

    data class Params(val screen: String)
}
