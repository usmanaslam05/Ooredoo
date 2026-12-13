package com.ooredoo_robot_app.domain.remote.http.usecase.plans

import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog
import com.ooredoo_robot_app.domain.remote.http.repository.plans.PlansRepository
import com.ooredoo_robot_app.domain.remote.http.usecase.RemoteBaseUseCase
import com.ooredoo_robot_app.domain.utils.Result

class GetPlansUseCase(
    private val repository: PlansRepository
) : RemoteBaseUseCase<GetPlansUseCase.Params, Result<PlansCatalog>> {
    override suspend fun invoke(params: Params): Result<PlansCatalog> =
        repository.getPlans(params.category, params.audience)

    data class Params(
        val category: String,
        val audience: AllServicesAudience = AllServicesAudience.Personal
    )
}
