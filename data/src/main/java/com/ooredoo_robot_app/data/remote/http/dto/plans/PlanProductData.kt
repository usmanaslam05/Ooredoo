package com.ooredoo_robot_app.data.remote.http.dto.plans

/**
 * One product of GET /api/product-plans/category/{category}. Only the fields the plans screen needs are
 * read, the rest of the response is ignored. Allowance values are Strings: the server sends numbers or
 * text for them and Gson converts both.
 */
data class PlanProductData(
    val id: String?,
    val businessModel: String?,
    val category: String?,
    val subCategory: String?,
    val name: String?,
    val sourceUrl: String?,
    val pricing: PlanPricingData?,
    val allowances: PlanAllowancesData?,
    val benefits: List<String?>?,
    val entertainmentOptions: List<String?>?,
    val entertainmentChoiceCount: Int?,
    val terms: List<String?>?,
    val isRecommended: Boolean,
    val lines: PlanLinesData?
)

data class PlanPricingData(
    val currency: String?,
    val billingPeriod: String?,
    val regular: Double?,
    val promo: PlanPromoData?
)

data class PlanPromoData(
    val price: Double?,
    val durationMonths: Int?
)

data class PlanAllowancesData(
    val data: String?,
    val localData: String?,
    val localDataGB: String?,
    val localMinutes: String?,
    val localCallsSMS: String?,
    val roamingDataGB: String?,
    val sharedInternational: String?,
    val speed: String?,
    val perMainLine: String?,
    val perMainLineData: String?
)

data class PlanLinesData(
    val main: Int?,
    val secondary: Int?,
    val total: Int?
)
