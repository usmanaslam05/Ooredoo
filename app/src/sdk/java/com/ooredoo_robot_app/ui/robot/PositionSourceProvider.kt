package com.ooredoo_robot_app.ui.robot

import android.content.Context
import android.util.Log
import com.csjbot.sdk.core.RobotSDK
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/** qa and uat builds: the robot itself. */
private object RobotPositionSource : PositionSource {
    override fun positions(): Flow<RobotPosition> =
        flow { emitAll(RobotSDK.chassis.currentPose().map { RobotPosition(it.x, it.y) }) }
            .catch { Log.e("RobotPosition", "Position is not available", it) }
}

fun positionSource(context: Context): PositionSource = RobotPositionSource
