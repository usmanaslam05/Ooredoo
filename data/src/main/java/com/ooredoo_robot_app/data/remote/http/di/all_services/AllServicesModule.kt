package com.ooredoo_robot_app.data.remote.http.di.all_services

import com.ooredoo_robot_app.data.remote.http.repository_impl.all_services.AllServicesRepositoryImpl
import com.ooredoo_robot_app.domain.remote.http.repository.all_services.AllServicesRepo
import com.ooredoo_robot_app.domain.remote.http.usecase.all_services.GetAllServicesDataUseCase
import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AllServicesModule {
    @Provides
    @Singleton // keeps the cached response between the Personal and Business calls
    fun provideAllServicesRepo(
        ooredooApi: OoredooApi
    ): AllServicesRepo = AllServicesRepositoryImpl(ooredooApi)

    @Provides
    fun provideGetAllServicesDataUseCase(
        repository: AllServicesRepo
    ): GetAllServicesDataUseCase = GetAllServicesDataUseCase(repository)
}
