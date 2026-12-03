package com.ooredoo_robot_app.data.remote.http.repository_impl.home

import android.content.Context
import com.ooredoo_robot_app.data.remote.base.BaseRemote
import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import com.ooredoo_robot_app.data.remote.http.api.home.HomeMockData
import com.ooredoo_robot_app.data.remote.http.mapper.home.toDomain
import com.ooredoo_robot_app.domain.remote.http.model.home.HomeCategory
import com.ooredoo_robot_app.domain.remote.http.model.home.HomePromotion
import com.ooredoo_robot_app.domain.remote.http.repository.home.HomeScreenRepo
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result
import kotlinx.coroutines.delay

class HomeScreenRepositoryImpl(
    private val homeApi: OoredooApi,
    private val context: Context
) : BaseRemote(),HomeScreenRepo {
    override suspend fun getHomePromotions(): Result<List<HomePromotion>> {
        return try {
            delay(4000L)
            Result.Success(HomeMockData.getHomePromotions(context).map { it.toDomain() })
        }catch (e: Exception){
            Result.Error(
                Errors.UnknownError(
                    cause = e
                )
            )
        }

        // Replace the mock with the Home promotions API call when the endpoint is available.
    }

    override suspend fun getHomeCategories(): Result<List<HomeCategory>> {
        return try{
            delay(4000L)
            Result.Success(HomeMockData.getHomeCategories(context).map { it.toDomain() })
        }catch (e: Exception){
            Result.Error(
                Errors.UnknownError(
                    cause = e
                )
            )
        }

        // Replace the mock with the Home categories API call when the endpoint is available.
    }
}
