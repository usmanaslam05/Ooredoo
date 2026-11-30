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
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.ui.components.ObotChatScreen
import com.ooredoo_robot_app.ui.components.OoredooFooter
import com.ooredoo_robot_app.ui.components.OoredooTabs
import com.ooredoo_robot_app.ui.components.ProductServicesEnquiries
import com.ooredoo_robot_app.utils.PreviewDimen

@Composable
fun AllServicesScreen(){
    ProductServicesEnquiries(
        title = "All Services",
        subtitle = "Plans, devices and more"
    ) {
        ConstraintLayout(
            modifier = Modifier.fillMaxSize()

        ) {
            val(
                tabConstraint,
                allServiceConstraint,
                obotChatConstraint,
                ooredooFooter
            ) = createRefs()
            Box(
                modifier = Modifier.constrainAs(tabConstraint){
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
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
                }
            ){
                AllServicesGrid()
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

/** One tile in the grid. */
private data class ServiceItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

// TODO: replace the placeholder icons with the vectors exported from Figma
private val personalServices = listOf(
    ServiceItem("Home internet plans", "From QR 304/month", Icons.Filled.Home),
    ServiceItem("Devices", "iPhone 17 Pro Max", Icons.Filled.Phone),
    ServiceItem("Postpaid plans", "From QR 100/month", Icons.Filled.Call),
    ServiceItem("Prepaid plans", "From QR 15", Icons.Filled.ShoppingCart),
    ServiceItem("Switch to Ooredoo", "Keep your number", Icons.Filled.Refresh),
    ServiceItem("Get an eSIM", "Activate instantly", Icons.Filled.Settings),
    ServiceItem("Add-ons", "Calls, data & social packs", Icons.Filled.Add),
    ServiceItem("Roaming", "Passes for when you travel", Icons.Filled.Place)
)

/** 2-column grid: the list is cut into rows of 2 and every row is a Row of tiles. */
@Composable
private fun AllServicesGrid(items: List<ServiceItem> = personalServices) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(19.dp)
            ) {
                rowItems.forEach { item ->
                    CategoryTile(
                        title = item.title,
                        icon = item.icon,
                        style = CategoryTileStyle.Light,
                        showSubtitle = true,
                        subtitle = item.subtitle,
                        modifier = Modifier
                            .weight(1f)
                            .height(200.dp)
                    )
                }
            }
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