package com.ooredoo_robot_app.ui.robot

/*
 * What the robot is guiding to right now. Written by the socket events and read by the booth screens,
 * so voice and touch show the same thing. Plain Kotlin so it can be unit tested.
 */

enum class DriveStatus { Idle, Moving, Blocked, Paused, Arrived, Failed }

data class GuidanceState(
    /** Names as the agent and the robot's map spell them; a single booth is a list of one. */
    val stops: List<String> = emptyList(),
    val stopIndex: Int = 0,
    val visitedCount: Int = 0,
    val status: DriveStatus = DriveStatus.Idle,
    val isTour: Boolean = false
) {
    val destination: String? get() = stops.getOrNull(stopIndex)

    val isActive: Boolean get() = stops.isNotEmpty()

    /** Guidance has begun and is not over, also between two stops of a tour: the route is locked. */
    val isUnderway: Boolean
        get() = isActive && when (status) {
            DriveStatus.Moving, DriveStatus.Blocked, DriveStatus.Paused -> true
            DriveStatus.Idle -> isTour
            DriveStatus.Arrived -> isTour && stopIndex < stops.lastIndex
            DriveStatus.Failed -> false
        }

    /** [stop] counts from 1, as in ui.tour. */
    fun movingTo(stop: Int) = copy(stopIndex = stop - 1, status = DriveStatus.Moving)

    fun blocked(isBlocked: Boolean) = copy(status = if (isBlocked) DriveStatus.Blocked else DriveStatus.Moving)

    fun paused() = copy(status = DriveStatus.Paused)

    fun resumed() = copy(status = DriveStatus.Moving)

    fun finished(result: DriveResult) = when (result) {
        DriveResult.Arrived -> copy(status = DriveStatus.Arrived, visitedCount = stopIndex + 1)
        DriveResult.Cancelled -> GuidanceState()
        is DriveResult.Failed -> copy(status = DriveStatus.Failed)
    }
}
