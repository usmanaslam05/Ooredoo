package com.ooredoo_robot_app.data.remote.http.repository_impl.plans

import com.ooredoo_robot_app.data.remote.base.BaseRemote
import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import com.ooredoo_robot_app.data.remote.http.api.plans.PlansMockData
import com.ooredoo_robot_app.data.remote.http.mapper.plans.toDomain
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog
import com.ooredoo_robot_app.domain.remote.http.repository.plans.PlansRepository
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result

class PlansRepositoryImpl(
    private val planApi: OoredooApi
) : BaseRemote(),PlansRepository {
    override suspend fun getPlans(serviceId: String): Result<PlansCatalog> {
        val catalog = PlansMockData.getPlans(serviceId)
            ?: return Result.Error(
                Errors.LocalError("No plans or products found for service: $serviceId", null)
            )
        return Result.Success(catalog.toDomain())
    }
}
