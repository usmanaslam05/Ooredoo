package com.ooredoo_robot_app.ui.home.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.graphics.vector.ImageVector
import com.ooredoo_robot_app.R
import com.ooredoo_robot_app.ui.components.CategoryTileStyle

sealed interface HomeCategory {
    data class MobilePlan(
        val titleRes: Int,
        val subtitleRes: Int
    ) : HomeCategory

    data class Tile(
        val titleRes: Int,
        val icon: Int,
        val style: CategoryTileStyle
    ) : HomeCategory
}

data class HomePromotion(
    val badgeRes: Int,
    val titleRes: Int,
    val descriptionRes: Int,
    val promptRes: Int,
    val priceRes: Int,
    val pricePeriodRes: Int,
    val numeralRes: Int,
    val imageRes: Int,
    val imageDescriptionRes: Int,
    val arrowDescriptionRes: Int
)

object HomeMockData {
    fun getHomePromotionalContent() = listOf(
        HomePromotion(
            badgeRes = R.string.idle_promo_badge,
            titleRes = R.string.idle_promo_title,
            descriptionRes = R.string.idle_promo_description,
            promptRes = R.string.idle_promo_view_offer,
            priceRes = R.string.idle_promo_price,
            pricePeriodRes = R.string.idle_promo_period,
            numeralRes = R.string.idle_promo_numeral,
            imageRes = R.drawable.promotional_bg,
            imageDescriptionRes = R.string.idle_promo_image_description,
            arrowDescriptionRes = R.string.idle_promo_arrow_description
        ),
        HomePromotion(
            badgeRes = R.string.idle_promo_shahry_badge,
            titleRes = R.string.idle_promo_shahry_title,
            descriptionRes = R.string.idle_promo_shahry_description,
            promptRes = R.string.idle_promo_view_offer,
            priceRes = R.string.idle_promo_shahry_price,
            pricePeriodRes = R.string.idle_promo_period,
            numeralRes = R.string.idle_promo_shahry_numeral,
            imageRes = R.drawable.promotional_bg,
            imageDescriptionRes = R.string.idle_promo_shahry_image_description,
            arrowDescriptionRes = R.string.idle_promo_shahry_arrow_description
        ),
        HomePromotion(
            badgeRes = R.string.idle_promo_home_badge,
            titleRes = R.string.idle_promo_home_title,
            descriptionRes = R.string.idle_promo_home_description,
            promptRes = R.string.idle_promo_view_offer,
            priceRes = R.string.idle_promo_home_price,
            pricePeriodRes = R.string.idle_promo_period,
            numeralRes = R.string.idle_promo_home_numeral,
            imageRes = R.drawable.promotional_bg,
            imageDescriptionRes = R.string.idle_promo_home_image_description,
            arrowDescriptionRes = R.string.idle_promo_home_arrow_description
        )
    )

    fun getHomeCategoriesMockData(): List<HomeCategory> = listOf(
        HomeCategory.MobilePlan(
            titleRes = R.string.home_mobile_plans_title,
            subtitleRes = R.string.home_mobile_plans_subtitle
        ),
        HomeCategory.Tile(
            titleRes = R.string.home_category_home_internet,
            icon = R.drawable.ic_home,
            style = CategoryTileStyle.Dark
        ),
        HomeCategory.Tile(
            titleRes = R.string.home_category_prepaid_plans,
            icon = R.drawable.ic_plan,
            style = CategoryTileStyle.Light
        ),
        HomeCategory.Tile(
            titleRes = R.string.home_category_business,
            icon = R.drawable.ic_bag,
            style = CategoryTileStyle.Tinted
        )
    )
}