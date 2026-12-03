package com.ooredoo_robot_app.data.remote.http.repository_impl.all_services

import com.ooredoo_robot_app.data.remote.http.api.all_services.AllServicesMockData
import com.ooredoo_robot_app.data.remote.http.mapper.all_services.toDomain
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesContent
import com.ooredoo_robot_app.domain.remote.http.repository.all_services.AllServicesRepo
import com.ooredoo_robot_app.domain.utils.Errors
import com.ooredoo_robot_app.domain.utils.Result
import kotlinx.coroutines.delay

class AllServicesRepositoryImpl : AllServicesRepo {
    override suspend fun getAllServices(
        audience: AllServicesAudience
    ): Result<AllServicesContent> = try {
        delay(1000L)
        Result.Success(AllServicesMockData.getAllServices(audience).toDomain())
    } catch (exception: Exception) {
        Result.Error(Errors.UnknownError(exception))
    }
}
