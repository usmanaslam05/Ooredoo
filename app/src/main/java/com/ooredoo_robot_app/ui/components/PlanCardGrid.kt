package com.ooredoo_robot_app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlanOffer
import com.ooredoo_robot_app.utils.PreviewDimen

/** Data for one [PlanCard]. */
data class PlanItem(
    val category: String,
    val name: String,
    val price: String,
    val isPremium: Boolean,
    val features: List<String>,
    val isRecommended: Boolean = false,
    val id: String = name,
    val pricePeriod: String = "/month",
    val description: String = ""
)

private const val PlanCardAspectRatio = 242f / 390f

/** Vertically scrollable grid of [PlanCard]s (3 per row). */
@Composable
fun PlanCardGrid(
    plans: List<PlanOffer>,
//    modifier: Modifier = Modifier,
    columns: Int = 3,
    isSwitchLayout: Boolean,
    horizontalOrientation: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onViewPlanClick: (PlanOffer) -> Unit = {},
    onQrClick: (PlanOffer) -> Unit = {},
    // when set, this card is marked as selected instead of the recommended one
    selectedPlanId: String? = null,
    viewLabel: String? = null,
) {
    if(!horizontalOrientation){
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ){
            items(plans) { plan ->
                val cardModifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(PlanCardAspectRatio)

                if (plan.isPremium) {
                    PremiumPlanCard(
                        category = plan.category,
                        name = plan.name,
                        price = plan.price,
                        modifier = cardModifier,
                        features = plan.features,
                        period = plan.pricePeriod,
                        onViewPlanClick = { onViewPlanClick(plan) },
                        onQrClick = { onQrClick(plan) },
                        isSelected = plan.id == selectedPlanId
                    )
                } else {
                    PlanCard(
                        category = plan.category,
                        name = plan.name,
                        price = plan.price,
                        features = plan.features,
                        period = plan.pricePeriod,
                        modifier = cardModifier,
                        isHighlighted = selectedPlanId?.let { it == plan.id } ?: plan.isRecommended,
                        isRecommended = plan.isRecommended,
                        onViewPlanClick = { onViewPlanClick(plan) },
                        onQrClick = { onQrClick(plan) },
                        isSwitchLayout = isSwitchLayout,
                        viewLabel = viewLabel,
                        qrPlan = plan.link

                    )
                }
            }
        }
    } else {
        /* Horizontal Orientation */
        LazyRow(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(plans) { plan ->
                // In the expanded-chat row, size cards from the available height to prevent overflow.
                val cardModifier = Modifier
                    .fillParentMaxHeight()
                    .aspectRatio(
                        ratio = PlanCardAspectRatio,
                        matchHeightConstraintsFirst = true
                    )

                if (plan.isPremium) {
                    PremiumPlanCard(
                        category = plan.category,
                        name = plan.name,
                        price = plan.price,
                        modifier = cardModifier,
                        features = plan.features,
                        period = plan.pricePeriod,
                        onViewPlanClick = { onViewPlanClick(plan) },
                        onQrClick = { onQrClick(plan) },
                        isSelected = plan.id == selectedPlanId
                    )
                } else {
                    PlanCard(
                        category = plan.category,
                        name = plan.name,
                        price = plan.price,
                        features = plan.features,
                        period = plan.pricePeriod,
                        modifier = cardModifier,
                        isHighlighted = selectedPlanId?.let { it == plan.id } ?: plan.isRecommended,
                        isRecommended = plan.isRecommended,
                        onViewPlanClick = { onViewPlanClick(plan) },
                        onQrClick = { onQrClick(plan) },
                        isSwitchLayout = isSwitchLayout,
                        viewLabel = viewLabel,
                        qrPlan = plan.link
                    )
                }
            }
        }

        /* Horizontal Orientation */
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFF6F4F3,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun PlanCardGridPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        PlanCardGrid(
            plans = listOf(
                PlanOffer(
                    id = "Shahry+",
                    category = "Shahry+ Go",
                    name = "QR 130",
                    price = "12",
                    features = listOf(
                        "15 GB local data",
                        "500 local mins & SMS",
                        "Up to 300 intl mins"
                    ),
                    isPremium = false,
                    link = "Hello"
                ),

                PlanOffer(
                    id = "Shahry+",
                    category = "Shahry+ Shahid",
                    name = "QR 145",
                    features = listOf(
                        "8 GB local data",
                        "150 local mins & SMS",
                        "Unlimited Shahid data"
                    ),
                    isPremium = false,
                    link = "Hello"
                ),

                PlanOffer(
                    id = "Most popular",
                    category = "Shahry+ Super",
                    name = "QR 160",
                    features = listOf(
                        "25 GB local data",
                        "Unlimited local mins & SMS",
                        "Up to 300 intl mins"
                    ),
                    isPremium = false,
                    link = "Hello"
                ),

                PlanOffer(
                    id = "Unlimited social",
                    category = "Shahry+ Social",
                    name = "QR 210",
                    features = listOf(
                        "40 GB local data",
                        "Unlimited social data",
                        "Up to 300 intl mins"
                    ),
                    isPremium = false,
                    link = "Hello"
                ),

                PlanOffer(
                    id = "Build your plan",
                    category = "Shahry+ Select",
                    name = "QR 100",
                    features = listOf(
                        "From 8 GB local data",
                        "From 150 local mins & SMS",
                        "Add-ons of your choice"
                    ),
                    isPremium = false,
                    link = "Hello"
                ),

                PlanOffer(
                    id = "Qatarna+",
                    category = "Qatarna+ Pro",
                    name = "QR 280",
                    features = listOf(
                        "Unlimited data in Qatar",
                        "Unlimited mins & SMS",
                        "15 GB roaming data"
                    ),
                    isPremium = false,
                    link = "Hello"
                )),
//            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            isSwitchLayout = true
        )
    }
}
