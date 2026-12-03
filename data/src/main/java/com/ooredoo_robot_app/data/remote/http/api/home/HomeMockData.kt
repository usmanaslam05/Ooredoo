package com.ooredoo_robot_app.data.remote.http.api.home

import android.content.Context
import com.ooredoo_robot_app.data.R
import com.ooredoo_robot_app.data.remote.http.dto.home.HomeCategoryData
import com.ooredoo_robot_app.data.remote.http.dto.home.HomePromotionData

object HomeMockData {
    fun getHomePromotions(context: Context): List<HomePromotionData> = listOf(
        HomePromotionData(
            badge = context.getString(R.string.home_mock_iphone_badge),
            title = context.getString(R.string.home_mock_iphone_title),
            description = context.getString(R.string.home_mock_iphone_description),
            prompt = context.getString(R.string.home_mock_promo_view_offer),
            price = context.getString(R.string.home_mock_iphone_price),
            pricePeriod = context.getString(R.string.home_mock_promo_period),
            numeral = context.getString(R.string.home_mock_iphone_numeral),
            imageDescription = context.getString(R.string.home_mock_iphone_image_description),
            arrowDescription = context.getString(R.string.home_mock_iphone_arrow_description)
        ),
        HomePromotionData(
            badge = context.getString(R.string.home_mock_shahry_badge),
            title = context.getString(R.string.home_mock_shahry_title),
            description = context.getString(R.string.home_mock_shahry_description),
            prompt = context.getString(R.string.home_mock_promo_view_offer),
            price = context.getString(R.string.home_mock_shahry_price),
            pricePeriod = context.getString(R.string.home_mock_promo_period),
            numeral = context.getString(R.string.home_mock_shahry_numeral),
            imageDescription = context.getString(R.string.home_mock_shahry_image_description),
            arrowDescription = context.getString(R.string.home_mock_shahry_arrow_description)
        ),
        HomePromotionData(
            badge = context.getString(R.string.home_mock_home_badge),
            title = context.getString(R.string.home_mock_home_title),
            description = context.getString(R.string.home_mock_home_description),
            prompt = context.getString(R.string.home_mock_promo_view_offer),
            price = context.getString(R.string.home_mock_home_price),
            pricePeriod = context.getString(R.string.home_mock_promo_period),
            numeral = context.getString(R.string.home_mock_home_numeral),
            imageDescription = context.getString(R.string.home_mock_home_image_description),
            arrowDescription = context.getString(R.string.home_mock_home_arrow_description)
        )
    )

    fun getHomeCategories(context: Context): List<HomeCategoryData> = listOf(
        HomeCategoryData(
            type = "mobile_plan",
            title = context.getString(R.string.home_mock_mobile_plans_title),
            subtitle = context.getString(R.string.home_mock_mobile_plans_subtitle)
        ),
        HomeCategoryData(
            type = "tile",
            id = "home_internet",
            title = context.getString(R.string.home_mock_category_home_internet),
            icon = "home",
            style = "dark"
        ),
        HomeCategoryData(
            type = "tile",
            id = "prepaid_plans",
            title = context.getString(R.string.home_mock_category_prepaid),
            icon = "plan",
            style = "light"
        ),
        HomeCategoryData(
            type = "tile",
            id = "business",
            title = context.getString(R.string.home_mock_category_business),
            icon = "business",
            style = "tinted"
        )
    )
}
