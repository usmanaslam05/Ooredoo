package com.ooredoo_robot_app.data.remote.http.dto

import com.google.gson.annotations.SerializedName

data class RobotSampleDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("status")
    val status: String
)
