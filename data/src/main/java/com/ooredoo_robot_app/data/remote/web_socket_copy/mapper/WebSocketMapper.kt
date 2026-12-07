package com.ooredoo_robot_app.data.remote.web_socket_copy.mapper

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.ooredoo_robot_app.data.remote.web_socket_copy.model.request.WebSocketRequestDto
import com.ooredoo_robot_app.data.remote.web_socket_copy.model.response.WebSocketResponseDto
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.WebSocketMessage

object WebSocketMapper {

    private val gson = Gson()

    fun WebSocketResponseDto.toDomain(): WebSocketMessage {
        return WebSocketMessage(
            event = event,
            status = status,
            // Use "msg" if sent, otherwise the "message" field inside "data".
            msg = msg ?: data.messageText(),
            // The server uses "data"; fall back to "payload". Serialized back to JSON.
            payload = (data ?: payload)?.let { gson.toJson(it) },
            requestId = requestId,
            error = error
        )
    }

    private fun JsonElement?.messageText(): String? {
        if (this == null || !isJsonObject) return null
        val message = asJsonObject.get("message")
        return if (message != null && message.isJsonPrimitive) message.asString else null
    }

    fun WebSocketMessage.toRequestDto(): WebSocketRequestDto {
        Log.d("WEB_SOCKET_MESSAGE",this.payload.toString())
        return WebSocketRequestDto(
            event = event,
            payload = payload?.let {
                JsonParser.parseString(it)
            },
            requestId = requestId
        )
    }
}
