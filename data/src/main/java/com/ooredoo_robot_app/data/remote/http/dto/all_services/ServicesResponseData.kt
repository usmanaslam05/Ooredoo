package com.ooredoo_robot_app.data.remote.http.dto.all_services

import com.google.gson.annotations.SerializedName

/** One product of the response. Only the fields the all-services screen needs are read, the rest is ignored. */
data class ServiceProductData(
    @SerializedName("id") val id: String,
    // B2C = personal, B2B = business
    @SerializedName("businessModel") val businessModel: String,
    @SerializedName("category") val category: String,
    @SerializedName("subCategory") val subCategory: String,
    @SerializedName("productType") val productType: String,
    @SerializedName("name") val name: String,
    @SerializedName("status") val status: String
)
