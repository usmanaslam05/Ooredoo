package com.ooredoo_robot_app.data.remote.http.mapper.idle

import com.ooredoo_robot_app.data.remote.http.dto.idle.IdlePromotions
import com.ooredoo_robot_app.domain.remote.http.model.idle.IdlePromotion

fun IdlePromotions.toDomain() = IdlePromotion(
    badgeRes = badgeRes,
    titleRes = titleRes,
    descriptionRes = descriptionRes,
    promptRes = promptRes,
    priceRes = priceRes,
    pricePeriodRes = pricePeriodRes,
    numeralRes = numeralRes,
    imageRes = imageRes,
    imageDescriptionRes = imageDescriptionRes,
    arrowDescriptionRes = arrowDescriptionRes
)