package com.ooredoo_robot_app.domain.remote.http.usecase

import com.ooredoo_robot_app.domain.remote.http.repository.WelcomeMessageRepository
import com.ooredoo_robot_app.domain.utils.Result

class GetWelcomeMessageUseCase(
    private val repository: WelcomeMessageRepository
) {
    suspend operator fun invoke(): Result<String> =
        repository.getWelcomeMessage()
}