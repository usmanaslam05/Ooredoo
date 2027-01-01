package com.ooredoo_robot_app.domain.remote.http.repository.plans

import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog
import com.ooredoo_robot_app.domain.utils.Result

interface PlansRepository {
    /** Plans of one category (the title of an all-services tile) for personal or business. */
    suspend fun getPlans(category: String, audience: AllServicesAudience): Result<PlansCatalog>

    /** Consumer plans with these names, in the same order. Fails only when none could be loaded. */
    suspend fun getPlansByName(names: List<String>): Result<PlansCatalog>
    /** The business showcases of these names, in the order asked for. */
    suspend fun getShowcasesByName(names: List<String>): Result<PlansCatalog>
}
