package com.ooredoo_robot_app.data.remote.http.dto.all_services

import com.google.gson.annotations.SerializedName

data class AllServicesData(
    @SerializedName("title")
    val title: String,
    @SerializedName("subtitle")
    val subtitle: String,
    @SerializedName("footerSubtitle")
    val footerSubtitle: String,
    @SerializedName("services")
    val services: List<AllServiceData>
)

data class AllServiceData(
    @SerializedName("id")
    val id: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("subtitle")
    val subtitle: String,
    @SerializedName("icon")
    val icon: String
)
