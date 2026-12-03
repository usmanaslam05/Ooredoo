package com.ooredoo_robot_app.data.remote.http.dto.home

import com.google.gson.annotations.SerializedName

data class HomePromotionData(
    @SerializedName("badgeRes")
    val badge: String,
    @SerializedName("titleRes")
    val title: String,
    @SerializedName("descriptionRes")
    val description: String,
    @SerializedName("promptRes")
    val prompt: String,
    @SerializedName("priceRes")
    val price: String,
    @SerializedName("pricePeriodRes")
    val pricePeriod: String,
    @SerializedName("numeralRes")
    val numeral: String,
    @SerializedName("imageDescriptionRes")
    val imageDescription: String,
    @SerializedName("arrowDescriptionRes")
    val arrowDescription: String
)
