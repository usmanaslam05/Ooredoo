package com.ooredoo_robot_app.data.remote.http.repository_impl.all_services

import com.ooredoo_robot_app.data.remote.base.BaseRemote
import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import com.ooredoo_robot_app.data.remote.base.BaseResponseData
import com.ooredoo_robot_app.data.remote.http.dto.all_services.ServiceProductData
import com.ooredoo_robot_app.data.remote.http.mapper.all_services.toDomain
import com.ooredoo_robot_app.data.remote.http.mapper.b2b.toBusinessServices
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesContent
import com.ooredoo_robot_app.domain.remote.http.repository.all_services.AllServicesRepo
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result

private typealias ServicesResponse = BaseResponseData<List<ServiceProductData>>

class AllServicesRepositoryImpl(
    private val api: OoredooApi
) : BaseRemote(), AllServicesRepo {

    override suspend fun getAllServices(
        audience: AllServicesAudience
    ): Result<AllServicesContent> = try {
        if (audience == AllServicesAudience.Business) loadBusinessServices()
        else when (val result = loadServices()) {
            is Result.Success -> {
                Result.Success(result.data.toDomain(audience))
            }
            is Result.Error -> result
        }
    } catch (exception: Exception) {
        Result.Error(Errors.UnknownError(exception))
    }

    /** Business tab: categories of the B2B showcases. */
    private suspend fun loadBusinessServices(): Result<AllServicesContent> =
        when (val result = getResult { api.getB2bShowcases() }) {
            is Result.Error -> result
            is Result.Success -> {
                val response = result.data
                if (response.isSuccess) {
                    Result.Success(response.data.orEmpty().toBusinessServices())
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

    private suspend fun loadServices(): Result<ServicesResponse> = run {
        when (val result = getResult { api.getAllServices() }) {
            is Result.Error -> result
            is Result.Success -> {
                val response = result.data
                // the body has its own status: "Success": "True", "StatusCode": "200"
                if (response.isSuccess) {
                    result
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
}
