package com.ooredoo_robot_app.data.remote.http.api.idle

import com.ooredoo_robot_app.data.R
import com.ooredoo_robot_app.data.remote.http.dto.idle.IdlePromotions

object IdleMockData {
    private val promotions = listOf(
        IdlePromotions(
            badgeRes = R.string.idle_promo_badge,
            titleRes = R.string.idle_promo_title,
            descriptionRes = R.string.idle_promo_description,
            promptRes = R.string.idle_promo_ask,
            priceRes = R.string.idle_promo_price,
            pricePeriodRes = R.string.idle_promo_period,
            numeralRes = R.string.idle_promo_numeral,
            imageRes = R.drawable.promotional_bg,
            imageDescriptionRes = R.string.idle_promo_image_description,
            arrowDescriptionRes = R.string.idle_promo_arrow_description
        ),
        IdlePromotions(
            badgeRes = R.string.idle_promo_shahry_badge,
            titleRes = R.string.idle_promo_shahry_title,
            descriptionRes = R.string.idle_promo_shahry_description,
            promptRes = R.string.idle_promo_ask,
            priceRes = R.string.idle_promo_shahry_price,
            pricePeriodRes = R.string.idle_promo_period,
            numeralRes = R.string.idle_promo_shahry_numeral,
            imageRes = R.drawable.promotional_bg,
            imageDescriptionRes = R.string.idle_promo_shahry_image_description,
            arrowDescriptionRes = R.string.idle_promo_shahry_arrow_description
        ),
        IdlePromotions(
            badgeRes = R.string.idle_promo_home_badge,
            titleRes = R.string.idle_promo_home_title,
            descriptionRes = R.string.idle_promo_home_description,
            promptRes = R.string.idle_promo_ask,
            priceRes = R.string.idle_promo_home_price,
            pricePeriodRes = R.string.idle_promo_period,
            numeralRes = R.string.idle_promo_home_numeral,
            imageRes = R.drawable.promotional_bg,
            imageDescriptionRes = R.string.idle_promo_home_image_description,
            arrowDescriptionRes = R.string.idle_promo_home_arrow_description
        )
    )

    fun getPromotionMockData(): List<IdlePromotions> = promotions
}
