package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/** A booth outline, [points] already placed on the canvas. */
internal fun outlinePath(points: List<Offset>) = Path().apply {
    points.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
    close()
}

/** A station the map image does not have: filled with the colour of its state. */
internal fun DrawScope.drawStation(outline: Path, fill: Color, edge: Color, edgeWidth: Float) {
    drawPath(outline, fill)
    drawPath(outline, edge, style = Stroke(edgeWidth))
}
