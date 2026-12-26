package com.ooredoo_robot_app.data.remote.http.di.plans

import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import com.ooredoo_robot_app.data.remote.http.repository_impl.plans.PlansRepositoryImpl
import com.ooredoo_robot_app.domain.remote.http.repository.plans.PlansRepository
import com.ooredoo_robot_app.domain.remote.http.usecase.plans.GetPlansByNameUseCase
import com.ooredoo_robot_app.domain.remote.http.usecase.plans.GetPlansUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object PlansModule {
    @Provides
    fun providePlansRepository(
        ooredooApi: OoredooApi
    ): PlansRepository = PlansRepositoryImpl(
        ooredooApi
    )

    @Provides
    fun provideGetPlansUseCase(repository: PlansRepository) = GetPlansUseCase(repository)

    @Provides
    fun provideGetPlansByNameUseCase(repository: PlansRepository) = GetPlansByNameUseCase(repository)
}
