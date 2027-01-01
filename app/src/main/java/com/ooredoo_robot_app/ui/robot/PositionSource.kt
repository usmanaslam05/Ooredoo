package com.ooredoo_robot_app.ui.robot

import kotlinx.coroutines.flow.Flow

/** A place on the floor, in metres, in the frame of the venue map. */
data class RobotPosition(val x: Double, val y: Double)

/**
 * Where "we" are. The build decides who answers, see positionSource(context):
 * dev counts the steps of the phone, qa and uat ask the robot (SDK V3).
 */
interface PositionSource {
    fun positions(): Flow<RobotPosition>

    /** True when the visitor has to say where they stand and what they face, see [calibrate]. */
    val needsCalibration: Boolean get() = false

    /** Runtime permission needed before calibrating, null if none. */
    val permission: String? get() = null

    /** False when the device lacks the sensors needed. */
    val isSupported: Boolean get() = true

    fun calibrate(here: RobotPosition, facing: RobotPosition) {}

    /** True when the tester can move the position with a button, see [moveToNextSpot]. */
    val canMoveByHand: Boolean get() = false

    fun moveToNextSpot() {}
}
