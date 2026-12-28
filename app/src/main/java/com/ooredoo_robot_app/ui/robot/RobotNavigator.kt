package com.ooredoo_robot_app.ui.robot

import android.util.Log
import com.csjbot.sdk.core.NavigationState
import com.csjbot.sdk.core.RobotSDK
import com.csjbot.sdk.core.error.RobotError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.dropWhile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

// FIXME: fill with the booth names of the full tour, spelt as on the robot's map. Empty = no tour.
val TOUR_STOPS = emptyList<String>()

sealed interface DriveResult {
    data object Arrived : DriveResult
    data object Cancelled : DriveResult
    data class Failed(val errorCode: Int?) : DriveResult
}

/** Drives the robot to a named point of its map through the robot SDK. */
class RobotNavigator {

    suspend fun driveTo(point: String, timeoutMs: Long): DriveResult = try {
        coroutineScope {
            // subscribed before goTo: the previous ARRIVED stays latched until a new move starts
            val outcome = async(start = CoroutineStart.UNDISPATCHED) {
                RobotSDK.chassis.naviState()
                    .dropWhile { it != NavigationState.NAVIGATING }
                    .first {
                        it == NavigationState.ARRIVED || it == NavigationState.ERROR ||
                                it == NavigationState.CANCELLED
                    }
            }
            val failure = RobotSDK.navigation.goTo(point).exceptionOrNull()
            if (failure != null) {
                outcome.cancel()
                Log.e(TAG, "Could not drive to $point", failure)
                DriveResult.Failed((failure as? RobotError)?.code?.code)
            } else {
                when (withTimeoutOrNull(timeoutMs) { outcome.await() }) {
                    NavigationState.ARRIVED -> DriveResult.Arrived
                    NavigationState.CANCELLED -> DriveResult.Cancelled
                    else -> {
                        outcome.cancel()
                        DriveResult.Failed(null)
                    }
                }
            }
        }
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (exception: Exception) {
        Log.e(TAG, "Navigation is not available", exception)
        DriveResult.Failed(null)
    }

    suspend fun stop() = run("cancel") { RobotSDK.navigation.cancel() }

    suspend fun pause() = run("pause") { RobotSDK.navigation.pause() }

    suspend fun resume() = run("resume") { RobotSDK.navigation.resume() }

    private suspend fun run(action: String, call: suspend () -> Result<Unit>) {
        try {
            call().onFailure { Log.e(TAG, "Could not $action navigation", it) }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (exception: Exception) {
            Log.e(TAG, "Could not $action navigation", exception)
        }
    }

    private companion object {
        const val TAG = "RobotNavigator"
    }
}
