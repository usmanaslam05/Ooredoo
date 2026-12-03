package com.ooredoo_robot_app.domain.remote.http.model.all_services

data class AllServicesContent(
    val title: String,
    val subtitle: String,
    val footerSubtitle: String,
    val services: List<AllServiceItem>
)

enum class AllServicesAudience {
    Personal,
    Business
}

data class AllServiceItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: AllServiceIcon
)

enum class AllServiceIcon {
    Home,
    Plan,
    Business
}
