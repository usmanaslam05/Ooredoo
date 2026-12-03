package com.ooredoo_robot_app.data.remote.http.mapper.all_services

import com.ooredoo_robot_app.data.remote.http.dto.all_services.AllServiceData
import com.ooredoo_robot_app.data.remote.http.dto.all_services.AllServicesData
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServiceIcon
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServiceItem
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesContent

fun AllServicesData.toDomain() = AllServicesContent(
    title = title,
    subtitle = subtitle,
    footerSubtitle = footerSubtitle,
    services = services.map { it.toDomain() }
)

private fun AllServiceData.toDomain() = AllServiceItem(
    id = id,
    title = title,
    subtitle = subtitle,
    icon = when (icon) {
        "home" -> AllServiceIcon.Home
        "plan" -> AllServiceIcon.Plan
        "business" -> AllServiceIcon.Business
        else -> error("Unsupported all-services icon: $icon")
    }
)
