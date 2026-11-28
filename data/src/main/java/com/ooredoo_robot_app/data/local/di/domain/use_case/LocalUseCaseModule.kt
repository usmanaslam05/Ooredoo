package com.ooredoo_robot_app.data.local.di.domain.use_case

import com.ooredoo_robot_app.domain.local.repository.SampleRobotRepo
import com.ooredoo_robot_app.domain.local.usecase.SampleRobotUseCase
import com.ooredoo_robot_app.domain.remote.http.repository.WelcomeMessageRepository
import com.ooredoo_robot_app.domain.remote.http.usecase.GetWelcomeMessageUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object LocalUseCaseModule {
    @Provides
    fun provideSampleRobotUseCase(
        repository: SampleRobotRepo,
    ): SampleRobotUseCase = SampleRobotUseCase(repository)

    @Provides
    fun provideGetWelcomeMessageUseCase(
        repository: WelcomeMessageRepository
    ): GetWelcomeMessageUseCase = GetWelcomeMessageUseCase(repository)
}