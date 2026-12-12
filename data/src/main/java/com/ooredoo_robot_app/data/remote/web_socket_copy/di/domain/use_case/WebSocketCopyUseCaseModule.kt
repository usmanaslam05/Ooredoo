package com.ooredoo_robot_app.data.remote.web_socket_copy.di.domain.use_case

import com.ooredoo_robot_app.domain.remote.web_socket_copy.repository.WebSocketRepositoryCopy
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.ConnectUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.DisconnectUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.ObserveConnectionStateUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.ObserveMessagesUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.SendAudioUseCase
import com.ooredoo_robot_app.domain.remote.web_socket_copy.usecase.SendMessageUseCase
import com.ooredoo_robot_app.domain.utils.UseCaseLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WebSocketCopyUseCaseModule {

    @Provides
    @Singleton
    fun provideConnectUseCase(
        repository: WebSocketRepositoryCopy,
        logger: UseCaseLogger
    ): ConnectUseCase = ConnectUseCase(repository, logger)

    @Provides
    @Singleton
    fun provideDisconnectUseCase(
        repository: WebSocketRepositoryCopy,
        logger: UseCaseLogger
    ): DisconnectUseCase = DisconnectUseCase(repository, logger)

    @Provides
    @Singleton
    fun provideSendMessageUseCase(
        repository: WebSocketRepositoryCopy,
        logger: UseCaseLogger
    ): SendMessageUseCase = SendMessageUseCase(repository, logger)

    @Provides
    @Singleton
    fun provideSendAudioUseCase(
        repository: WebSocketRepositoryCopy,
        logger: UseCaseLogger
    ): SendAudioUseCase = SendAudioUseCase(repository, logger)

    @Provides
    @Singleton
    fun provideObserveConnectionStateUseCase(
        repository: WebSocketRepositoryCopy,
        logger: UseCaseLogger
    ): ObserveConnectionStateUseCase = ObserveConnectionStateUseCase(repository, logger)

    @Provides
    @Singleton
    fun provideObserveMessagesUseCase(
        repository: WebSocketRepositoryCopy,
        logger: UseCaseLogger
    ): ObserveMessagesUseCase = ObserveMessagesUseCase(repository, logger)
}
