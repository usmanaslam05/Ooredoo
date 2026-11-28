package com.ooredoo_robot_app.data.remote.web_socket.dto

import com.google.gson.annotations.SerializedName

data class WebSocketMessageData(
    @SerializedName("action")
    val action: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("response")
    val response: String,
    @SerializedName("timestamp")
    val timestamp: String
)
