package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.InkMuted
import com.ooredoo_robot_app.core.design_system.theme.LineLight
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.utils.PreviewDimen

private val CheckBoxCardShape = RoundedCornerShape(40.dp)
private val CheckBoxShape = RoundedCornerShape(12.dp)

/** Data for one [OoredooCheckBox] in the [OoredooCheckBoxGrid]. [id] must be unique. */
data class CheckBoxItem(
    val id: String,
    val title: String,
    val subtitle: String
)

/**
 * Selectable card: check box on the left, title and subtitle next to it.
 * Selected = soft red background, red border and a red filled check box.
 */
@Composable
fun OoredooCheckBox(
    title: String,
    subtitle: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit = {}
) {
    val spacing = OoredooTheme.spacing

    ConstraintLayout(
        modifier = modifier
            .heightIn(min = 112.dp)
            .clip(CheckBoxCardShape)
            .background(if (checked) BrandRed.copy(alpha = 0.06f) else Color.White)
            .border(2.dp, if (checked) BrandRed else LineLight, CheckBoxCardShape)
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
            .padding(horizontal = spacing.lg, vertical = spacing.md)
    ) {
        val (boxRef, titleRef, subtitleRef) = createRefs()

        /* Check box: red with a white check when selected, grey outline when not */
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CheckBoxShape)
                .background(if (checked) BrandRed else Color.White)
                .border(2.dp, if (checked) BrandRed else Ink.copy(alpha = 0.25f), CheckBoxShape)
                .constrainAs(boxRef) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        ) {
            if (checked) {
                // FIXME: replace the Material check with the check icon from Figma
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
            modifier = Modifier.constrainAs(titleRef) {
                start.linkTo(boxRef.end, margin = spacing.md)
                end.linkTo(parent.end)
                top.linkTo(parent.top)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            modifier = Modifier.constrainAs(subtitleRef) {
                start.linkTo(titleRef.start)
                end.linkTo(parent.end)
                top.linkTo(titleRef.bottom, margin = spacing.xs)
                bottom.linkTo(parent.bottom)
                width = Dimension.fillToConstraints
            }
        )
    }
}

/**
 * Multi-select list of [OoredooCheckBox]es: 2 columns, scrolls vertically.
 * [selectedIds] holds the ids of the checked items, [onToggle] is called when one is tapped.
 */
@Composable
fun OoredooCheckBoxGrid(
    items: List<CheckBoxItem>,
    selectedIds: Set<String>,
    modifier: Modifier = Modifier,
    columns: Int = 2,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onToggle: (CheckBoxItem) -> Unit = {}
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(OoredooTheme.spacing.md)
    ) {
        items(items, key = { it.id }) { item ->
            OoredooCheckBox(
                title = item.title,
                subtitle = item.subtitle,
                checked = item.id in selectedIds,
                modifier = Modifier.fillMaxWidth(),
                onCheckedChange = { onToggle(item) }
            )
        }
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFF6F4F3,
    name = PreviewDimen.name, device = PreviewDimen.device
)
@Composable
fun OoredooCheckBoxPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        // FIXME: replace with the options returned by the API
        val items = listOf(
            CheckBoxItem("video", "Streaming video", "Netflix, YouTube, TikTok"),
            CheckBoxItem("social", "Social media", "Instagram, TikTok, Snapchat"),
            CheckBoxItem("gaming", "Gaming", "Online & cloud gaming"),
            CheckBoxItem("work", "Work & calls", "Video calls, hotspot"),
            CheckBoxItem("travel", "Travel abroad", "Roaming data & calls"),
            CheckBoxItem("calls", "Mostly calls & chat", "Light data use")
        )
        var selected by remember { mutableStateOf(setOf("video", "travel")) }

        OoredooCheckBoxGrid(
            items = items,
            selectedIds = selected,
            onToggle = { item ->
                selected = if (item.id in selected) selected - item.id else selected + item.id
            },
            contentPadding = PaddingValues(24.dp)
        )
    }
}
