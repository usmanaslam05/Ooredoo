package com.ooredoo_robot_app.ui.components

import com.ooredoo_robot_app.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.utils.PreviewDimen

/** White pill with a scale icon and "Compare (count)". */
@Composable
fun CompareButton(
    modifier: Modifier = Modifier,
    count: Int = 2,
    onClick: () -> Unit = {}
) {
    val colors = OoredooTheme.colors

    ConstraintLayout(
        modifier = modifier
            .height(OoredooTheme.sizes.iconButton)
            .clip(PillShape)
            .background(colors.surface)
            .border(1.dp, colors.divider, PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = OoredooTheme.spacing.xl)
    ) {
        val (iconRef, textRef) = createRefs()

        // FIXME: replace Home placeholder with the compare (scale) icon from Figma
        Icon(
            imageVector = Icons.Default.Home,
            contentDescription = null,
            tint = colors.onBackground,
            modifier = Modifier
                .size(OoredooTheme.sizes.iconSm)
                .constrainAs(iconRef) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        )

        Text(
            text = stringResource(R.string.compare_button_count, count),
            style = MaterialTheme.typography.titleMedium,
            color = colors.onBackground,
            modifier = Modifier.constrainAs(textRef) {
                start.linkTo(iconRef.end, margin = OoredooTheme.spacing.sm)
                end.linkTo(parent.end)
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
            }
        )
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFF6F4F3,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun CompareButtonPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        CompareButton(modifier = Modifier.padding(24.dp))
    }
}
