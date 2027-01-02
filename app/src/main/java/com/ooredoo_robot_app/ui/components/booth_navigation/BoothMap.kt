package com.ooredoo_robot_app.ui.components.booth_navigation

import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.LineGrey
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import kotlin.math.roundToInt

private const val MinZoom = 1f
private const val MaxZoom = 2.5f
private const val ZoomStep = 0.25f

/** Matches the floor colour of the map image, fills what the image does not cover. */
private val MapFloor = Color(0xFFEFEFEF)

/**
 * Booth map with the logos, zoom buttons and list button on top.
 * The map is a placeholder image until the real 3D map is supplied: a booth is highlighted by
 * drawing the red version of the image inside its outline.
 */
/**
 * The robot marker of the map, and what the dev build needs to set it by hand.
 * [position] is in map image pixels, null = unknown, no marker. While [onMapPoint] is set,
 * a tap reports the point instead of selecting a booth.
 */
data class MapLocation(
    val position: Offset? = null,
    val buttonLabel: String? = null,
    val onButtonClick: () -> Unit = {},
    val moveLabel: String? = null,
    val onMoveClick: () -> Unit = {},
    val onMapPoint: ((Offset) -> Unit)? = null
)

/** The pictures of the map. */
class BoothMapImages(
    val normal: ImageBitmap,
    val highlighted: ImageBitmap,
    val visited: ImageBitmap,
    val robot: ImageBitmap
)

/** Null when the map cannot be loaded, the destinations are then offered as a list only. */
@Composable
fun rememberBoothMapImages(): BoothMapImages? {
    val resources = LocalContext.current.resources
    return remember(resources) {
        fun load(id: Int) = ImageBitmap.imageResource(resources, id)
        runCatching {
            BoothMapImages(
                normal = load(R.drawable.img_booth_map),
                highlighted = load(R.drawable.img_booth_map_selected),
                visited = load(R.drawable.img_booth_map_visited),
                robot = load(R.drawable.img_booth_obot)
            )
        }.onFailure { Log.e("BoothMap", "The booth map cannot be loaded", it) }.getOrNull()
    }
}

@Composable
fun BoothMap(
    images: BoothMapImages,
    destinations: List<BoothDestination>,
    previewId: String?,
    route: List<String>,
    onDestinationClick: (String) -> Unit,
    onListClick: () -> Unit,
    onZoomClick: (zoomIn: Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
    location: MapLocation = MapLocation(),
    highlightedIds: List<String> = emptyList(),
    visitedIds: List<String> = emptyList(),
    blockedId: String? = null
) {
    val primary = OoredooTheme.colors.primary
    val previewEdge = OoredooTheme.colors.onBackground
    val onMapPoint by rememberUpdatedState(location.onMapPoint)
    var zoom by remember { mutableFloatStateOf(MinZoom) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val onClick by rememberUpdatedState(onDestinationClick)
    val textMeasurer = rememberTextMeasurer()
    val badgeStyle = MaterialTheme.typography.labelSmall.copy(
        color = OoredooTheme.colors.primary, fontWeight = FontWeight.Bold
    )
    val shape = RoundedCornerShape(OoredooTheme.radius.md)

    ConstraintLayout(
        modifier = modifier
            .clip(shape)
            .background(MapFloor)
            .border(OoredooTheme.sizes.divider, LineLight, shape)
    ) {
        val (mapRef, logosRef, controlsRef) = createRefs()

        Box(
            modifier = Modifier
                .constrainAs(mapRef) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
                // pinch to zoom, drag to move while zoomed in
                .pointerInput(Unit) {
                    detectTransformGestures { _, drag, gestureZoom, _ ->
                        zoom = (zoom * gestureZoom).coerceIn(MinZoom, MaxZoom)
                        val maxX = size.width * (zoom - 1f) / 2f
                        val maxY = size.height * (zoom - 1f) / 2f
                        val moved = pan + drag
                        pan = Offset(moved.x.coerceIn(-maxX, maxX), moved.y.coerceIn(-maxY, maxY))
                    }
                }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        translationX = pan.x
                        translationY = pan.y
                    }
                    .pointerInput(destinations) {
                        detectTapGestures { tap ->
                            val point = toImagePoint(tap, size.width.toFloat(), size.height.toFloat())
                            val pick = onMapPoint
                            if (pick != null) pick(point)
                            else destinations.firstOrNull { point.isInside(it.outline) }?.let { onClick(it.id) }
                        }
                    }
            ) {
                val scale = size.width / BoothMapWidth
                val top = mapTop(size.width, size.height)
                fun place(p: Offset) = Offset(p.x * scale, p.y * scale + top)
                val dstSize = IntSize(size.width.roundToInt(), (BoothMapHeight * scale).roundToInt())
                val dstOffset = IntOffset(0, top.roundToInt())

                drawImage(images.normal, dstOffset = dstOffset, dstSize = dstSize)

                // obstructed, then visited, then previewed or selected
                destinations.forEach { destination ->
                    val id = destination.id
                    val isBlocked = id == blockedId
                    val isVisited = id in visitedIds
                    val isMarked = id == previewId || id in route || id in highlightedIds
                    val path = outlinePath(destination.outline.map(::place))
                    if (destination.isDrawn) {
                        val fill = when {
                            isBlocked -> BoothTone.Warning.background
                            isVisited -> BoothTone.Success.background
                            isMarked -> primary
                            else -> Color.White
                        }
                        drawStation(path, fill, LineGrey, 2f * scale)
                    } else if (isBlocked) {
                        drawStation(path, BoothTone.Warning.background, BoothTone.Warning.content, 2f * scale)
                    } else if (isVisited || isMarked) {
                        val image = if (isVisited) images.visited else images.highlighted
                        clipPath(path) { drawImage(image, dstOffset = dstOffset, dstSize = dstSize) }
                    }
                    // tells the previewed one from those already selected
                    if (id == previewId) drawPath(path, previewEdge, style = Stroke(4f * scale))
                }

                // planned connections, in stop order
                val stops = route.mapNotNull { id -> destinations.firstOrNull { it.id == id } }
                val dash = PathEffect.dashPathEffect(floatArrayOf(12f * scale, 8f * scale))
                stops.zipWithNext { from, to ->
                    drawLine(LineGrey, place(from.badge), place(to.badge), strokeWidth = 3f * scale, pathEffect = dash)
                }

                stops.forEachIndexed { index, destination ->
                    val centre = place(destination.badge)
                    val number = when {
                        destination.id == blockedId ->
                            textMeasurer.measure("!", badgeStyle.copy(color = BoothTone.Warning.content))
                        destination.id in visitedIds ->
                            textMeasurer.measure("\u2713", badgeStyle.copy(color = BoothTone.Success.content))
                        else -> textMeasurer.measure((index + 1).toString(), badgeStyle)
                    }
                    drawCircle(Color.White, radius = 17f * scale, center = centre)
                    drawText(number, topLeft = centre - Offset(number.size.width / 2f, number.size.height / 2f))
                }

                // an unknown location is not shown
                location.position?.let { position ->
                    val at = place(position)
                    val robotSize = (72f * scale).roundToInt()
                    drawImage(
                        images.robot,
                        dstOffset = IntOffset((at.x - robotSize / 2f).roundToInt(), (at.y - robotSize / 2f).roundToInt()),
                        dstSize = IntSize(robotSize, robotSize)
                    )
                }
            }
        }

        MapLogos(
            modifier = Modifier.constrainAs(logosRef) {
                top.linkTo(parent.top, margin = 24.dp)
                start.linkTo(parent.start, margin = 36.dp)
            }
        )

        location.buttonLabel?.let { label ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm),
                modifier = Modifier.constrainAs(createRef()) {
                    bottom.linkTo(parent.bottom, margin = 24.dp)
                    start.linkTo(parent.start, margin = 36.dp)
                }
            ) {
                BoothButton(label, location.onButtonClick, compact = true)
                location.moveLabel?.let { BoothButton(it, location.onMoveClick, outlined = true, compact = true) }
            }
        }

        Column(
            modifier = Modifier.constrainAs(controlsRef) {
                top.linkTo(parent.top, margin = 24.dp)
                end.linkTo(parent.end, margin = 36.dp)
            },
            verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm)
        ) {
            MapButton(onClick = {
                zoom = (zoom + ZoomStep).coerceAtMost(MaxZoom)
                onZoomClick(true)
            }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.booth_zoom_in))
            }
            MapButton(onClick = {
                zoom = (zoom - ZoomStep).coerceAtLeast(MinZoom)
                if (zoom == MinZoom) pan = Offset.Zero
                onZoomClick(false)
            }) {
                // the core icon set has no "minus"
                val label = stringResource(R.string.booth_zoom_out)
                Box(
                    Modifier
                        .semantics { contentDescription = label }
                        .width(OoredooTheme.spacing.lg)
                        .height(OoredooTheme.spacing.xxs)
                        .background(OoredooTheme.colors.onBackground)
                )
            }
            MapButton(onClick = onListClick) {
                Icon(Icons.AutoMirrored.Filled.List, contentDescription = stringResource(R.string.booth_list_view))
            }
        }
    }
}

@Composable
internal fun MapLogos(modifier: Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.sm)
    ) {
        Box(
            modifier = Modifier
                .clip(PillShape)
                .background(Color.White)
                .padding(horizontal = OoredooTheme.spacing.md, vertical = OoredooTheme.spacing.sm)
        ) {
            Icon(
                painter = painterResource(R.drawable.ooredoo_logo),
                contentDescription = stringResource(R.string.header_ooredoo_logo_description),
                tint = OoredooTheme.colors.primary,
                modifier = Modifier.width(OoredooTheme.sizes.logoWidth / 3)
            )
        }
        // FIXME: cut from the mock-up, replace with the official Web Summit logo asset
        Image(
            painter = painterResource(R.drawable.logo_web_summit),
            contentDescription = stringResource(R.string.booth_web_summit_logo),
            modifier = Modifier.height(OoredooTheme.sizes.iconButtonSmall)
        )
    }
}

@Composable
private fun MapButton(onClick: () -> Unit, icon: @Composable () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(OoredooTheme.sizes.iconButtonSmall)
            .shadow(OoredooTheme.spacing.xxs, RoundShape)
            .background(Color.White, RoundShape)
            .clickable(onClick = onClick)
    ) { icon() }
}

/** Image top edge: when the area is shorter than the image, mostly the empty top part is cut off. */
private fun mapTop(width: Float, height: Float): Float {
    val spare = height - BoothMapHeight * width / BoothMapWidth
    return if (spare < 0f) spare * 0.75f else 0f
}

private fun toImagePoint(point: Offset, width: Float, height: Float): Offset {
    val scale = width / BoothMapWidth
    return Offset(point.x / scale, (point.y - mapTop(width, height)) / scale)
}

/** Ray casting point in polygon test. */
private fun Offset.isInside(polygon: List<Offset>): Boolean {
    var inside = false
    var j = polygon.lastIndex
    for (i in polygon.indices) {
        val a = polygon[i]
        val b = polygon[j]
        if ((a.y > y) != (b.y > y) && x < (b.x - a.x) * (y - a.y) / (b.y - a.y) + a.x) inside = !inside
        j = i
    }
    return inside
}
