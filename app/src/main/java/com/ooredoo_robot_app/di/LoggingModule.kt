package com.ooredoo_robot_app.di

import com.ooredoo_robot_app.domain.utils.UseCaseLogger
import com.ooredoo_robot_app.logging.AndroidUseCaseLogger
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LoggingModule {
    @Binds
    @Singleton
    abstract fun bindUseCaseLogger(impl: AndroidUseCaseLogger): UseCaseLogger
}
