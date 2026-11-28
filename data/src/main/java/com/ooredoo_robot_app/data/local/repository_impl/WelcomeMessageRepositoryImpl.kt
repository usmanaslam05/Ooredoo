package com.ooredoo_robot_app.data.local.repository_impl

import com.ooredoo_robot_app.domain.utils.Result
import com.ooredoo_robot_app.domain.remote.http.repository.WelcomeMessageRepository

class WelcomeMessageRepositoryImpl : WelcomeMessageRepository {
    override suspend fun getWelcomeMessage(): Result<String> =
        Result.Success(WELCOME_MESSAGE)

    private companion object {
        const val WELCOME_MESSAGE =
            "Hello, I am Go Bot, welcome to web summit qatar. How can I help you?"
    }
}
