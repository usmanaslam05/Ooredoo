package com.ooredoo_robot_app.domain.remote.http.usecase.home

import com.ooredoo_robot_app.domain.remote.http.model.home.HomeCategory
import com.ooredoo_robot_app.domain.remote.http.repository.home.HomeScreenRepo
import com.ooredoo_robot_app.domain.remote.http.usecase.RemoteBaseUseCase
import com.ooredoo_robot_app.domain.utils.Result

class GetHomeCategoriesDataUseCase(
    private val repo: HomeScreenRepo
) : RemoteBaseUseCase<GetHomeCategoriesDataUseCase.Params, Result<List<HomeCategory>>> {
    override suspend fun invoke(params: Params): Result<List<HomeCategory>> =
        repo.getHomeCategories()

    data class Params(val screen: String)
}
