package com.ooredoo_robot_app.data.remote.http.di.idle

import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import com.ooredoo_robot_app.data.remote.http.repository_impl.VoiceCommandRepositoryImpl
import com.ooredoo_robot_app.data.remote.http.repository_impl.idle.IdleScreenRepositoryImpl
import com.ooredoo_robot_app.domain.remote.http.repository.VoiceCommandRepository
import com.ooredoo_robot_app.domain.remote.http.repository.idle.IdleScreenRepo
import com.ooredoo_robot_app.domain.remote.http.usecase.GetVoiceCommandDestinationUseCase
import com.ooredoo_robot_app.domain.remote.http.usecase.idle.GetIdlePromotionsDataUseCase
import com.ooredoo_robot_app.domain.remote.http.usecase.idle.GetIdleVideoUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object IdleModule {
    @Provides
    fun provideIdleScreenUseCase(
        repository: IdleScreenRepo
    ): GetIdlePromotionsDataUseCase =
        GetIdlePromotionsDataUseCase(repository)
    @Provides
    fun provideIdleVideoUseCase(
        repository: IdleScreenRepo
    ): GetIdleVideoUseCase =
        GetIdleVideoUseCase(repository)

    @Provides
    fun provideIdleScreenRepo(
        ooredooApi: OoredooApi
    ): IdleScreenRepo = IdleScreenRepositoryImpl(
        idleApi = ooredooApi
    )
}