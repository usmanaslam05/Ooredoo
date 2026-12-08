package com.ooredoo_robot_app.domain.remote.http.usecase

import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.VoiceCommandDestination
import com.ooredoo_robot_app.domain.remote.http.repository.VoiceCommandRepository
import com.ooredoo_robot_app.domain.utils.Result
import com.ooredoo_robot_app.domain.utils.Result.*

class GetVoiceCommandDestinationUseCase(
    private val repository: VoiceCommandRepository
) {
    suspend operator fun invoke(
        recognizedText: String,
        isPartial: Boolean = false
    ): Result<VoiceCommandDestination> =
        when (val result = repository.resolveScreenNumber(recognizedText, isPartial)) {
            is Success -> Success(
                when (result.data) {
                    HOME_SCREEN_NUMBER -> VoiceCommandDestination.HOME
                    BOOTHS_SCREEN_NUMBER -> VoiceCommandDestination.BOOTHS
                    SCHEDULE_SCREEN_NUMBER -> VoiceCommandDestination.SCHEDULE
                    else -> VoiceCommandDestination.UNKNOWN
                }
            )
            is Error -> result
        }

    private companion object {
        const val HOME_SCREEN_NUMBER = 1
        const val BOOTHS_SCREEN_NUMBER = 2
        const val SCHEDULE_SCREEN_NUMBER = 3
    }
}
