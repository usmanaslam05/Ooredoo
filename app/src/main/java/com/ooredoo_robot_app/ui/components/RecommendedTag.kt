package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ConstraintLayout
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.utils.PreviewDimen

/** Red pill with a white star and the "Recommended" text. */
@Composable
fun RecommendedTag(
    modifier: Modifier = Modifier,
    text: String = "Recommended"
) {
    ConstraintLayout(
        modifier = modifier
            .wrapContentHeight()
            .clip(PillShape)
            .background(BrandRed)
            .padding(vertical = OoredooTheme.spacing.xs, horizontal = OoredooTheme.spacing.lg)
    ) {
        val (iconRef, textRef) = createRefs()

        // FIXME: replace the Material star with the star icon from Figma
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .size(OoredooTheme.sizes.iconSm)
                .zIndex(1f)
                .constrainAs(iconRef) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        )

        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
            modifier = Modifier.zIndex(1f).constrainAs(textRef) {
                start.linkTo(iconRef.end, margin = OoredooTheme.spacing.xs)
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
fun RecommendedTagPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        RecommendedTag(
//            modifier = Modifier.padding(24.dp)
        )
    }
}
