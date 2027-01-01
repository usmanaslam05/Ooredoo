package com.ooredoo_robot_app.ui.robot

import androidx.compose.ui.geometry.Offset

/**
 * Converts between metres and booth map image pixels, from three spots (not in a straight line)
 * whose place is known in both.
 */
class MapCalibration(
    spots: List<Pair<RobotPosition, Offset>>
) {
    // pixel = origin + (x - x0) * alongX + (y - y0) * alongY
    private val x0 = spots[0].first.x
    private val y0 = spots[0].first.y
    private val origin = spots[0].second
    private val alongXx: Double
    private val alongXy: Double
    private val alongYx: Double
    private val alongYy: Double

    init {
        val (metres1, pixel1) = spots[1]
        val (metres2, pixel2) = spots[2]
        val ax = metres1.x - x0
        val ay = metres1.y - y0
        val bx = metres2.x - x0
        val by = metres2.y - y0
        val determinant = ax * by - ay * bx
        require(determinant != 0.0) { "The three spots are in a straight line" }
        val d1x = (pixel1.x - origin.x).toDouble()
        val d1y = (pixel1.y - origin.y).toDouble()
        val d2x = (pixel2.x - origin.x).toDouble()
        val d2y = (pixel2.y - origin.y).toDouble()
        alongXx = (d1x * by - d2x * ay) / determinant
        alongXy = (d1y * by - d2y * ay) / determinant
        alongYx = (d2x * ax - d1x * bx) / determinant
        alongYy = (d2y * ax - d1y * bx) / determinant
    }

    fun toPixel(position: RobotPosition): Offset {
        val x = position.x - x0
        val y = position.y - y0
        return Offset(
            (origin.x + x * alongXx + y * alongYx).toFloat(),
            (origin.y + x * alongXy + y * alongYy).toFloat()
        )
    }

    fun toMetres(pixel: Offset): RobotPosition {
        val px = (pixel.x - origin.x).toDouble()
        val py = (pixel.y - origin.y).toDouble()
        val determinant = alongXx * alongYy - alongYx * alongXy
        return RobotPosition(
            x0 + (px * alongYy - py * alongYx) / determinant,
            y0 + (py * alongXx - px * alongXy) / determinant
        )
    }
}

/**
 * FIXME: placeholder numbers (about 50 px to a metre, start point = 0,0). On site, replace with
 * three spots read from the robot (x, y) and found on the final map image (pixels).
 */
val BoothMapCalibration = MapCalibration(
    listOf(
        RobotPosition(0.0, 0.0) to Offset(349f, 657f),
        RobotPosition(8.0, 0.0) to Offset(642f, 367f),
        RobotPosition(0.0, 4.0) to Offset(204f, 511f)
    )
)
