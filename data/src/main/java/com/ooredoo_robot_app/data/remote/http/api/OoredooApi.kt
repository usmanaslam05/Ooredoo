package com.ooredoo_robot_app.data.remote.http.api

import com.ooredoo_robot_app.data.remote.http.dto.idle.IdlePromotions
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface OoredooApi {
    @POST("/GetIdlePromotions")
    suspend fun getIdlePromotionsData(
        @Body screenName: String
    ): Response<IdlePromotions>
}