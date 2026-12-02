package com.ooredoo_robot_app.ui.all_services

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.ui.components.CategoryTile
import com.ooredoo_robot_app.ui.components.CategoryTileStyle
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.ui.components.ObotChatScreen
import com.ooredoo_robot_app.ui.components.OoredooFooter
import com.ooredoo_robot_app.ui.components.OoredooTabs
import com.ooredoo_robot_app.ui.components.ProductServicesEnquiries
import com.ooredoo_robot_app.utils.PreviewDimen

@Composable
fun AllServicesScreen(
    onBack: () -> Unit = {},
    onOpenPlans: () -> Unit = {},
    onEndConversation: () -> Unit = {}
){
    ProductServicesEnquiries(
        title = "All Plans & Services",
        subtitle = "Plans, devices and more — for you or your business.",
        footerSubtitle = "Ask about Postpaid plans",
        onBack = onBack,
        onEndConversation = onEndConversation
    ) { isObotExpanded ->
        ConstraintLayout(
            modifier = Modifier.fillMaxSize()

        ){
            val(
                tabConstraint,
                allServiceConstraint,
                obotChatConstraint,
                ooredooFooter
            ) = createRefs()
            Box(
                modifier = Modifier.constrainAs(tabConstraint){
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    width = Dimension.fillToConstraints
                }
            ){
                OoredooTabs()
            }

            /* All services box */
            Box(
                modifier = Modifier.constrainAs(allServiceConstraint){
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    top.linkTo(tabConstraint.bottom, margin = OoredooTheme.spacing.xl)
                    bottom.linkTo(parent.bottom)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints   // grid uses the space that is left
                }
            ){
                AllServicesGrid(horizontal = isObotExpanded, onItemClick = onOpenPlans)
            }
            /* All services */

//            /* Obot chat screen */
//            Box(
//                modifier = Modifier.constrainAs(obotChatConstraint){
//                    start.linkTo(parent.start)
//                    end.linkTo(parent.end)
//                    bottom.linkTo(ooredooFooter.top, margin = OoredooTheme.spacing.xl)
//                }
//            ){
//                ObotChatScreen()
//            }
//            /* Obot chat screen */
//
//            /* Ooredoo Foooter */
//            Box(
//                modifier = Modifier.constrainAs(ooredooFooter){
//                    start.linkTo(parent.start)
//                    end.linkTo(parent.end)
//                    bottom.linkTo(parent.bottom, margin = OoredooTheme.spacing.xl)
//                }
//            ){
//                OoredooFooter()
//            }
//            /* Ooredoo Foooter */
        }
    }
}

// tile proportions from Figma (464 x 200): height always follows the width
private const val TileAspectRatio = 464f / 200f

/** One tile in the grid. */
private data class ServiceItem(
    val title: String,
    val subtitle: String,
    val icon: Int
)

// TODO: replace the placeholder icons with the vectors exported from Figma
private val personalServices = listOf(
    ServiceItem("Home internet plans", "From QR 304/month", R.drawable.ic_home),
    ServiceItem("Devices", "iPhone 17 Pro Max", R.drawable.ic_home),
    ServiceItem("Postpaid plans", "From QR 100/month", R.drawable.ic_home),
    ServiceItem("Prepaid plans", "From QR 15", R.drawable.ic_home),
    ServiceItem("Switch to Ooredoo", "Keep your number", R.drawable.ic_home),
    ServiceItem("Get an eSIM", "Activate instantly", R.drawable.ic_home),
    ServiceItem("Add-ons", "Calls, data & social packs", R.drawable.ic_home),
    ServiceItem("Roaming", "Passes for when you travel", R.drawable.ic_home)
)

/**
 * Collapsed chat: 2-column grid that scrolls vertically.
 * Expanded chat ([horizontal] = true): one row of tiles that scrolls sideways.
 */
@Composable
private fun AllServicesGrid(
    items: List<ServiceItem> = personalServices,
    horizontal: Boolean = false,
    onItemClick: () -> Unit = {}
) {
    if (horizontal) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(19.dp)
        ) {
            items(items) { item ->
                CategoryTile(
                    title = item.title,
                    icon = item.icon,
                    style = CategoryTileStyle.Light,
                    showSubtitle = true,
                    subtitle = item.subtitle,
                    onClick = onItemClick,
                    // ~2 tiles per screen width, same proportions as the grid tiles
                    modifier = Modifier
                        .fillParentMaxWidth(0.46f)
                        .aspectRatio(TileAspectRatio)
                )
            }
        }
        return
    }

    // 2 columns, scrolls vertically when the tiles do not fit
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(19.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        items(items) { item ->
            CategoryTile(
                title = item.title,
                icon = item.icon,
                style = CategoryTileStyle.Light,
                showSubtitle = true,
                subtitle = item.subtitle,
                onClick = onItemClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(TileAspectRatio)
            )
        }
    }
}

@Preview(
    showSystemUi = true,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun AllServicesScreenPreview(){
    AllServicesScreen()
}