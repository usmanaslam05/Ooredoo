package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.BrandWhite
import com.ooredoo_robot_app.core.design_system.theme.LineGrey
import com.ooredoo_robot_app.core.design_system.theme.OoredooShapes
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.core.design_system.theme.RubikFamily

/** Tall "Mobile plans" tile (309 x 360 in Figma). */
@Composable
fun MobilePlans(
    title: String? = null,
    subtitle: String? = null,
    modifier: Modifier = Modifier.width(309.dp),
    onClick: (String) -> Unit = {}
) {
    val spacing = OoredooTheme.spacing
    val displayedTitle = title ?: stringResource(R.string.home_mobile_plans_title)
    val displayedSubtitle = subtitle ?: stringResource(R.string.home_mobile_plans_subtitle)

    Box(
        modifier = modifier
            .clip(OoredooShapes.large)
            .background(BrandWhite)
            .border(
                width = 1.dp,
                color = Color(0xFFD4D4D4),
                shape = OoredooShapes.large
            )
            .height(360.dp)
            .clickable(onClick = { onClick(displayedTitle) })
    ) {

//        // Background Image
//        Image(
//            painter = painterResource(R.drawable.mobile_plans_bg),
//            contentDescription = null,
//            modifier = Modifier.fillMaxSize(),
//            contentScale = ContentScale.Crop
//        )

        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
                .padding(spacing.md)
        ) {

            val (
                watermark,
                signalChip,
                arrowButton,
                titleText,
                subtitleText
            ) = createRefs()

            // Big faded "5G" watermark
//            Text(
//                text = stringResource(R.string.home_mobile_plans_network_mark),
//                style = MaterialTheme.typography.displayLarge.copy(
//                    fontSize = 150.sp,
//                    lineHeight = 150.sp
//                ),
//                color = Color.White.copy(alpha = 0.15f),
//                modifier = Modifier.constrainAs(watermark) {
//                    centerTo(parent)
//                    top.linkTo(parent.top, margin = spacing.xxl)
//                }
//            )

            // Signal chip
//            Box(
//                modifier = Modifier.constrainAs(signalChip) {
//                    top.linkTo(parent.top)
//                    start.linkTo(parent.start)
//                }
//            ){
//                SignalChip()
//            }

            Icon(
                modifier = Modifier.constrainAs(signalChip) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                },
                painter = painterResource(R.drawable.ic_sim),
                contentDescription = "",
                tint = Color.Unspecified
            )

            // Arrow button
            Box(
                modifier = Modifier
                    .size(OoredooTheme.sizes.iconButtonSmall)
//                    .clip(CircleShape)
//                    .background(Color.White)
                    .constrainAs(arrowButton) {
                        bottom.linkTo(parent.bottom)
                        end.linkTo(parent.end)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_right_arrow),
                    contentDescription = null,
                )
            }

            // Title
            Text(
                text = displayedTitle,
                style = TextStyle(
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 48.sp,
                    lineHeight = 48.sp,
                    letterSpacing = (-0.48).sp
                ),
                color = Color(0xFF221E20),
                modifier = Modifier.constrainAs(titleText) {
                    start.linkTo(parent.start, margin = spacing.xs)
                    end.linkTo(parent.end)
                    bottom.linkTo(parent.bottom, margin = spacing.xs)
                    width = Dimension.fillToConstraints
                }
            )

//            // Subtitle
//            Text(
//                text = displayedSubtitle,
//                style = MaterialTheme.typography.bodySmall,
//                color = Color.White.copy(alpha = 0.8f),
//                modifier = Modifier.constrainAs(subtitleText) {
//                    start.linkTo(parent.start, margin = spacing.xs)
//                    bottom.linkTo(parent.bottom, margin = spacing.xs)
//                }
//            )
        }
    }
}

//@Composable
//fun MobilePlans(
//    title: String = "Postpaid\nPlans",
//    subtitle: String = "Shahry, prepaid, 5G",
//    modifier: Modifier = Modifier.width(309.dp), // pass a weight / fillMaxWidth to make it flexible
//    onClick: () -> Unit = {}
//)
//{
//    val spacing = OoredooTheme.spacing
//    val shape = RoundedCornerShape(OoredooTheme.radius.lg)
//
//    Box(
//        modifier = modifier
//            .height(360.dp)
//            .clip(OoredooShapes.extraLarge)
////            .background(
////                Brush.linearGradient(
////                    0.0f to Color(0xFFFF4A2A),
////                    0.5f to BrandRed,
////                    1.0f to Color(0xFF8A1030)
////                )
////            )
//            .clickable(onClick = onClick)
//    )
//    {
//
//        // Image
//        Image(
//            painter = painterResource(R.drawable.mobile_plans_bg),
//            contentDescription = "",
//            modifier = Modifier.fillMaxSize()
//        )
//
//        // Big faded "5G" watermark
//        Text(
//            text = "5G",
//            style = MaterialTheme.typography.displayLarge.copy(
//                fontSize = 150.sp,
//                lineHeight = 150.sp
//            ),
//            color = Color.White.copy(alpha = 0.15f),
//            modifier = Modifier
//                .align(Alignment.Center)
//                .padding(top = spacing.xxl)
//        )
//
//        // Top row: signal chip + arrow button
//        Row(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(spacing.md),
//            horizontalArrangement = Arrangement.SpaceBetween,
//            verticalAlignment = Alignment.Top
//        ) {
//            SignalChip()
//
//            Box(
//                modifier = Modifier
//                    .size(OoredooTheme.sizes.iconButtonSmall)
//                    .clip(CircleShape)
//                    .background(Color.White),
//                contentAlignment = Alignment.Center
//            ) {
//                Icon(
//                    painter = painterResource(R.drawable.ic_right_arrow),
//                    contentDescription = null,
//                    tint = Color.Unspecified
//                )
//            }
//        }
//
//        // Title + subtitle at the bottom
//        Column(
//            modifier = Modifier
//                .align(Alignment.BottomStart)
//                .padding(start = spacing.lg, end = spacing.md, bottom = spacing.lg)
//        ) {
//            Text(
//                text = title,
//                style = MaterialTheme.typography.headlineLarge,
//                color = Color.White
//            )
//            Spacer(Modifier.height(spacing.xs))
//            Text(
//                text = subtitle,
//                style = MaterialTheme.typography.bodySmall,
//                color = Color.White.copy(alpha = 0.8f)
//            )
//        }
//    }
//}

/** Translucent rounded chip with four rising signal bars. */
@Composable
private fun SignalChip() {
    Box(
        modifier = Modifier
            .size(OoredooTheme.sizes.iconButtonSmall)
            .clip(RoundedCornerShape(OoredooTheme.radius.sm))
            .background(Color.White.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            listOf(8.dp, 14.dp, 20.dp, 26.dp).forEach { barHeight ->
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(barHeight)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F4F3)
@Composable
fun MobilePlansPreview() {
    Ooredoo_Robot_AppTheme {
        MobilePlans()
    }
}
