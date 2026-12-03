package com.ooredoo_robot_app.data.remote.http.api.home

import com.ooredoo_robot_app.data.remote.http.dto.home.HomeCategoryData
import com.ooredoo_robot_app.data.remote.http.dto.home.HomePromotionData

object HomeMockData {
    fun getHomePromotions(): List<HomePromotionData> = listOf(
        HomePromotionData(
            badge = "NEW",
            title = "iPhone 18 Pro Max",
            description = "Zero downpayment with any Shahry plan.",
            prompt = "View offer",
            price = "QAR 249",
            pricePeriod = "/month",
            numeral = "18",
            imageDescription = "iPhone 18 Pro Max promotion",
            arrowDescription = "Open iPhone 18 Pro Max offer"
        ),
        HomePromotionData(
            badge = "POPULAR",
            title = "Shahry+ Super",
            description = "Explore the Shahry+ Super mobile plan.",
            prompt = "View offer",
            price = "QR 160",
            pricePeriod = "/month",
            numeral = "160",
            imageDescription = "Shahry+ Super plan promotion",
            arrowDescription = "Ask obot about Shahry+ Super"
        ),
        HomePromotionData(
            badge = "HOME INTERNET",
            title = "Home internet plans",
            description = "Explore home internet plans starting from QR 304 per month.",
            prompt = "View offer",
            price = "From QR 304",
            pricePeriod = "/month",
            numeral = "304",
            imageDescription = "Home internet promotion",
            arrowDescription = "Ask obot about home internet plans"
        )
    )

    fun getHomeCategories(): List<HomeCategoryData> = listOf(
        HomeCategoryData(
            type = "mobile_plan",
            title = "Postpaid\nPlans",
            subtitle = "Shahry, prepaid, 5G"
        ),
        HomeCategoryData(
            type = "tile",
            id = "home_internet",
            title = "Home internet",
            icon = "home",
            style = "dark"
        ),
        HomeCategoryData(
            type = "tile",
            id = "prepaid_plans",
            title = "Prepaid Plans",
            icon = "plan",
            style = "light"
        ),
        HomeCategoryData(
            type = "tile",
            id = "business",
            title = "Business",
            icon = "business",
            style = "tinted"
        )
    )
}
