package com.ooredoo_robot_app.domain.remote.http.repository.plans

import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog
import com.ooredoo_robot_app.domain.utils.Result

interface PlansRepository {
    /** Plans of one category (the title of an all-services tile) for personal or business. */
    suspend fun getPlans(category: String, audience: AllServicesAudience): Result<PlansCatalog>
}
