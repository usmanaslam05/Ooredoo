package com.ooredoo_robot_app.domain.remote.http.repository

import com.ooredoo_robot_app.domain.utils.Result

interface WelcomeMessageRepository {
    suspend fun getWelcomeMessage(): Result<String>
}