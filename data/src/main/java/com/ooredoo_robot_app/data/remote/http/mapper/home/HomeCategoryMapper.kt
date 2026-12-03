package com.ooredoo_robot_app.data.remote.http.mapper.home

import com.ooredoo_robot_app.data.remote.http.dto.home.HomeCategoryData
import com.ooredoo_robot_app.domain.remote.http.model.home.HomeCategory

fun HomeCategoryData.toDomain(): HomeCategory = when (type) {
    "mobile_plan" -> HomeCategory.MobilePlan(
        title = title,
        subtitle = subtitle
    )
    "tile" -> HomeCategory.Tile(
        id = id,
        title = title,
        iconKey = icon,
        style = when (style) {
            "dark" -> HomeCategory.Style.Dark
            "tinted" -> HomeCategory.Style.Tinted
            "light" -> HomeCategory.Style.Light
            else -> error("Unsupported home category tile style: $style")
        }
    )
    else -> error("Unsupported home category type: $type")
}
