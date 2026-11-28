package com.ooredoo_robot_app.data.remote.web_socket_copy.model.response

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class WebSocketResponseDto(
    @SerializedName("event")
    val event: String,
    @SerializedName("msg")
    val msg: String? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("payload")
    val payload: JsonElement? = null,
    /** The server sends its content under "data", e.g. {"message":"...","timestamp":"..."}. */
    @SerializedName("data")
    val data: JsonElement? = null,
    @SerializedName("request_id")
    val requestId: String? = null,
    @SerializedName("error")
    val error: String? = null
)
