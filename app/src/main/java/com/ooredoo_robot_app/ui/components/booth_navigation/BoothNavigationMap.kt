package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.runtime.State
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import kotlin.math.roundToInt

/** Darkens what is behind a question bubble or a chat sheet. */
internal val BoothScrim = Color(0xB3000000)

private val MapFloor = Color(0xFFEFEFEF)
private val CardBorder = Color(0xFFAAAAAA)
private val CompletedPath = Color(0xFF898989)
private val RemainingPath = Color(0xFF77716E)
private val VisitedGreen = Color(0xFF1F8A50)

/** How far the image is moved up, as a share of the map width, to centre the booths. */
private const val ImageShift = 0.172f

/** The design is drawn for a map this wide, line widths scale from it. */
private const val DesignWidth = 928f

/*
 * The robot marker, outside in: a red range ring, a pale circle, a white circle with a soft shadow
 * and the face. Proportions from the design, in the same units as the booth map.
 */
private const val RangeRingRadius = 54f
private const val RangeHaloRadius = 43f
private const val RangeDiscRadius = 32f
private const val RobotFaceWidth = 40f
private const val RangePulseMillis = 1_800

/* From 0 to 1 over and over, the red ring grows out of the white circle and fades */
@Composable
internal fun rememberRobotPulse(): State<Float> = rememberInfiniteTransition(label = "robotPulse").animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(RangePulseMillis, easing = LinearOutSlowInEasing)),
    label = "robotPulseProgress"
)

internal fun DrawScope.drawRobot(
    face: ImageBitmap,
    at: Offset,
    unit: Float,
    red: Color,
    white: Color,
    pulse: Float
) {
    drawCircle(red.copy(alpha = 0.09f), radius = RangeHaloRadius * unit, center = at)

    // the shadow of the white circle falls slightly below it
    val shadowCentre = at + Offset(0f, 4f * unit)
    val shadowRadius = (RangeDiscRadius + 7f) * unit
    drawCircle(
        Brush.radialGradient(
            0.75f to Color.Black.copy(alpha = 0.14f),
            1f to Color.Transparent,
            center = shadowCentre,
            radius = shadowRadius
        ),
        radius = shadowRadius,
        center = shadowCentre
    )
    drawCircle(white, radius = RangeDiscRadius * unit, center = at)
    val ringRadius = RangeDiscRadius + (RangeRingRadius - RangeDiscRadius) * pulse
    // stays solid for the first half of the way, then fades out
    val ringAlpha = (2f * (1f - pulse)).coerceAtMost(1f)
    drawCircle(red.copy(alpha = ringAlpha), radius = ringRadius * unit, center = at, style = Stroke(width = 1.3f * unit))

    // the face is wider than it is tall
    val width = RobotFaceWidth * unit
    val height = width * face.height / face.width
    drawImage(
        face,
        dstOffset = IntOffset((at.x - width / 2f).roundToInt(), (at.y - height / 2f).roundToInt()),
        dstSize = IntSize(width.roundToInt(), height.roundToInt())
    )
}

/** Small round sign next to the robot, telling why it is not moving. */
enum class MapMarker(val color: Color) {
    Blocked(Color(0xFFFFD100)),
    Cleared(Color(0xFF2EA564)),
    Help(Color(0xFFFFD100)),
    Stopped(Color(0xFF5F5A58))
}

private fun DrawScope.drawMarker(marker: MapMarker, at: Offset, line: Float) {
    fun stroke(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(
        if (marker == MapMarker.Blocked || marker == MapMarker.Help) Color.Black else Color.White,
        at + Offset(x1 * line, y1 * line),
        at + Offset(x2 * line, y2 * line),
        strokeWidth = 4f * line,
        cap = StrokeCap.Round
    )
    drawCircle(marker.color, radius = 19f * line, center = at)
    when (marker) {
        MapMarker.Blocked -> stroke(-7f, 0f, 7f, 0f)
        MapMarker.Cleared -> {
            stroke(-8f, 0f, -2f, 6f)
            stroke(-2f, 6f, 8f, -5f)
        }
        // a headset: band and two ear pieces
        MapMarker.Help -> {
            stroke(-8f, 1f, -6f, -7f)
            stroke(-6f, -7f, 0f, -10f)
            stroke(0f, -10f, 6f, -7f)
            stroke(6f, -7f, 8f, 1f)
            stroke(-8f, 1f, -8f, 6f)
            stroke(8f, 1f, 8f, 6f)
        }
        MapMarker.Stopped -> drawRect(
            Color.White,
            topLeft = at - Offset(6f * line, 6f * line),
            size = Size(12f * line, 12f * line)
        )
    }
}

/**
 * Map shown while guiding: visited booths green, the rest of the route red, the path walked,
 * the current leg and what remains, and the robot. A legend sits underneath.
 *
 * [stops] are destination ids in visiting order. [visitedCount] equal to stops.size means finished.
 * [robotPosition] is in map image pixels; null places it at the last visited booth.
 * [rememberedQuestion] is the topic of a question asked on the way, shown in a bubble by the robot.
 */
@Composable
fun BoothNavigationMap(
    destinations: List<BoothDestination>,
    stops: List<String>,
    visitedCount: Int,
    modifier: Modifier = Modifier,
    robotPosition: Offset? = null,
    rememberedQuestion: String? = null,
    marker: MapMarker? = null,
    dimmed: Boolean = false
) {
    val plain = ImageBitmap.imageResource(R.drawable.img_booth_map_plain)
    val red = ImageBitmap.imageResource(R.drawable.img_booth_map_selected)
    val green = ImageBitmap.imageResource(R.drawable.img_booth_map_visited)
    val robot = ImageBitmap.imageResource(R.drawable.img_obot_marker)
    val textMeasurer = rememberTextMeasurer()
    val primary = OoredooTheme.colors.primary
    val card = OoredooTheme.colors.card
    val pulse = rememberRobotPulse()
    val badgeStyle = MaterialTheme.typography.bodySmall.copy(color = primary, fontWeight = FontWeight.Bold)
    val shape = RoundedCornerShape(OoredooTheme.radius.md)
    val lastVisitedId = stops.getOrNull(visitedCount - 1)
    val robotAt = robotPosition ?: lastVisitedId?.let(::doorOf) ?: RobotStart

    Column(
        modifier = modifier
            .clip(shape)
            .background(OoredooTheme.colors.card)
            .border(2.dp, CardBorder, shape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(MapFloor)
                .clipToBounds()
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val scale = size.width / BoothMapWidth
                val line = size.width / DesignWidth
                val top = -size.width * ImageShift
                fun place(p: Offset) = Offset(p.x * scale, p.y * scale + top)
                val dstSize = IntSize(size.width.roundToInt(), (BoothMapHeight * scale).roundToInt())
                val dstOffset = IntOffset(0, top.roundToInt())
                val route = stops.mapNotNull { id -> destinations.firstOrNull { it.id == id } }

                drawImage(plain, dstOffset = dstOffset, dstSize = dstSize)

                destinations.filter { it.isDrawn }.forEach { station ->
                    val index = stops.indexOf(station.id)
                    val fill = when {
                        index < 0 -> Color.White
                        stopStatus(index, visitedCount) == StopStatus.Visited -> BoothTone.Success.background
                        else -> primary
                    }
                    drawStation(outlinePath(station.outline.map(::place)), fill, CardBorder, 2f * line)
                }

                route.forEachIndexed { index, destination ->
                    if (destination.isDrawn) return@forEachIndexed
                    val outline = Path().apply {
                        destination.outline.map(::place).forEachIndexed { i, p ->
                            if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                        }
                        close()
                    }
                    val image = if (stopStatus(index, visitedCount) == StopStatus.Visited) green else red
                    clipPath(outline) { drawImage(image, dstOffset = dstOffset, dstSize = dstSize) }
                }

                // dashed first, so the walked and current legs are drawn over it
                val dash = PathEffect.dashPathEffect(floatArrayOf(12f * line, 9f * line))
                fun drawLeg(points: List<Offset>, status: StopStatus) {
                    if (points.size < 2) return
                    val onMap = points.map(::place)
                    val path = Path().apply {
                        moveTo(onMap.first().x, onMap.first().y)
                        onMap.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    val stroke = if (status == StopStatus.Pending) {
                        Stroke(width = 6f * line, cap = StrokeCap.Round, pathEffect = dash)
                    } else {
                        Stroke(width = 12f * line, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    }
                    val color = when (status) {
                        StopStatus.Visited -> CompletedPath
                        StopStatus.UpNext -> primary
                        StopStatus.Pending -> RemainingPath
                    }
                    drawPath(path, color, style = stroke)
                }
                for (index in route.indices.reversed()) {
                    val points = legPath(route.getOrNull(index - 1)?.id, route[index].id)
                    val status = stopStatus(index, visitedCount)
                    if (status == StopStatus.UpNext && robotPosition != null) {
                        // red up to the robot, the rest of this leg is still ahead
                        val (driven, ahead) = splitLeg(points, robotPosition)
                        drawLeg(ahead, StopStatus.Pending)
                        drawLeg(driven, StopStatus.UpNext)
                    } else {
                        drawLeg(points, status)
                    }
                }

                route.forEachIndexed { index, destination ->
                    drawCircle(Color.White, radius = 10f * line, center = place(doorOf(destination.id)))

                    val centre = place(destination.badge)
                    val visited = stopStatus(index, visitedCount) == StopStatus.Visited
                    val label = textMeasurer.measure(
                        if (visited) "\u2713" else (index + 1).toString(),
                        if (visited) badgeStyle.copy(color = VisitedGreen) else badgeStyle
                    )
                    drawCircle(Color.White, radius = 17f * line, center = centre)
                    drawText(label, topLeft = centre - Offset(label.size.width / 2f, label.size.height / 2f))
                }

                val at = place(robotAt)
                drawRobot(robot, at, line, primary, card, pulse.value)
                marker?.let { drawMarker(it, at + Offset(39f * line, -40f * line), line) }
            }

            MapLogos(Modifier.padding(start = 30.dp, top = 30.dp))

            if (dimmed) Box(Modifier.fillMaxSize().background(BoothScrim))

            rememberedQuestion?.let { topic ->
                QuestionBubble(
                    topic = topic,
                    // bottom left corner just above the robot, kept inside the map
                    modifier = Modifier.layout { measurable, constraints ->
                        val bubble = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
                        val scale = constraints.maxWidth / BoothMapWidth
                        val x = (robotAt.x * scale).roundToInt()
                        val y = (robotAt.y * scale - constraints.maxWidth * ImageShift).roundToInt()
                        layout(constraints.maxWidth, constraints.maxHeight) {
                            bubble.place(
                                x.coerceIn(0, (constraints.maxWidth - bubble.width).coerceAtLeast(0)),
                                (y - bubble.height - 12.dp.roundToPx()).coerceAtLeast(0)
                            )
                        }
                    }
                )
            }
        }

        Legend(
            showCompleted = visitedCount > 0,
            showRoute = visitedCount < stops.size,
            modifier = if (dimmed) Modifier.drawWithContent { drawContent(); drawRect(BoothScrim) } else Modifier
        )
    }
}

@Composable
private fun Legend(showCompleted: Boolean, showRoute: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = OoredooTheme.spacing.lg, vertical = OoredooTheme.spacing.md),
        horizontalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        if (showRoute) {
            LegendItem(stringResource(R.string.booth_nav_legend_active)) { LegendLine(OoredooTheme.colors.primary) }
        }
        if (showCompleted) {
            LegendItem(stringResource(R.string.booth_nav_legend_completed)) { LegendLine(CompletedPath) }
        }
        if (showRoute) {
            LegendItem(stringResource(R.string.booth_nav_legend_remaining)) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(3) {
                        Box(Modifier.width(8.dp).height(4.dp).background(RemainingPath, RoundedCornerShape(2.dp)))
                    }
                }
            }
        }
        LegendItem(stringResource(R.string.booth_nav_legend_robot)) {
            Box(Modifier.size(14.dp).background(OoredooTheme.colors.onBackground, RoundShape))
        }
    }
}

@Composable
private fun LegendItem(label: String, swatch: @Composable () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.xs)
    ) {
        swatch()
        Text(label, style = MaterialTheme.typography.bodyMedium, color = OoredooTheme.colors.onBackground)
    }
}

@Composable
private fun LegendLine(color: Color) {
    Box(Modifier.width(36.dp).height(8.dp).background(color, RoundedCornerShape(4.dp)))
}

@Preview(name = "1. Going to stop 1", widthDp = 928, heightDp = 615)
@Composable
private fun MapStop1Preview() = NavigationMapSample(visitedCount = 0)

@Preview(name = "2. Going to stop 2", widthDp = 928, heightDp = 615)
@Composable
private fun MapStop2Preview() = NavigationMapSample(visitedCount = 1)

@Preview(name = "3. Going to stop 3", widthDp = 928, heightDp = 615)
@Composable
private fun MapStop3Preview() = NavigationMapSample(visitedCount = 2)

@Preview(name = "4. Going to stop 4", widthDp = 928, heightDp = 615)
@Composable
private fun MapStop4Preview() = NavigationMapSample(visitedCount = 3)

@Preview(name = "5. Tour completed", widthDp = 928, heightDp = 615)
@Composable
private fun MapCompletedPreview() = NavigationMapSample(visitedCount = 4)

@Preview(name = "6. Question remembered", widthDp = 928, heightDp = 615)
@Composable
private fun MapQuestionPreview() {
    Ooredoo_Robot_AppTheme {
        BoothNavigationMap(
            destinations = BoothCatalog.destinations,
            stops = listOf("sovereign_ai", "quantum_safe", "gpu_bar", "qatar_industries"),
            visitedCount = 0,
            robotPosition = Offset(522f, 483f),
            rememberedQuestion = "5G Experience",
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun NavigationMapSample(visitedCount: Int) {
    Ooredoo_Robot_AppTheme {
        BoothNavigationMap(
            destinations = BoothCatalog.destinations,
            stops = listOf("sovereign_ai", "quantum_safe", "gpu_bar", "qatar_industries"),
            visitedCount = visitedCount,
            modifier = Modifier.fillMaxSize()
        )
    }
}
