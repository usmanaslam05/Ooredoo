package com.ooredoo_robot_app.domain.remote.http.model.plans

data class PlansCatalog(
    val serviceId: String,
    val title: String,
    val subtitle: String,
    val footerSubtitle: String,
    val plans: List<PlanOffer>
)

data class PlanOffer(
    val id: String,
    val category: String = "",
    val name: String = "",
    val price: String = "",
    val pricePeriod: String = "",
    val features: List<String> = emptyList(),
    val tabs: List<PlanDetailTab> = emptyList(),
    val terms: List<String> = emptyList(),
    val description: String = "",
    val isPremium: Boolean = false,
    val isRecommended: Boolean = false,
    val link: String = ""
)

data class PlanDetailTab(
    val title: String,
    val features: List<String>
)
