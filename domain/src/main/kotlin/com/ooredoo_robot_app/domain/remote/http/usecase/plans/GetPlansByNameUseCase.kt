package com.ooredoo_robot_app.domain.remote.http.usecase.plans

import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog
import com.ooredoo_robot_app.domain.remote.http.repository.plans.PlansRepository
import com.ooredoo_robot_app.domain.remote.http.usecase.RemoteBaseUseCase
import com.ooredoo_robot_app.domain.utils.Result

class GetPlansByNameUseCase(
    private val repository: PlansRepository
) : RemoteBaseUseCase<List<String>, Result<PlansCatalog>> {
    override suspend fun invoke(params: List<String>): Result<PlansCatalog> =
        repository.getPlansByName(params)

    /** Showcases are not product plans, they come from their own list. */
    suspend fun showcases(names: List<String>): Result<PlansCatalog> =
        repository.getShowcasesByName(names)
}
