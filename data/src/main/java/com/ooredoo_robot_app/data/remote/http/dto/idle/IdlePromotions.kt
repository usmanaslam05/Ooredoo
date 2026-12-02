package com.ooredoo_robot_app.data.remote.http.dto.idle

import com.google.gson.annotations.SerializedName

data class IdlePromotions(
    @SerializedName("badgeRes")
    val badgeRes: Int,
    @SerializedName("titleRes")
    val titleRes: Int,
    @SerializedName("descriptionRes")
    val descriptionRes: Int,
    @SerializedName("promptRes")
    val promptRes: Int,
    @SerializedName("priceRes")
    val priceRes: Int,
    @SerializedName("pricePeriodRes")
    val pricePeriodRes: Int,
    @SerializedName("numeralRes")
    val numeralRes: Int,
    @SerializedName("imageRes")
    val imageRes: Int,
    @SerializedName("imageDescriptionRes")
    val imageDescriptionRes: Int,
    @SerializedName("arrowDescriptionRes")
    val arrowDescriptionRes: Int
)
