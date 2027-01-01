package com.ooredoo_robot_app.data.remote.http.repository_impl.plans

import com.ooredoo_robot_app.data.remote.base.BaseRemote
import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlanProductData
import com.ooredoo_robot_app.data.remote.http.mapper.b2b.tileName
import com.ooredoo_robot_app.data.remote.http.mapper.b2b.toBusinessCatalog
import com.ooredoo_robot_app.data.remote.http.mapper.plans.toPlansCatalog
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog
import com.ooredoo_robot_app.domain.remote.http.repository.plans.PlansRepository
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result

class PlansRepositoryImpl(
    private val planApi: OoredooApi
) : BaseRemote(), PlansRepository {

    private companion object {
        const val CONSUMER = "B2C"
        const val NAMED_PLANS_TITLE = "Plans"
    }

    override suspend fun getPlans(
        category: String,
        audience: AllServicesAudience
    ): Result<PlansCatalog> {
        return try {
            if (audience == AllServicesAudience.Business) return loadBusinessShowcases(category)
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

    override suspend fun getPlansByName(names: List<String>): Result<PlansCatalog> {
        // without names the request would carry no filter at all
        if (names.isEmpty()) return Result.Success(emptyList<PlanProductData>().toPlansCatalog(NAMED_PLANS_TITLE))
        return when (val result = getResult { planApi.getPlansByName(names) }) {
            is Result.Error -> result
            is Result.Success -> {
                val response = result.data
                if (response.isSuccess) {
                    val products = response.data.orEmpty()
                        .distinctBy { it.id.orEmpty().ifBlank { it.name.orEmpty() } }
                    Result.Success(products.toPlansCatalog(NAMED_PLANS_TITLE))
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
    }

    /** Business: the showcases behind one tile, shown like plans. */
    override suspend fun getShowcasesByName(names: List<String>): Result<PlansCatalog> =
        try {
            when (val result = getResult { planApi.getB2bShowcases() }) {
                is Result.Error -> result
                is Result.Success -> {
                    val response = result.data
                    if (response.isSuccess) {
                        val all = response.data.orEmpty()
                        val showcases = names.mapNotNull { name ->
                            all.firstOrNull {
                                it.shortTitle.equals(name, ignoreCase = true) || it.title.equals(name, ignoreCase = true)
                            }
                        }.distinct()
                        Result.Success(showcases.toBusinessCatalog(NAMED_PLANS_TITLE))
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

    private suspend fun loadBusinessShowcases(category: String): Result<PlansCatalog> =
        when (val result = getResult { planApi.getB2bShowcases() }) {
            is Result.Error -> result
            is Result.Success -> {
                val response = result.data
                if (response.isSuccess) {
                    val showcases = response.data.orEmpty().filter { it.tileName.equals(category, ignoreCase = true) }
                    Result.Success(showcases.toBusinessCatalog(category))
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
}
