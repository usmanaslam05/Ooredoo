package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.compose.ui.draw.clipToBounds
import com.ooredoo_robot_app.core.design_system.theme.HomeBackgroundColor
import com.ooredoo_robot_app.utils.PreviewDimen

@Composable
fun ProductServicesEnquiries(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit = {}
){
    Box(
        modifier = Modifier.fillMaxSize()
            .background(HomeBackgroundColor)
    ){
        // Glow behind everything: 960 x 960 at (420, -340) in Figma, so it bleeds off the top-right
        RadialGradientDecoration(
            modifier = Modifier.offset(x = 420.dp, y = (-340).dp)
        )

        Column(modifier = Modifier.fillMaxSize()){
            OoredooHeader()
            ProductServicesEnquiriesContent(
                title = title,
                subtitle = subtitle,
                modifier = Modifier.weight(1f),
                content = content
            )
        }
    }
}

@Composable
fun ProductServicesEnquiriesContent(
    modifier: Modifier = Modifier,
    backLabel: String = "Home",
    title: String = "All Plans & Services",
    subtitle: String = "Plans, devices and more — for you or your business.",
    onBack: () -> Unit = {},
    // Dynamic body: fills the space under the subtitle. Not scrollable, it must fit.
    content: @Composable () -> Unit = {}
) {
    val spacing = OoredooTheme.spacing
    val colors = OoredooTheme.colors

    ConstraintLayout(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.lg)
    ) {
        val (backLink, titleText, subtitleText, body) = createRefs()

        // Back link
        Row(
            modifier = Modifier
                .constrainAs(backLink) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                }
                .clickable(onClick = onBack)
                .padding(vertical = spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = colors.onBackgroundMuted,
                modifier = Modifier.size(OoredooTheme.sizes.iconSm)
            )
            Text(
                text = backLabel,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onBackgroundMuted
            )
        }

        // Title
        Text(
            text = title,
            style = MaterialTheme.typography.displayMedium,
            color = colors.onBackground,
            modifier = Modifier.constrainAs(titleText) {
                start.linkTo(parent.start)
                top.linkTo(backLink.bottom, margin = spacing.xs)
            }
        )

        // Subtitle
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onBackgroundMuted,
            modifier = Modifier.constrainAs(subtitleText) {
                start.linkTo(parent.start)
                top.linkTo(titleText.bottom, margin = spacing.xs)
            }
        )

        // Dynamic body: takes all the remaining height, clipped (no scrolling)
        Box(
            modifier = Modifier
                .constrainAs(body) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(subtitleText.bottom, margin = spacing.lg)
                    bottom.linkTo(parent.bottom)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
                .clipToBounds()
        ) {
            content()
        }
    }
}

@Preview(
    showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun ProductServicesEnquiriesPreview(){
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        ProductServicesEnquiries(
            title = "All Plans & Services",
            subtitle = "Plans, devices and more — for you or your business."
        )
    }
}