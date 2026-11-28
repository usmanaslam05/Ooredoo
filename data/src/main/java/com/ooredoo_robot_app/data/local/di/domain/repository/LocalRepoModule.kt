package com.ooredoo_robot_app.data.local.di.domain.repository

import com.ooredoo_robot_app.data.local.repository_impl.SampleRobotImpl
import com.ooredoo_robot_app.data.local.repository_impl.WelcomeMessageRepositoryImpl
import com.ooredoo_robot_app.domain.local.repository.SampleRobotRepo
import com.ooredoo_robot_app.domain.remote.http.repository.WelcomeMessageRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object LocalRepoModule {
    @Provides
    fun provideSampleRobotRepo(): SampleRobotRepo =
        SampleRobotImpl()

    @Provides
    fun provideWelcomeMessageRepository(): WelcomeMessageRepository =
        WelcomeMessageRepositoryImpl()
}