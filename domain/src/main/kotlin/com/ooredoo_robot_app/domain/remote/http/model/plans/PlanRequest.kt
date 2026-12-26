package com.ooredoo_robot_app.domain.remote.http.model.plans

/** Plans the server asked the screen to show (ui.show_plans); [id] is new for every event. */
data class PlanRequest(
    val id: Long,
    val source: String,
    val names: List<String>
)
