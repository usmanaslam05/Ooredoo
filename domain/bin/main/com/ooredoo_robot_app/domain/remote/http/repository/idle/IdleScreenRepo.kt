package com.ooredoo_robot_app.domain.remote.http.repository.idle

import com.ooredoo_robot_app.domain.remote.http.model.idle.IdlePromotion
import com.ooredoo_robot_app.domain.utils.Result

interface IdleScreenRepo {
    suspend fun getIdlePromotions(robotId: String): Result<List<IdlePromotion>>
    suspend fun getIdleVide(robotId: String): Result<String>
}