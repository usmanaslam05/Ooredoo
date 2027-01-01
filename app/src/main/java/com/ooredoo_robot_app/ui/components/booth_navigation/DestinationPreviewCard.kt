package com.ooredoo_robot_app.ui.components.booth_navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.TabTextColor
import com.ooredoo_robot_app.core.design_system.theme.White

/** The category tag sticks out of the card's top edge by this much. */
private val BadgeOverlap = 14.dp
private val ButtonMinWidth = 286.dp

/**
 * Compact preview of the tapped destination, over the bottom of the map.
 * [footer] is the strip with the stops already selected, joined to the bottom of the card.
 */
@Composable
fun DestinationPreviewCard(
    destination: BoothDestination,
    isAdded: Boolean,
    onAddClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onDetailsClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
    footer: (@Composable () -> Unit)? = null,
    /** The robot is known to stand at this destination. */
    isHere: Boolean = false
) {
    val colors = OoredooTheme.colors
    val spacing = OoredooTheme.spacing
    val shape = RoundedCornerShape(BoothCardRadius)
    val category = destination.categoryRes

    Box(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .padding(top = if (category != null) BadgeOverlap else 0.dp)
                .fillMaxWidth()
                .clip(shape)
                .background(colors.card)
                .border(OoredooTheme.sizes.divider, BoothStripBorder, shape)
                // taps on the card must not reach the map underneath
                .pointerInput(Unit) { detectTapGestures() }
        ) {
            ConstraintLayout(modifier = Modifier.fillMaxWidth()) {
                val (details, close) = createRefs()

                Column(
                    modifier = Modifier
                        .constrainAs(details) {
                            top.linkTo(parent.top)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            width = Dimension.fillToConstraints
                        }
                        .padding(
                            start = 36.dp,
                            end = 36.dp,
                            top = if (category != null) 54.dp else 36.dp,
                            bottom = if (footer != null) spacing.lg else 40.dp
                        )
                ) {
                    Text(
                        text = stringResource(destination.nameRes),
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.onBackground,
                        modifier = Modifier.padding(end = spacing.huge)
                    )
                    Text(
                        text = stringResource(destination.descriptionRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onBackgroundMuted,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    if (isHere) {
                        BoothStatusPill(
                            text = stringResource(R.string.booth_already_here),
                            tone = BoothTone.Success,
                            showCheck = true,
                            modifier = Modifier.padding(top = spacing.md)
                        )
                    }
                    Spacer(Modifier.height(spacing.xl))
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        val buttonModifier = Modifier.widthIn(min = ButtonMinWidth)
                        if (isAdded) {
                            BoothButton(stringResource(R.string.booth_remove_from_route), onRemoveClick, buttonModifier, outlined = true)
                        } else {
                            BoothButton(stringResource(R.string.booth_add_to_route), onAddClick, buttonModifier, icon = Icons.Default.Add)
                        }
                        BoothButton(stringResource(R.string.booth_view_details), onDetailsClick, buttonModifier, outlined = true)
                    }
                }

                BoothCloseButton(
                    onClick = onCloseClick,
                    modifier = Modifier.constrainAs(close) {
                        top.linkTo(parent.top, margin = 12.dp)
                        end.linkTo(parent.end, margin = 20.dp)
                    }
                )
            }
            footer?.invoke()
        }

        category?.let {
            CategoryBadge(stringResource(it), Modifier.padding(start = 36.dp))
        }
    }
}

/** Blue category tag, e.g. "B2B PARTNERSHIPS". */
@Composable
fun CategoryBadge(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 18.sp, lineHeight = 24.sp, letterSpacing = 0.sp),
        color = White,
        modifier = modifier
            .clip(RoundedCornerShape(OoredooTheme.spacing.sm))
            .background(TabTextColor)
            .padding(OoredooTheme.spacing.sm)
    )
}
