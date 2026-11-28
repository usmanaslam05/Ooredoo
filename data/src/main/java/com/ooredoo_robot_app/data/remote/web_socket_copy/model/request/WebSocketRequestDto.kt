package com.ooredoo_robot_app.data.remote.web_socket_copy.model.request

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName


data class WebSocketRequestDto(
    @SerializedName("event")
    val event: String,
    @SerializedName("payload")
    val payload: JsonElement? = null,
    @SerializedName("requestId")
    val requestId: String? = null
)
