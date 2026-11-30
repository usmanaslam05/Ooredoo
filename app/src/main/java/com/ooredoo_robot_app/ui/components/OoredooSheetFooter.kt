package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRedBright
import com.ooredoo_robot_app.core.design_system.theme.Ink
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.utils.PreviewDimen

/**
 * Dark "Tap to speak" pill: red round mic button on the left, title and subtitle next to it.
 */
@Composable
fun OoredooSheetFooter(
    modifier: Modifier = Modifier,
    title: String = "Tap to speak",
    subtitle: String = "Ask anything — your plan stays open",
    onClick: () -> Unit = {}
) {
    val spacing = OoredooTheme.spacing

    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
            .clip(PillShape)
            .background(Ink)
            .clickable(onClick = onClick)
            .padding(spacing.md)
    ) {
        val (micRef, titleRef, subtitleRef) = createRefs()

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(OoredooTheme.sizes.iconButton)
                .clip(RoundShape)
                .background(BrandRedBright)
                .constrainAs(micRef) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        ) {
            // FIXME: replace the Material icon with the microphone icon from Figma
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = "Tap to speak",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.constrainAs(titleRef) {
                start.linkTo(micRef.end, margin = spacing.md)
                end.linkTo(parent.end, margin = spacing.lg)
                top.linkTo(micRef.top)
                bottom.linkTo(subtitleRef.top)
                width = Dimension.fillToConstraints
            }
        )

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.6f),
            modifier = Modifier.constrainAs(subtitleRef) {
                start.linkTo(titleRef.start)
                end.linkTo(titleRef.end)
                top.linkTo(titleRef.bottom)
                bottom.linkTo(micRef.bottom)
                width = Dimension.fillToConstraints
            }
        )
    }
}

@Preview(
    showBackground = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun OoredooSheetFooterPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        OoredooSheetFooter(modifier = Modifier.padding(24.dp))
    }
}
