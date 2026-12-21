package com.ooredoo_robot_app.data.remote.web_socket_copy.repo_impl

import android.util.Log
import com.google.gson.Gson
import com.ooredoo_robot_app.data.remote.web_socket_copy.core.WebSocketEvent
import com.ooredoo_robot_app.data.remote.web_socket_copy.datasource.WebSocketDataSource
import com.ooredoo_robot_app.data.remote.web_socket_copy.mapper.WebSocketMapper.toDomain
import com.ooredoo_robot_app.data.remote.web_socket_copy.mapper.WebSocketMapper.toRequestDto
import com.ooredoo_robot_app.data.remote.web_socket_copy.model.response.WebSocketResponseDto
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.WebSocketMessage
import com.ooredoo_robot_app.domain.remote.web_socket_copy.repository.WebSocketRepositoryCopy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull
import javax.inject.Inject

class WebSocketRepositoryImpl @Inject constructor(
    private val dataSource: WebSocketDataSource,
    private val gson: Gson
) : WebSocketRepositoryCopy {

    override fun connect() {
        dataSource.connect()
    }

    override fun disconnect() {
        dataSource.disconnect()
    }

    override fun sendMessage(message: WebSocketMessage): Boolean {
        Log.d("WEB_SOCKET_MESSAGE",message.toString())
        val requestDto = message.toRequestDto()
        val json = gson.toJson(requestDto)

        return dataSource.sendMessage(json)
    }

    override fun sendAudio(audio: WebSocketMessage): Boolean {
        val requestDto = audio.toRequestDto()
        val json = gson.toJson(requestDto)

        return dataSource.sendMessage(json)
    }

    override fun observeConnectionState() =
        dataSource.observeConnectionState()

    override fun observeMessages(): Flow<WebSocketMessage> {
        return dataSource.observeEvents()
            .mapNotNull { event ->
                when (event) {
                    is WebSocketEvent.MessageReceived -> {
                        // the robot's voice chunks are large and frequent, they are not logged
                        if (!event.message.contains("response.audio.delta")) Log.d(TAG, "Raw frame received: ${event.message}")
                        runCatching {
                            gson.fromJson(
                                event.message,
                                WebSocketResponseDto::class.java
                            ).toDomain()
                        }.onFailure {
                            Log.e(TAG, "Could not parse frame: ${event.message}", it)
                        }.getOrNull()
                    }

                    else -> null
                }
            }
    }

    companion object{
         val TAG = WebSocketRepositoryImpl::class.simpleName
    }
}
