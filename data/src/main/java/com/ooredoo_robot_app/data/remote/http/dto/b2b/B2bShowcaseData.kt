package com.ooredoo_robot_app.data.remote.http.dto.b2b

/** One item of GET /api/b2b-showcases (and of .../category-name/{categoryName}). Only the fields the app uses. */
data class B2bShowcaseData(
    val id: String?,
    val categoryId: String?,
    val categoryName: String?,
    val categoryDescription: String?,
    val title: String?,
    val shortTitle: String?,
    val showcaseType: String?,
    val headline: String?,
    val description: String?,
    val details: String?,
    val features: List<String?>?,
    val visitorExperience: List<String?>?,
    val technicalCapabilities: List<String?>?,
    val kpis: List<String?>?,
    val keyMessages: List<String?>?,
    val notes: List<String?>?
)
