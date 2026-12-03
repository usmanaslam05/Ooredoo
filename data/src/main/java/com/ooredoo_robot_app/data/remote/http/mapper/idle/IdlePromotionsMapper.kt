package com.ooredoo_robot_app.data.remote.http.mapper.idle

import com.ooredoo_robot_app.data.remote.http.dto.idle.IdlePromotions
import com.ooredoo_robot_app.domain.remote.http.model.idle.IdlePromotion

fun IdlePromotions.toDomain() = IdlePromotion(
    badge = badge,
    title = title,
    description = description,
    prompt = prompt,
    price = price,
    pricePeriod = pricePeriod,
    numeral = numeral,
    imageRes = imageRes,
    imageDescription = imageDescription,
    arrowDescription = arrowDescription
)