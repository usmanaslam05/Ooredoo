package com.ooredoo_robot_app.data.remote.http.api

import com.ooredoo_robot_app.data.remote.base.BaseResponseData
import com.ooredoo_robot_app.data.remote.http.dto.all_services.ServiceProductData
import com.ooredoo_robot_app.data.remote.http.dto.b2b.B2bShowcaseData
import com.ooredoo_robot_app.data.remote.http.dto.feedback.FeedbackRequestData
import com.ooredoo_robot_app.data.remote.http.dto.idle.IdlePromotions
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlanProductData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// Paths are relative to the base URL of the flavor: dev and qa end it with "api/", uat does not
interface OoredooApi {
    @GET("idle-promotions")
    suspend fun getPromotionsData(): Response<BaseResponseData<List<IdlePromotions>>>

    @GET("product-plans")
    suspend fun getAllServices(): Response<BaseResponseData<List<ServiceProductData>>>

    // businessModel: B2C = personal, B2B = business
    @GET("product-plans/category/{category}")
    suspend fun getPlansByCategory(
        @Path("category") category: String,
        @Query("businessModel") businessModel: String
    ): Response<BaseResponseData<List<PlanProductData>>>

    // FIXME: placeholder until the backend confirms the path and response of the by-name endpoint
    @GET("product-plans/name/{name}")
    suspend fun getPlansByName(
        @Path("name") name: String,
        @Query("businessModel") businessModel: String
    ): Response<BaseResponseData<List<PlanProductData>>>

    // Business (B2B): the categories of the business tab, and the showcases of one category
    @GET("b2b-showcases")
    suspend fun getB2bShowcases(): Response<BaseResponseData<List<B2bShowcaseData>>>

    @GET("b2b-showcases/category-name/{categoryName}")
    suspend fun getB2bShowcasesByCategory(
        @Path("categoryName") categoryName: String
    ): Response<BaseResponseData<List<B2bShowcaseData>>>

    // "Data" is null in the response, only the status matters
    @POST("visitor-transcripts")
    suspend fun submitFeedback(
        @Body request: FeedbackRequestData
    ): Response<BaseResponseData<Any>>


    @GET("get-idle-video/{robotId}")
    suspend fun getIdleVideo(
        @Path("robotId") robotId: String
    ): Response<BaseResponseData<String>>
}