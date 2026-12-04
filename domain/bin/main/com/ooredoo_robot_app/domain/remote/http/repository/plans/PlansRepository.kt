package com.ooredoo_robot_app.domain.remote.http.repository.plans

import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog
import com.ooredoo_robot_app.domain.utils.Result

interface PlansRepository {
    suspend fun getPlans(serviceId: String): Result<PlansCatalog>
}
