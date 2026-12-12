package com.ooredoo_robot_app.data.remote.http.mapper.all_services

import com.ooredoo_robot_app.data.remote.http.dto.all_services.AllServiceData
import com.ooredoo_robot_app.data.remote.http.dto.all_services.AllServicesData
import com.ooredoo_robot_app.data.remote.http.dto.all_services.ServiceProductData
import com.ooredoo_robot_app.data.remote.base.BaseResponseData
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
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

/**
 * Services API response -> screen content. The products are filtered by businessModel
 * (B2C = personal, B2B = business) and grouped by category, one tile per category.
 */
fun BaseResponseData<List<ServiceProductData>>.toDomain(audience: AllServicesAudience): AllServicesContent {
    val businessModel = when (audience) {
        AllServicesAudience.Personal -> "B2C"
        AllServicesAudience.Business -> "B2B"
    }
    val tiles = data.orEmpty()
        .filter { it.businessModel.equals(businessModel, ignoreCase = true) && it.category.isNotBlank() &&
                !it.status.equals("inactive", ignoreCase = true) }
        .groupBy { it.category.trim() }
        .map { (category, products) -> category.toServiceItem(products, audience) }

    return when (audience) {
        AllServicesAudience.Personal -> AllServicesContent(
            title = "Personal Plans & Services",
            subtitle = "Mobile, home internet, data SIM, devices, family plans and account services.",
            footerSubtitle = "Ask about personal plans and services",
            services = tiles
        )
        AllServicesAudience.Business -> AllServicesContent(
            title = "Business Solutions",
            subtitle = "Connectivity, cloud, operations and digital solutions for businesses.",
            footerSubtitle = "Ask about Ooredoo Business solutions",
            services = tiles
        )
    }
}

/** Category name -> the id the Plans screen already knows, icon and a short subtitle. */
private fun String.toServiceItem(
    products: List<ServiceProductData>,
    audience: AllServicesAudience
): AllServiceItem {
    val subtitle = products.mapNotNull { it.subCategory?.takeIf { s -> s.isNotBlank() } }.distinct().take(2).joinToString(", ")
        .ifBlank { "${products.size} products" }
    val (id, icon) = when (this) {
        "Home+ Plans" -> "home_internet" to AllServiceIcon.Home
        "Devices" -> "devices" to AllServiceIcon.Plan
        "Mobile Plans" -> "postpaid" to AllServiceIcon.Plan
        "Prepaid Mobile" -> "prepaid" to AllServiceIcon.Plan
        "Mobile plans for Family" -> "family_plans" to AllServiceIcon.Plan
        "Data SIM plans" -> "data_sim" to AllServiceIcon.Plan
        "Nojoom" -> "nojoom" to AllServiceIcon.Business
        // category not known to the app (new or business): a readable id, default icon per audience
        else -> lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_') to
            if (audience == AllServicesAudience.Business) AllServiceIcon.Business else AllServiceIcon.Plan
    }
    return AllServiceItem(id = id, title = this, subtitle = subtitle, icon = icon)
}
