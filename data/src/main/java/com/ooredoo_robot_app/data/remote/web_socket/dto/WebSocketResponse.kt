package com.ooredoo_robot_app.data.remote.web_socket.dto

import com.google.gson.annotations.SerializedName


data class WebSocketResponse<T>(
    @SerializedName("status")
    val status: String,
    @SerializedName("event")
    val event: String,
    @SerializedName("data")
    val data: T
)
