package com.ooredoo_robot_app.data.remote.web_socket.di.domain.use_case

import com.ooredoo_robot_app.domain.remote.web_socket.repository.WebSocketRepository
import com.ooredoo_robot_app.domain.remote.web_socket.usecase.ConnectUseCase
import com.ooredoo_robot_app.domain.remote.web_socket.usecase.SendMessageUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WebSocketUseCaseModule {
    @Provides
    @Singleton
    fun provideConnectUseCase(
        repository: WebSocketRepository
    ): ConnectUseCase = ConnectUseCase(repository)

    @Provides
    @Singleton
    fun provideSendMessageUseCase(
        repository: WebSocketRepository
    ): SendMessageUseCase = SendMessageUseCase(repository)

}
