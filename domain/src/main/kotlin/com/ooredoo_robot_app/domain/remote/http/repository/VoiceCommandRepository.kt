package com.ooredoo_robot_app.domain.remote.http.repository

import com.ooredoo_robot_app.domain.utils.Result

interface VoiceCommandRepository {
    suspend fun resolveScreenNumber(
        recognizedText: String,
        isPartial: Boolean = false
    ): Result<Int>
}
