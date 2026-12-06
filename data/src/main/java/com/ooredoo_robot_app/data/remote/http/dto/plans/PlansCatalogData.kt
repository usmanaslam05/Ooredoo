package com.ooredoo_robot_app.data.remote.http.dto.plans

data class PlansCatalogData(
    val serviceId: String,
    val title: String,
    val subtitle: String,
    val footerSubtitle: String,
    val plans: List<PlanOfferData>
)

data class PlanOfferData(
    val id: String,
    val category: String,
    val name: String,
    val price: String,
    val pricePeriod: String,
    val features: List<String>,
    val tabs: List<PlanDetailTabData> = emptyList(),
    val terms: List<String> = emptyList(),
    val description: String,
    val isPremium: Boolean = false,
    val isRecommended: Boolean = false,
    val link: String = "https://www.ooredoo.qa/web/en/"
)

data class PlanDetailTabData(
    val title: String,
    val features: List<String>
)
