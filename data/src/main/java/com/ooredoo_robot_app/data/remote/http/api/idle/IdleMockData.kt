package com.ooredoo_robot_app.data.remote.http.api.idle

import com.ooredoo_robot_app.data.R
import com.ooredoo_robot_app.data.remote.http.dto.idle.IdlePromotions

object IdleMockData {
    private val promotions = listOf(
        IdlePromotions(
            badge = "NEW",
            title = "iPhone 18 Pro Max",
            description = "Zero downpayment with any Shahry plan.",
            prompt = "Ask obot about this",
            price = "QAR 249",
            pricePeriod = "/month",
            numeral = "18",
            imageRes = 0,
            imageDescription = "iPhone 18 Pro Max promotion",
            arrowDescription = "Open iPhone 18 Pro Max offer"
        ),
        IdlePromotions(
            badge = "POPULAR",
            title = "Shahry+ Super",
            description = "Explore the Shahry+ Super mobile plan.",
            prompt = "Ask obot about this",
            price = "QR 160",
            pricePeriod = "/month",
            numeral = "160",
            imageRes = 0,
            imageDescription = "Shahry+ Super plan promotion",
            arrowDescription = "Ask obot about Shahry+ Super"
        ),
        IdlePromotions(
            badge = "HOME INTERNET",
            title = "Home internet plans",
            description = "Explore home internet plans starting from QR 304 per month.",
            prompt = "Ask obot about this",
            price = "From QR 304",
            pricePeriod = "/month",
            numeral = "304",
            imageRes = 0,
            imageDescription = "Home internet promotion",
            arrowDescription = "Ask obot about home internet plans"
        )
    )

    fun getPromotionMockData(): List<IdlePromotions> = promotions
}
