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
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ooredoo_robot_app.core.design_system.theme.HomeBackgroundColor
import com.ooredoo_robot_app.ui.components.HomeScreenPromotionContent
import com.ooredoo_robot_app.ui.components.ObotIcon
import com.ooredoo_robot_app.ui.components.OoredooHeader
import com.ooredoo_robot_app.ui.components.RadialGradientDecoration
import com.ooredoo_robot_app.ui.components.ScreenActionButton
import com.ooredoo_robot_app.ui.components.SimpleScreenLayout
import com.ooredoo_robot_app.utils.PreviewDimen


@Composable
fun HomeScreen(){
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
            HomeScreenContent()

            // Pushes the voice dock to the bottom of the screen
            Spacer(modifier = Modifier.weight(1f))

            OoredooFooter(
                modifier = Modifier
                    .padding(horizontal = OoredooTheme.spacing.screenHorizontal)
    //                .padding(bottom = 52.dp)
            )
        }
    }
}

@Composable
private fun HomeScreenContent(){
    val spacing = OoredooTheme.spacing
    val colors = OoredooTheme.colors

    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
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
                top.linkTo(parent.top, margin = spacing.lg)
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

        // obot avatar (150 x 150)
        Box(
            modifier = Modifier
                .size(150.dp)
                .constrainAs(icon) {
                    end.linkTo(parent.end)
                    top.linkTo(parent.top, margin = spacing.lg)
                }
        ){
            ObotIcon()
        }

        /* Promotional Content */
        Box(
            modifier = Modifier.constrainAs(
                promotionHomeScreenConstraint
            ){
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                top.linkTo(subtitle.bottom, margin = spacing.xl)
            }
        ){
            HomeScreenPromotionContent()
        }
        /* Promotional Content */

        /* Browse by category. */
        Text(
            text = "Browse by category",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.onBackground,
            modifier = Modifier.constrainAs(categoryTitle) {
                start.linkTo(parent.start)
                top.linkTo(promotionHomeScreenConstraint.bottom, margin = spacing.xl)
            }
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.constrainAs(categoryGrid) {
                start.linkTo(parent.start)
                top.linkTo(categoryTitle.bottom, margin = spacing.md)
            }
        ) {
            MobilePlans()

            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                CategoryTile(
                    title = "Home internet",
                    icon = Icons.Filled.Home,
                    style = CategoryTileStyle.Dark
                )
                CategoryTile(
                    title = "Prepaid Plans",
                    icon = Icons.Filled.Call,
                    style = CategoryTileStyle.Light
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                CategoryTile(
                    title = "Business",
                    icon = Icons.Filled.AccountBox,
                    style = CategoryTileStyle.Tinted
                )
                CategoryTile(
                    title = "View all services",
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
                top.linkTo(categoryGrid.bottom, margin = spacing.xl)
            }
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.constrainAs(summitCards) {
                start.linkTo(parent.start)
                top.linkTo(summitTitle.bottom, margin = spacing.md)
            }
        ) {
            // TODO: replace the placeholder images with the exported Figma previews
            SummitLayout(
                title = "Find a booth",
                subtitle = "Booths, stages & talks",
                icon = Icons.Filled.LocationOn,
                image = painterResource(R.drawable.promotional_bg)
            )
            SummitLayout(
                title = "Selfie with obot",
                subtitle = "Snap, then scan to download",
                icon = Icons.Filled.Face,
                image = painterResource(R.drawable.mobile_plans_bg)
            )
        }
        /* At the summit */

        /* Ooredoo Footer */
        
        /* Ooredoo Footer */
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
