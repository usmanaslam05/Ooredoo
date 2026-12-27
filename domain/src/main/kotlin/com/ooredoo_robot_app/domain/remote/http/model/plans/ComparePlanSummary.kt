package com.ooredoo_robot_app.domain.remote.http.model.plans

/**
 * Answer about two compared plans (ui.compare_plan_summary). [summary] is only set when the status
 * is ok; [requestId] is the one of screen.plans_compared, null when the visitor asked by voice.
 */
data class ComparePlanSummary(
    val status: String,
    val plans: List<String>,
    val summary: String?,
    val isVoice: Boolean,
    val requestId: String?
)
