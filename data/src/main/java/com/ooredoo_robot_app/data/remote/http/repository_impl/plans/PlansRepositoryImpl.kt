package com.ooredoo_robot_app.data.remote.http.repository_impl.plans

import com.ooredoo_robot_app.data.remote.base.BaseRemote
import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import com.ooredoo_robot_app.data.remote.http.mapper.plans.toPlansCatalog
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog
import com.ooredoo_robot_app.domain.remote.http.repository.plans.PlansRepository
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result

class PlansRepositoryImpl(
    private val planApi: OoredooApi
) : BaseRemote(), PlansRepository {

    override suspend fun getPlans(
        category: String,
        audience: AllServicesAudience
    ): Result<PlansCatalog> = try {
        val businessModel = when (audience) {
            AllServicesAudience.Personal -> "B2C"
            AllServicesAudience.Business -> "B2B"
        }
        when (val result = getResult { planApi.getPlansByCategory(category, businessModel) }) {
            is Result.Error -> result
            is Result.Success -> {
                val response = result.data
                // the body has its own status: "Success": true, "StatusCode": 200
                if (response.isSuccess) {
                    Result.Success(response.data.orEmpty().toPlansCatalog(category))
                } else {
                    Result.Error(
                        Errors.RemoteError(
                            code = response.statusCode?.toIntOrNull() ?: -1,
                            msg = response.message.orEmpty(),
                            cause = null
                        )
                    )
                }
            }
        }
    } catch (exception: Exception) {
        Result.Error(Errors.UnknownError(exception))
    }
}
