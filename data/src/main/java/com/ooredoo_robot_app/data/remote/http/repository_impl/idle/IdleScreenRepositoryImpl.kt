package com.ooredoo_robot_app.data.remote.http.repository_impl.idle

import android.util.Log
import com.ooredoo_robot_app.data.remote.base.BaseRemote
import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import com.ooredoo_robot_app.data.remote.http.api.idle.IdleMockData
import com.ooredoo_robot_app.data.remote.http.mapper.idle.toDomain
import com.ooredoo_robot_app.data.remote.http.mapper.plans.toPlansCatalog
import com.ooredoo_robot_app.domain.remote.http.model.idle.IdlePromotion
import com.ooredoo_robot_app.domain.remote.http.repository.idle.IdleScreenRepo
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result
import kotlinx.coroutines.delay
import java.lang.Exception
import kotlin.collections.orEmpty
import kotlin.text.orEmpty

class IdleScreenRepositoryImpl(
    private val idleApi: OoredooApi
) : BaseRemote(),IdleScreenRepo {
    override suspend fun getIdlePromotions(robotId: String): Result<List<IdlePromotion>> {

        return try {
            when(
                val result = getResult {
                    idleApi.getPromotionsData(
                        robotId
                    )
                }
            ){
                is Result.Error -> result
                is Result.Success -> {
                    val response = result.data
                    if (response.isSuccess) {
                        Result.Success(
                            response.data?.map { it.toDomain() }.orEmpty()
                        )
                    } else {

                        val promotions = IdleMockData.getPromotionMockData().map { it.toDomain() }
                        return Result.Success(promotions)
//                        Result.Error(
//                            Errors.RemoteError(
//                                code = response.statusCode?.toIntOrNull() ?: -1,
//                                msg = response.message.orEmpty(),
//                                cause = null
//                            )
//                        )
                    }
                }
            }
        } catch (e: Exception){
            Log.d("Video Error","Video Result: $e")
            Result.Error(Errors.UnknownError(e))
        }


        /* For Mock Data */
        delay(1000L)
        val promotions = IdleMockData.getPromotionMockData().map { it.toDomain() }
        return Result.Success(promotions)

//         When the API is ready, replace the mock above with the remote call:
//         return when (val result = getResult {
//             idleApi.getIdlePromotionsData("idle")
//         }) {
//             is Result.Success -> Result.Success(listOf(result.data.toDomain()))
//             is Result.Error -> result
//         }
    }

    override suspend fun getIdleVide(robotId: String): Result<String> {
        return try{
            when(val result = getResult { idleApi.getIdleVideo(robotId) }){
                is Result.Error -> result
                is Result.Success -> {
                    val response = result.data

                    if (response.isSuccess) {
                        Result.Success(response.data.orEmpty())
                    } else {
                        Result.Error(
                            Errors.RemoteError(
                                code = response.statusCode?.toIntOrNull() ?: -1,
                                msg = response.message.orEmpty(),
                                cause = null
                            )
                        )
                    }
                }
            }
        } catch (e: Exception){
            Log.d("Video Error","Video Result: $e")
            Result.Error(Errors.UnknownError(e))
        }
    }
}