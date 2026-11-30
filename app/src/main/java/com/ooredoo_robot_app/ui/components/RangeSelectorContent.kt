package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.RangeSliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandRedTint
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.utils.PreviewDimen

/** A quick-select chip under the slider, e.g. "QR 150 – 400" = 150f..400f. */
data class RangePreset(val label: String, val range: ClosedFloatingPointRange<Float>)

private val ThumbSize = 52.dp

/**
 * "Monthly budget" range selector: title, selected range, two-thumb slider with value bubbles,
 * scale labels, "n plans fit" line and preset chips.
 *
 * [range] is the selected range, [onRangeChange] is called while dragging (values snap to [step]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RangeSelectorContent(
    range: ClosedFloatingPointRange<Float>,
    onRangeChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Monthly budget",
    valueRange: ClosedFloatingPointRange<Float> = 100f..800f,
    step: Float = 50f,
    scaleValues: List<Float> = listOf(100f, 300f, 500f, 800f),
    matchingPlansText: String = "3 postpaid plans fit this range",
    presets: List<RangePreset> = listOf(
        RangePreset("Under QR 150", 100f..150f),
        RangePreset("QR 150 – 400", 150f..400f),
        RangePreset("QR 400 – 800", 400f..800f),
        RangePreset("QR 800+", 800f..800f)
    )
) {
    val spacing = OoredooTheme.spacing
    val max = valueRange.endInclusive

    /* "QR 400" or, for the maximum, "QR 800+" */
    fun format(value: Float) = "QR ${value.toInt()}" + if (value >= max) "+" else ""
    fun formatRange() = "QR ${range.start.toInt()} – ${range.endInclusive.toInt()}" + if (range.endInclusive >= max) "+" else ""

    ConstraintLayout(modifier = modifier.fillMaxWidth()) {
        val (titleRef, valueRef, sliderRef, scaleRef, fitRef, presetsRef, dividerRef) = createRefs()

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = Ink,
            modifier = Modifier.constrainAs(titleRef) {
                start.linkTo(parent.start)
                top.linkTo(parent.top)
            }
        )

        Text(
            text = formatRange(),
            style = MaterialTheme.typography.headlineMedium,
            color = BrandRed,
            modifier = Modifier.constrainAs(valueRef) {
                end.linkTo(parent.end)
                baseline.linkTo(titleRef.baseline)
            }
        )

        /* Slider with the value bubbles above the thumbs */
        BoxWithConstraints(
            modifier = Modifier.constrainAs(sliderRef) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                top.linkTo(titleRef.bottom, margin = spacing.md)
                width = Dimension.fillToConstraints
            }
        ) {
            val widthPx = with(androidx.compose.ui.platform.LocalDensity.current) { maxWidth.toPx() }
            val thumbPx = with(androidx.compose.ui.platform.LocalDensity.current) { ThumbSize.toPx() }
            // centre of a thumb for a value (the thumb centre moves between half a thumb from each end)
            fun xOf(value: Float): Float {
                val fraction = (value - valueRange.start) / (max - valueRange.start)
                return thumbPx / 2 + fraction * (widthPx - thumbPx)
            }

            /* Value bubbles */
            Box(modifier = Modifier.fillMaxWidth().height(44.dp)) {
                listOf(range.start, range.endInclusive).forEach { value ->
                    ValueBubble(text = format(value), centerX = xOf(value))
                }
            }

            RangeSlider(
                value = range,
                onValueChange = { newRange ->
                    onRangeChange(newRange.start.snap(step, valueRange)..newRange.endInclusive.snap(step, valueRange))
                },
                valueRange = valueRange,
                steps = ((max - valueRange.start) / step).toInt() - 1,
                modifier = Modifier.padding(top = 52.dp),
                startThumb = { RangeThumb() },
                endThumb = { RangeThumb() },
                track = { state -> RangeTrack(state) }
            )
        }

        /* Scale labels: positioned by value, dark when inside the selected range */
        BoxWithConstraints(
            modifier = Modifier
                .height(32.dp)
                .constrainAs(scaleRef) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(sliderRef.bottom, margin = spacing.xs)
                    width = Dimension.fillToConstraints
                }
        ) {
            val widthPx = with(androidx.compose.ui.platform.LocalDensity.current) { maxWidth.toPx() }
            val thumbPx = with(androidx.compose.ui.platform.LocalDensity.current) { ThumbSize.toPx() }
            scaleValues.forEach { value ->
                val fraction = (value - valueRange.start) / (max - valueRange.start)
                Text(
                    text = format(value),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (value in range) Ink else InkMuted,
                    modifier = Modifier.centeredAt(thumbPx / 2 + fraction * (widthPx - thumbPx))
                )
            }
        }

        /* "n plans fit" line */
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            modifier = Modifier.constrainAs(fitRef) {
                start.linkTo(parent.start)
                top.linkTo(scaleRef.bottom, margin = spacing.md)
            }
        ) {
            // FIXME: replace the Material check with the check icon from Figma
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = BrandRed,
                modifier = Modifier.size(OoredooTheme.sizes.iconSm)
            )
            Text(
                text = matchingPlansText,
                style = MaterialTheme.typography.bodyMedium,
                color = Ink
            )
        }

        /* Preset chips */
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            modifier = Modifier.constrainAs(presetsRef) {
                start.linkTo(parent.start)
                top.linkTo(fitRef.bottom, margin = spacing.md)
            }
        ) {
            presets.forEach { preset ->
                PresetChip(
                    text = preset.label,
                    selected = preset.range.start == range.start && preset.range.endInclusive == range.endInclusive,
                    onClick = { onRangeChange(preset.range) }
                )
            }
        }

        HorizontalDivider(
            color = LineLight,
            modifier = Modifier.constrainAs(dividerRef) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                top.linkTo(presetsRef.bottom, margin = spacing.lg)
                bottom.linkTo(parent.bottom)
                width = Dimension.fillToConstraints
            }
        )
    }
}

/** Rounds [this] to the nearest [step] inside [bounds]. */
private fun Float.snap(step: Float, bounds: ClosedFloatingPointRange<Float>): Float =
    (Math.round((this - bounds.start) / step) * step + bounds.start).coerceIn(bounds.start, bounds.endInclusive)

/** Places the composable with its horizontal centre at [centerX] px, kept inside the parent. */
private fun Modifier.centeredAt(centerX: Float): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
    val x = (centerX - placeable.width / 2).toInt().coerceIn(0, (constraints.maxWidth - placeable.width).coerceAtLeast(0))
    layout(constraints.maxWidth, placeable.height) { placeable.place(x, 0) }
}

/** Dark rounded bubble with the value, centred above a thumb. */
@Composable
private fun ValueBubble(text: String, centerX: Float) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        modifier = Modifier
            .centeredAt(centerX)
            .clip(MaterialTheme.shapes.small)
            .background(Ink)
            .padding(horizontal = OoredooTheme.spacing.md, vertical = OoredooTheme.spacing.xs)
    )
}

/** White circle with a thick red ring and a soft red glow. */
@Composable
private fun RangeThumb() {
    Box(
        modifier = Modifier
            .size(ThumbSize)
            .shadow(12.dp, RoundShape, ambientColor = BrandRed.copy(alpha = 0.4f), spotColor = BrandRed.copy(alpha = 0.4f))
            .clip(RoundShape)
            .background(Color.White)
            .border(6.dp, BrandRed, RoundShape)
    )
}

/** Grey rounded track with the selected part in red. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RangeTrack(state: RangeSliderState) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(ThumbSize)
    ) {
        val thumbPx = ThumbSize.toPx()
        val trackHeight = 14.dp.toPx()
        val top = (size.height - trackHeight) / 2
        val corner = CornerRadius(trackHeight / 2)
        val usable = size.width - thumbPx

        drawRoundRect(LineLight, Offset(0f, top), Size(size.width, trackHeight), corner)
        val activeStart = thumbPx / 2 + state.activeRangeStart * usable
        val activeEnd = thumbPx / 2 + state.activeRangeEnd * usable
        drawRect(BrandRed, Offset(activeStart, top), Size(activeEnd - activeStart, trackHeight))
    }
}

@Composable
private fun PresetChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(OoredooTheme.sizes.button)
            .clip(PillShape)
            .background(if (selected) BrandRedTint else Color.White)
            .border(if (selected) 2.dp else 1.dp, if (selected) BrandRed else LineLight, PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = OoredooTheme.spacing.lg)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = if (selected) BrandRed else Ink
        )
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFFFFF,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun RangeSelectorContentPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        var range by remember { mutableStateOf(150f..400f) }
        RangeSelectorContent(
            range = range,
            onRangeChange = { range = it },
            modifier = Modifier.padding(24.dp)
        )
    }
}
