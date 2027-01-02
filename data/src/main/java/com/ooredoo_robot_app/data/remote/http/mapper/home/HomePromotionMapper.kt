package com.ooredoo_robot_app.data.remote.http.mapper.home

import com.ooredoo_robot_app.data.remote.http.dto.home.HomePromotionData
import com.ooredoo_robot_app.domain.remote.http.model.home.HomePromotion

fun HomePromotionData.toDomain() = HomePromotion(
    badge = badge,
    title = title,
    description = description,
    prompt = prompt,
    price = price,
    pricePeriod = pricePeriod,
    numeral = numeral,
    imageDescription = imageDescription,
    arrowDescription = arrowDescription,
    badgeAr = badgeAr,
    titleAr = titleAr,
    descriptionAr = descriptionAr,
    promptAr = promptAr,
    priceAr = priceAr,
    pricePeriodAr = pricePeriodAr,
    imageDescriptionAr = imageDescriptionAr,
    arrowDescriptionAr = arrowDescriptionAr
)
