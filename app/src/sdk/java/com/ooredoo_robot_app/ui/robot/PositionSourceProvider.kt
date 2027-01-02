package com.ooredoo_robot_app.ui.robot

import android.content.Context
import com.ooredoo_robot_app.logging.AppLog
import com.csjbot.sdk.core.RobotSDK
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/** qa and uat builds: the robot itself. */
private object RobotPositionSource : PositionSource {
    override fun positions(): Flow<RobotPosition> =
        flow {
            var isLogged = false
            emitAll(
                RobotSDK.chassis.currentPose().map {
                    // once: the pose changes all the time while driving
                    if (!isLogged) {
                        isLogged = true
                        AppLog.d("RobotSDK", "First position: x=${it.x}, y=${it.y}")
                    }
                    RobotPosition(it.x, it.y)
                }
            )
        }.catch { AppLog.e("RobotSDK", "Position is not available", it) }
}

fun positionSource(context: Context): PositionSource = RobotPositionSource
