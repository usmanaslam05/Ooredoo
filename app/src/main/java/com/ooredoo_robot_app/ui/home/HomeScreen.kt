package com.ooredoo_robot_app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Spacer
import com.ooredoo_robot_app.ui.components.OoredooFooter
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.ui.res.painterResource
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.ui.components.SummitLayout
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import com.ooredoo_robot_app.ui.components.CategoryTile
import com.ooredoo_robot_app.ui.components.CategoryTileStyle
import com.ooredoo_robot_app.ui.components.MobilePlans
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.designSize
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.compose.foundation.layout.height
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.HomeBackgroundColor
import com.ooredoo_robot_app.ui.components.HomeScreenPromotionContent
import com.ooredoo_robot_app.ui.components.ObotIcon
import com.ooredoo_robot_app.ui.components.AppLanguages
import com.ooredoo_robot_app.ui.components.OoredooHeader
import com.ooredoo_robot_app.ui.components.RadialGradientDecoration
import com.ooredoo_robot_app.ui.components.ScreenActionButton
import com.ooredoo_robot_app.ui.components.SimpleScreenLayout
import com.ooredoo_robot_app.utils.PreviewDimen


@Composable
fun HomeScreen(
    onOpenPlans: () -> Unit = {},
    onOpenAllServices: () -> Unit = {},
    onOpenBooths: () -> Unit = {},
    onHomeClick: () -> Unit = {}
){
    Box(
        modifier = Modifier.fillMaxSize()
            .background(HomeBackgroundColor)
    ){
        // Glow behind everything: 960 x 960 at (420, -340) in Figma, so it bleeds off the top-right
        RadialGradientDecoration(
            modifier = Modifier.offset(x = 420.dp, y = (-340).dp)
        )

        ConstraintLayout(modifier = Modifier.fillMaxSize()) {
            val (headerRef, contentRef, footerRef) = createRefs()

            OoredooHeader(
                showVenue = false,
                showHomeButton = true,
                onHomeClick = onHomeClick,
                selectedLanguage = AppLanguages.English,
                modifier = Modifier.constrainAs(headerRef) {
                    top.linkTo(parent.top, margin = 50.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
            )

            // Fills the space between the header and the footer
            HomeScreenContent(
                onOpenPlans = onOpenPlans,
                onOpenAllServices = onOpenAllServices,
                onOpenBooths = onOpenBooths,
                modifier = Modifier.constrainAs(contentRef) {
                    top.linkTo(headerRef.bottom, margin = OoredooTheme.spacing.xxl)
                    bottom.linkTo(footerRef.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
            )

            OoredooFooter(
                modifier = Modifier
                    .padding(horizontal = OoredooTheme.spacing.screenHorizontal)
                    .constrainAs(footerRef) {
                        bottom.linkTo(parent.bottom, margin = 50.dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    }
            )
        }
    }
}

// category tiles fill the width of their column
private val TileModifier = Modifier.fillMaxWidth().height(170.dp)

@Composable
private fun HomeScreenContent(
    onOpenPlans: () -> Unit,
    onOpenAllServices: () -> Unit,
    onOpenBooths: () -> Unit,
    modifier: Modifier = Modifier
){
    val spacing = OoredooTheme.spacing
    val colors = OoredooTheme.colors

    ConstraintLayout(
        modifier = modifier
            .padding(horizontal = spacing.screenHorizontal)
    ){
        val (
            greeting,
            subtitle,
            icon,
            promotionHomeScreenConstraint,
            categoryTitle,
            categoryGrid,
            summitTitle,
            summitCards
        ) = createRefs()



        // Eyebrow
        Text(
            text = "GOOD MORNING",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
            color = colors.primary,
            modifier = Modifier.constrainAs(greeting) {
                start.linkTo(parent.start)
                top.linkTo(parent.top, margin = spacing.huge)
            }
        )

        // Headline: black line + red line
        Text(
            text = buildAnnotatedString {
                append("What can I help you\n")
                withStyle(SpanStyle(color = colors.primary)) {
                    append("discover today?")
                }
            },
            style = MaterialTheme.typography.displayMedium,
            color = colors.onBackground,
            modifier = Modifier.constrainAs(subtitle) {
                start.linkTo(parent.start)
                top.linkTo(greeting.bottom, margin = spacing.xs)
            }
        )

        // obot avatar: 150 x 150 on the 21.5" tablet (1080 px wide), scaled by screen width (see designSize)
        Box(
            modifier = Modifier
                .size(designSize(200f))
                .constrainAs(icon) {
                    end.linkTo(parent.end)
                    top.linkTo(subtitle.top, margin = spacing.lg)
                    bottom.linkTo(subtitle.bottom, margin = spacing.lg)
                }
        ){
            ObotIcon(modifier = Modifier.fillMaxSize())
        }

        /* Promotional Content */
        Box(
            modifier = Modifier.constrainAs(
                promotionHomeScreenConstraint
            ){
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                top.linkTo(subtitle.bottom, margin = spacing.xl)
                width = Dimension.fillToConstraints
            }
        ){
            HomeScreenPromotionContent(onViewOfferClick = onOpenPlans)
        }
        /* Promotional Content */

        /* Browse by category. */
        Text(
            text = "Browse by category",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.onBackground,
            modifier = Modifier.constrainAs(categoryTitle) {
                start.linkTo(parent.start)
                bottom.linkTo(categoryGrid.top, margin = spacing.xl)
            }
        )

        // Widths are weights (design widths 309 / 289 / 289), so the row fills the screen width
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.constrainAs(categoryGrid) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                top.linkTo(promotionHomeScreenConstraint.bottom, margin = spacing.md)
                bottom.linkTo(summitCards.top, margin = spacing.md)
                width = Dimension.fillToConstraints
            }
        ) {
            MobilePlans(modifier = Modifier.weight(309f), onClick = onOpenPlans)

            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.weight(289f)
            ) {
                CategoryTile(
                    title = "Home internet",
                    onClick = onOpenPlans,
                    modifier = TileModifier,
                    icon = Icons.Filled.Home,
                    style = CategoryTileStyle.Dark
                )
                CategoryTile(
                    title = "Prepaid Plans",
                    onClick = onOpenPlans,
                    modifier = TileModifier,
                    icon = Icons.Filled.Call,
                    style = CategoryTileStyle.Light
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.weight(289f)
            ) {
                CategoryTile(
                    title = "Business",
                    onClick = onOpenPlans,
                    modifier = TileModifier,
                    icon = Icons.Filled.AccountBox,
                    style = CategoryTileStyle.Tinted
                )
                CategoryTile(
                    title = "View all services",
                    onClick = onOpenAllServices,
                    modifier = TileModifier,
                    icon = Icons.Filled.Menu,
                    style = CategoryTileStyle.Light
                )
            }
        }

        /* Browse by category. */

        /* At the summit */
        Text(
            text = "At the summit",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.onBackground,
            modifier = Modifier.constrainAs(summitTitle) {
                start.linkTo(parent.start)
                // sits right above the cards, which are pinned to the bottom of the content area
                bottom.linkTo(summitCards.top, margin = spacing.md)
            }
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.constrainAs(summitCards) {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
                // pinned to the bottom of the content area, so they never go under the footer
                bottom.linkTo(parent.bottom, margin = spacing.huge)
            }
        ) {
            // TODO: replace the placeholder images with the exported Figma previews
            SummitLayout(
                title = "Find a booth",
                onClick = onOpenBooths,
                subtitle = "Booths, stages & talks",
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.LocationOn,
                image = painterResource(R.drawable.promotional_bg)
            )
            SummitLayout(
                title = "Selfie with obot",
                subtitle = "Snap, then scan to download",
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Face,
                image = painterResource(R.drawable.mobile_plans_bg)
            )
        }
        /* At the summit */
    }
}


@Preview(
    showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun HomeScreenPreview(){
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        HomeScreen()
    }
}


















//@Composable
//fun HomeScreen(
//    onBack: () -> Unit,
//    onOpenBooths: () -> Unit,
//    onOpenSchedule: () -> Unit,
//    screenViewModel: HomeScreenViewModel = viewModel()
//) {
//    val uiState by screenViewModel.uiState.collectAsState()
//
//    SimpleScreenLayout(
//        title = uiState.title,
//        description = uiState.description,
//        onBack = onBack
//    ) {
//        ScreenActionButton(
//            text = uiState.boothsAction,
//            onClick = onOpenBooths
//        )
//        ScreenActionButton(
//            text = uiState.scheduleAction,
//            onClick = onOpenSchedule
//        )
//    }
//}
