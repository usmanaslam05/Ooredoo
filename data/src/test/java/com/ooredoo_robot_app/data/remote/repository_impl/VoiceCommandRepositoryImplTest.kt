package com.ooredoo_robot_app.data.remote.repository_impl

import com.ooredoo_robot_app.data.remote.http.repository_impl.VoiceCommandRepositoryImpl
import com.ooredoo_robot_app.domain.utils.Result
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceCommandRepositoryImplTest {
    private val repository = VoiceCommandRepositoryImpl()

    @Test
    fun partialCommandMatchesOnlyWhenCompleteCommandIsAtEnd() = runBlocking {
        assertEquals(
            Result.Success(2),
            repository.resolveScreenNumber("go to booths", isPartial = true)
        )
        assertEquals(
            Result.Success(0),
            repository.resolveScreenNumber("go to boo", isPartial = true)
        )
        assertEquals(
            Result.Success(0),
            repository.resolveScreenNumber("booths maybe later", isPartial = true)
        )
    }

    @Test
    fun finalCommandStillMatchesAnywhereInTranscript() = runBlocking {
        assertEquals(Result.Success(2), repository.resolveScreenNumber("please go to booths now"))
    }
}
