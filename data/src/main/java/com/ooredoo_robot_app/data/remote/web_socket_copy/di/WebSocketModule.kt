package com.ooredoo_robot_app.data.remote.web_socket_copy.di

import com.google.gson.Gson
import com.ooredoo_robot_app.data.BuildConfig
import com.ooredoo_robot_app.data.remote.web_socket_copy.core.WebSocketClient
import com.ooredoo_robot_app.data.remote.web_socket_copy.core.WebSocketConfig
import com.ooredoo_robot_app.data.remote.web_socket_copy.datasource.WebSocketDataSource
import com.ooredoo_robot_app.data.remote.web_socket_copy.datasource.WebSocketDataSourceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Properties
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WebSocketModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideWebSocketConfig(): WebSocketConfig {
        return WebSocketConfig(
            url = BuildConfig.OOREDOO_WEB_SOCKET_URL
        )
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        config: WebSocketConfig
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(
                config.connectTimeoutSeconds,
                TimeUnit.SECONDS
            )
            .readTimeout(0, TimeUnit.SECONDS)
            .pingInterval(
                config.pingIntervalSeconds,
                TimeUnit.SECONDS
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideWebSocketRequest(
        config: WebSocketConfig
    ): Request {

        val url = config.url
            .replaceFirst("wss://", "https://")
            .replaceFirst("ws://", "http://")
            .toHttpUrl()
            .newBuilder()
            .addQueryParameter("device_id", "kiosk-1")//FIXME
            .addQueryParameter("lang", "en")//FIXME
            .addQueryParameter("format", "envelope")
            .addQueryParameter(
                "subscription-key",
                BuildConfig.APIM_SUBSCRIPTION_KEY
            )
            .build()

        return Request.Builder()
            .url(url)
            .build()
    }

    @Provides
    @Singleton
    fun provideWebSocketClient(
        okHttpClient: OkHttpClient,
        request: Request
    ): WebSocketClient {
        return WebSocketClient(
            okHttpClient = okHttpClient,
            request = request
        )
    }

    @Provides
    @Singleton
    fun provideWebSocketDataSource(
        client: WebSocketClient
    ): WebSocketDataSource {
        return WebSocketDataSourceImpl(client)
    }
}




//package com.ooredoo_robot_app.data.remote.web_socket_copy.di
//
//import com.ooredoo_robot_app.data.BuildConfig
//import com.ooredoo_robot_app.data.remote.web_socket_copy.core.WebSocketClient
//import com.ooredoo_robot_app.data.remote.web_socket_copy.core.WebSocketConfig
//import com.ooredoo_robot_app.data.remote.web_socket_copy.datasource.WebSocketDataSource
//import com.ooredoo_robot_app.data.remote.web_socket_copy.datasource.WebSocketDataSourceImpl
//import com.google.gson.Gson
//import dagger.Module
//import dagger.Provides
//import dagger.hilt.InstallIn
//import dagger.hilt.components.SingletonComponent
//import okhttp3.OkHttpClient
//import okhttp3.Request
//import javax.inject.Singleton
//
//@Module
//@InstallIn(SingletonComponent::class)
//object WebSocketModule {
//
//    @Provides
//    @Singleton
//    fun provideGson(): Gson = Gson()
//
//    @Provides
//    @Singleton
//    fun provideWebSocketConfig(): WebSocketConfig {
//        return WebSocketConfig(
//            url = BuildConfig.OOREDOO_WEB_SOCKET_URL
//        )
//    }
//
//    @Provides
//    @Singleton
//    fun provideOkHttpClient(
//        config: WebSocketConfig
//    ): OkHttpClient {
//        return OkHttpClient.Builder()
//            .connectTimeout(
//                config.connectTimeoutSeconds,
//                java.util.concurrent.TimeUnit.SECONDS
//            )
//            .readTimeout(0, java.util.concurrent.TimeUnit.SECONDS)
//            .pingInterval(
//                config.pingIntervalSeconds,
//                java.util.concurrent.TimeUnit.SECONDS
//            )
//            .build()
//    }
//
//    @Provides
//    @Singleton
//    fun provideWebSocketRequest(
//        config: WebSocketConfig
//    ): Request {
//
//        return Request.Builder()
//            .url(config.url)
//            .build()
//    }
//
//    @Provides
//    @Singleton
//    fun provideWebSocketClient(
//        okHttpClient: OkHttpClient,
//        request: Request
//    ): WebSocketClient {
//        return WebSocketClient(
//            okHttpClient = okHttpClient,
//            request = request
//        )
//    }
//
//    @Provides
//    @Singleton
//    fun provideWebSocketDataSource(
//        client: WebSocketClient
//    ): WebSocketDataSource {
//        return WebSocketDataSourceImpl(client)
//    }
//}
