package com.ooredoo_robot_app.data.remote.web_socket_copy.di.domain.repo

import com.ooredoo_robot_app.data.remote.web_socket_copy.repo_impl.WebSocketRepositoryImpl
import com.ooredoo_robot_app.domain.remote.web_socket_copy.repository.WebSocketRepositoryCopy
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WebSocketCopyRepoModule {

    @Binds
    @Singleton
    abstract fun bindWebSocketRepositoryCopy(
        implementation: WebSocketRepositoryImpl
    ): WebSocketRepositoryCopy
}
