package com.ooredoo_robot_app.ui.robot

import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.ooredoo_robot_app.logging.AppLog
import com.csjbot.sdk.core.NavOptions
import com.csjbot.sdk.core.NavigationState
import com.csjbot.sdk.core.RobotSDK
import com.csjbot.sdk.core.error.RobotError
import com.ooredoo_robot_app.ui.components.booth_navigation.BoothCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.dropWhile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

// FIXME: mock booth names until Ooredoo provides the final list
val TOUR_STOPS = BoothCatalog.destinations.map { it.robotName }

sealed interface DriveResult {
    data object Arrived : DriveResult
    data object Cancelled : DriveResult
    data class Failed(val errorCode: Int?) : DriveResult
}

/** Drives the robot to a named point of its map. Which one is used depends on the build, see robotNavigator(). */
interface RobotNavigator {

    /** [onBlocked] is called when the way gets blocked and again when it is clear. */
    suspend fun driveTo(
        point: String,
        timeoutMs: Long,
        /** Metres per second, null = the SDK's own. */
        speed: Float? = null,
        onBlocked: (Boolean) -> Unit = {}
    ): DriveResult

    suspend fun stop()

    suspend fun pause()

    suspend fun resume()
}

/** Through the robot SDK. */
class SdkRobotNavigator : RobotNavigator {

    override suspend fun driveTo(
        point: String,
        timeoutMs: Long,
        speed: Float?,
        onBlocked: (Boolean) -> Unit
    ): DriveResult = try {
        coroutineScope {
            // subscribed before goTo: the previous ARRIVED stays latched until a new move starts
            val outcome = async(start = CoroutineStart.UNDISPATCHED) {
                RobotSDK.chassis.naviState()
                    .onEach { AppLog.d(TAG, "Navigation state: $it") }
                    .dropWhile { it != NavigationState.NAVIGATING }
                    .first {
                        it == NavigationState.ARRIVED || it == NavigationState.ERROR ||
                                it == NavigationState.CANCELLED
                    }
            }
            AppLog.d(TAG, "goTo $point, speed ${speed ?: "default"}")
            val options = if (speed == null) NavOptions() else NavOptions(speed = speed)
            val failure = RobotSDK.navigation.goTo(point, options).exceptionOrNull()
            if (failure != null) {
                outcome.cancel()
                AppLog.e(TAG, "Could not drive to $point", failure)
                DriveResult.Failed((failure as? RobotError)?.code?.code)
            } else {
                val obstacles = launch { watchObstacles(onBlocked) }
                val result = try {
                    when (withTimeoutOrNull(timeoutMs) { outcome.await() }) {
                        NavigationState.ARRIVED -> DriveResult.Arrived
                        NavigationState.CANCELLED -> DriveResult.Cancelled
                        else -> {
                            outcome.cancel()
                            DriveResult.Failed(null)
                        }
                    }
                } finally {
                    obstacles.cancel()
                }
                AppLog.d(TAG, "Drive to $point ended: $result")
                result
            }
        }
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (exception: Exception) {
        AppLog.e(TAG, "Navigation is not available", exception)
        DriveResult.Failed(null)
    }

    override suspend fun stop() = run("cancel") { RobotSDK.navigation.cancel() }

    override suspend fun pause() = run("pause") { RobotSDK.navigation.pause() }

    override suspend fun resume() = run("resume") { RobotSDK.navigation.resume() }

    /* Blocked: an obstacle that stays for a while, a person walking by is not one */
    private suspend fun watchObstacles(onBlocked: (Boolean) -> Unit) {
        var isBlocked = false
        try {
            RobotSDK.sensor.obstacleDetected().distinctUntilChanged().collectLatest { detected ->
                AppLog.d(TAG, "Obstacle detected: $detected")
                if (detected) delay(BLOCKED_AFTER_MS)
                if (detected != isBlocked) {
                    isBlocked = detected
                    AppLog.d(TAG, if (detected) "Way blocked" else "Way clear")
                    onBlocked(detected)
                }
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: Exception) {
            // the drive goes on without it
            AppLog.e(TAG, "Obstacle sensor is not available", exception)
        }
    }

    private suspend fun run(action: String, call: suspend () -> Result<Unit>) {
        try {
            AppLog.d(TAG, "Navigation $action")
            call().onFailure { AppLog.e(TAG, "Could not $action navigation", it) }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: Exception) {
            AppLog.e(TAG, "Could not $action navigation", exception)
        }
    }

    private companion object {
        const val TAG = "RobotSDK"
        const val BLOCKED_AFTER_MS = 3_000L
    }
}
