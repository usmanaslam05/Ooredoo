package com.ooredoo_robot_app.domain.remote.http.usecase.all_services

import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesContent
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import com.ooredoo_robot_app.domain.remote.http.repository.all_services.AllServicesRepo
import com.ooredoo_robot_app.domain.remote.http.usecase.RemoteBaseUseCase
import com.ooredoo_robot_app.domain.utils.Result

class GetAllServicesDataUseCase(
    private val repo: AllServicesRepo
) : RemoteBaseUseCase<GetAllServicesDataUseCase.Params, Result<AllServicesContent>> {
    override suspend fun invoke(params: Params): Result<AllServicesContent> =
        repo.getAllServices(params.audience)

    data class Params(val audience: AllServicesAudience)
}
