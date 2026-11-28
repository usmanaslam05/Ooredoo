package com.ooredoo_robot_app.data.remote.http.repository_impl

import com.ooredoo_robot_app.domain.remote.http.repository.VoiceCommandRepository
import com.ooredoo_robot_app.domain.utils.Result
import java.util.Locale

class VoiceCommandRepositoryImpl : VoiceCommandRepository {
    override suspend fun resolveScreenNumber(
        recognizedText: String,
        isPartial: Boolean
    ): Result<Int> {
        val matcher = if (isPartial) PARTIAL_SCREEN_COMMAND else SCREEN_COMMAND
        val screenNumber = matcher.find(recognizedText)?.let { match ->
            when (match.groupValues[1].lowercase(Locale.ROOT)) {
                "home" -> HOME_SCREEN_NUMBER
                "booth", "booths" -> BOOTHS_SCREEN_NUMBER
                "schedule" -> SCHEDULE_SCREEN_NUMBER
                else -> UNKNOWN_SCREEN_NUMBER
            }
        } ?: UNKNOWN_SCREEN_NUMBER

        return Result.Success(screenNumber)
    }

    private companion object {
        const val UNKNOWN_SCREEN_NUMBER = 0
        const val HOME_SCREEN_NUMBER = 1
        const val BOOTHS_SCREEN_NUMBER = 2
        const val SCHEDULE_SCREEN_NUMBER = 3
        val SCREEN_COMMAND = Regex("\\b(home|booths?|schedule)\\b", RegexOption.IGNORE_CASE)
        val PARTIAL_SCREEN_COMMAND =
            Regex("\\b(home|booths?|schedule)\\s*$", RegexOption.IGNORE_CASE)
    }
}