package com.ooredoo_robot_app.data.remote.http.api

import com.ooredoo_robot_app.data.remote.base.BaseResponseData
import com.ooredoo_robot_app.data.remote.http.dto.all_services.ServiceProductData
import com.ooredoo_robot_app.data.remote.http.dto.feedback.FeedbackRequestData
import com.ooredoo_robot_app.data.remote.http.dto.idle.IdlePromotions
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlanProductData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface OoredooApi {
    @POST("/GetIdlePromotions")
    suspend fun getIdlePromotionsData(
        @Body screenName: String
    ): Response<IdlePromotions>

    @GET("/api/product-plans")
    suspend fun getAllServices(): Response<BaseResponseData<List<ServiceProductData>>>

    // businessModel: B2C = personal, B2B = business
    @GET("/api/product-plans/category/{category}")
    suspend fun getPlansByCategory(
        @Path("category") category: String,
        @Query("businessModel") businessModel: String
    ): Response<BaseResponseData<List<PlanProductData>>>

    // "Data" is null in the response, only the status matters
    @POST("/api/visitor-transcripts")
    suspend fun submitFeedback(
        @Body request: FeedbackRequestData
    ): Response<BaseResponseData<Any>>
}