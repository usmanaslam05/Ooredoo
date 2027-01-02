package com.ooredoo_robot_app.ui.robot

import com.ooredoo_robot_app.logging.AppLog
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withTimeoutOrNull

data class FakeDrive(val destination: String, val isBlocked: Boolean = false, val isPaused: Boolean = false)

/** Nothing moves: a drive lasts until the tester says how it ended. */
object FakeRobotNavigator : RobotNavigator {

    private val _drive = MutableStateFlow<FakeDrive?>(null)
    val drive = _drive.asStateFlow()

    private var outcome: CompletableDeferred<DriveResult>? = null
    private var onBlocked: (Boolean) -> Unit = {}

    override suspend fun driveTo(
        point: String,
        timeoutMs: Long,
        speed: Float?,
        onBlocked: (Boolean) -> Unit
    ): DriveResult {
        AppLog.d("FakeRobot", "goTo $point, speed ${speed ?: "default"}")
        val result = CompletableDeferred<DriveResult>()
        outcome = result
        this.onBlocked = onBlocked
        _drive.value = FakeDrive(point)
        return try {
            withTimeoutOrNull(timeoutMs) { result.await() } ?: DriveResult.Failed(null)
        } finally {
            if (outcome === result) {
                outcome = null
                _drive.value = null
            }
        }
    }

    fun finish(result: DriveResult) {
        outcome?.complete(result)
    }

    fun setBlocked(isBlocked: Boolean) {
        _drive.update { it?.copy(isBlocked = isBlocked) }
        onBlocked(isBlocked)
    }

    override suspend fun stop() = finish(DriveResult.Cancelled)

    override suspend fun pause() = _drive.update { it?.copy(isPaused = true) }

    override suspend fun resume() = _drive.update { it?.copy(isPaused = false) }
}
