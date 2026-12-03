package com.ooredoo_robot_app.domain.remote.http.repository.all_services

import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesContent
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import com.ooredoo_robot_app.domain.utils.Result

interface AllServicesRepo {
    suspend fun getAllServices(audience: AllServicesAudience): Result<AllServicesContent>
}
