package com.ooredoo_robot_app.data.remote.http.di

import com.ooredoo_robot_app.data.remote.http.repository_impl.VoiceCommandRepositoryImpl
import com.ooredoo_robot_app.domain.remote.http.repository.VoiceCommandRepository
import com.ooredoo_robot_app.domain.remote.http.usecase.GetVoiceCommandDestinationUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object VoiceCommandModule {
    @Provides
    fun provideVoiceCommandRepository(): VoiceCommandRepository =
        VoiceCommandRepositoryImpl()

    @Provides
    fun provideVoiceCommandDestinationUseCase(
        repository: VoiceCommandRepository
    ): GetVoiceCommandDestinationUseCase =
        GetVoiceCommandDestinationUseCase(repository)
}
