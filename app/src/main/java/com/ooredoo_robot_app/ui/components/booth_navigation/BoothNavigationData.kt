package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.annotation.StringRes
import androidx.compose.ui.geometry.Offset
import com.ooredoo_robot_app.R

enum class StopStatus { Visited, UpNext, Pending }

/** Stops are visited in order, so the number already visited is enough to know each one's status. */
fun stopStatus(index: Int, visitedCount: Int) = when {
    index < visitedCount -> StopStatus.Visited
    index == visitedCount -> StopStatus.UpNext
    else -> StopStatus.Pending
}

@StringRes
fun shortNameRes(destination: BoothDestination): Int = when (destination.id) {
    "gpu_bar" -> R.string.booth_gpu_short
    "sovereign_ai" -> R.string.booth_sovereign_short
    "edge_ai" -> R.string.booth_edge_short
    "flow_cpaas" -> R.string.booth_flow_short
    "quantum_safe" -> R.string.booth_quantum_short
    "qatar_industries" -> R.string.booth_industries_short
    "startup_1" -> R.string.booth_startup1_short
    "startup_2" -> R.string.booth_startup2_short
    "startup_3" -> R.string.booth_startup3_short
    "startup_4" -> R.string.booth_startup4_short
    else -> destination.nameRes
}

/*
 * FIXME: drawn paths are placeholders in img_booth_map pixels. The real path and robot position
 * must come from the robot's navigation.
 */

/** The corridor, from the robot's starting point to the far end. Every booth door connects to one point. */
private val Corridor = listOf(Offset(349f, 657f), Offset(388f, 608f), Offset(522f, 483f), Offset(642f, 367f))

val RobotStart: Offset = Corridor.first()

private data class Door(val at: Offset, val corridorIndex: Int)

private val Doors = mapOf(
    "gpu_bar" to Door(Offset(312f, 554f), 1),
    "sovereign_ai" to Door(Offset(454f, 439f), 2),
    "edge_ai" to Door(Offset(562f, 345f), 3),
    "flow_cpaas" to Door(Offset(510f, 660f), 1),
    "quantum_safe" to Door(Offset(597f, 529f), 2),
    "qatar_industries" to Door(Offset(716f, 407f), 3),
    "startup_1" to Door(Offset(110f, 598f), 0),
    "startup_2" to Door(Offset(200f, 656f), 0),
    "startup_3" to Door(Offset(290f, 714f), 0),
    "startup_4" to Door(Offset(380f, 772f), 0)
)

fun doorOf(id: String): Offset = Doors[id]?.at ?: RobotStart

/** Points to walk from one booth to the next; [fromId] is null for the first leg. */
fun legPath(fromId: String?, toId: String): List<Offset> {
    val to = Doors[toId] ?: return emptyList()
    val from = fromId?.let(Doors::get)
    val start = from?.corridorIndex ?: 0
    val corridor =
        if (start <= to.corridorIndex) Corridor.subList(start, to.corridorIndex + 1)
        else Corridor.subList(to.corridorIndex, start + 1).reversed()
    return listOfNotNull(from?.at) + corridor + to.at
}

/**
 * Cuts a leg at the robot: the part already driven and the part still ahead. A robot that is not
 * on the leg leaves it whole, as the part driven.
 */
fun splitLeg(points: List<Offset>, robot: Offset): Pair<List<Offset>, List<Offset>> {
    for (i in 0 until points.lastIndex) {
        val a = points[i]
        val segment = points[i + 1] - a
        val toRobot = robot - a
        val lengthSquared = segment.x * segment.x + segment.y * segment.y
        if (lengthSquared == 0f) continue
        val along = ((toRobot.x * segment.x + toRobot.y * segment.y) / lengthSquared).coerceIn(0f, 1f)
        if ((toRobot - segment * along).getDistance() <= 8f) {
            return (points.subList(0, i + 1) + robot) to (listOf(robot) + points.subList(i + 1, points.size))
        }
    }
    return points to emptyList()
}
