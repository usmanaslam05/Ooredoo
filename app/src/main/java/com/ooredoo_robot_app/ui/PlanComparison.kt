package com.ooredoo_robot_app.ui

/** The two plans being compared and the server's one line about them. */
data class PlanComparison(
    val plans: List<String>,
    // null when the visitor asked by voice
    val requestId: String? = null,
    val summary: String? = null,
    val isLoading: Boolean = false,
    // true once the comparison sheet is on screen
    val isShown: Boolean = false
) {
    val isVoice: Boolean get() = requestId == null

    fun isAbout(names: List<String>): Boolean =
        names.all { name -> plans.any { it.equals(name, ignoreCase = true) } }
}
