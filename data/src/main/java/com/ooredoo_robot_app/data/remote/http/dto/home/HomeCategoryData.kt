package com.ooredoo_robot_app.data.remote.http.dto.home

import com.google.gson.annotations.SerializedName

data class HomeCategoryData(
    @SerializedName("type")
    val type: String,
    @SerializedName("id")
    val id: String = "",
    @SerializedName("title")
    val title: String,
    @SerializedName("subtitle")
    val subtitle: String = "",
    @SerializedName("icon")
    val icon: String = "",
    @SerializedName("style")
    val style: String = ""
)
