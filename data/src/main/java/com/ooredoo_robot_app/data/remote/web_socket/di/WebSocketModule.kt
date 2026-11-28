package com.ooredoo_robot_app.data.remote.web_socket.di

import com.ooredoo_robot_app.data.remote.web_socket.repository_impl.WebSocketRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WebSocketModule {

    @Provides
    @Singleton
     fun provideWebSocketRepository(
        okHttpClient: OkHttpClient
    ): WebSocketRepositoryImpl = WebSocketRepositoryImpl(okHttpClient)
}
