package com.ooredoo_robot_app.domain.remote.http.repository.home

import com.ooredoo_robot_app.domain.remote.http.model.home.HomeCategory
import com.ooredoo_robot_app.domain.remote.http.model.home.HomePromotion
import com.ooredoo_robot_app.domain.utils.Result

interface HomeScreenRepo {
    suspend fun getHomePromotions(): Result<List<HomePromotion>>
    suspend fun getHomeCategories(): Result<List<HomeCategory>>
}
