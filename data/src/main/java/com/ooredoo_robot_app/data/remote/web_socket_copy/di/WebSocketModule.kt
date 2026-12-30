package com.ooredoo_robot_app.data.remote.web_socket_copy.di

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import com.google.gson.Gson
import com.ooredoo_robot_app.data.BuildConfig
import com.ooredoo_robot_app.data.remote.network.ApimKeyInterceptor
import com.ooredoo_robot_app.data.remote.web_socket_copy.core.WebSocketClient
import com.ooredoo_robot_app.data.remote.web_socket_copy.core.WebSocketConfig
import com.ooredoo_robot_app.data.remote.web_socket_copy.datasource.WebSocketDataSource
import com.ooredoo_robot_app.data.remote.web_socket_copy.datasource.WebSocketDataSourceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import java.util.Locale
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
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.HEADERS // Shows full URL, query params, and headers
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        loggingInterceptor: HttpLoggingInterceptor,
        config: WebSocketConfig
    ): OkHttpClient {
        return OkHttpClient.Builder()
            // The request is built once, so the language is set again on every connect: the visitor
            // can change the application language at any time.
            .addInterceptor { chain ->
                val request = chain.request()
                chain.proceed(
                    request.newBuilder()
                        .url(
                            request.url.newBuilder()
                                .setQueryParameter("lang", getCurrentLanguage(context))
                                .build()
                        )
                        .build()
                )
            }
            .addInterceptor(loggingInterceptor)
            // After the logging interceptor, so the key is not logged
            .addInterceptor(ApimKeyInterceptor())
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
        @ApplicationContext context: Context,
        config: WebSocketConfig
    ): Request {
        val deviceId = getDeviceId(context)
        val language = getCurrentLanguage(context)


        val url = config.url
            .replaceFirst("wss://", "https://")
            .replaceFirst("ws://", "http://")
            .toHttpUrl()
            .newBuilder()
            .addQueryParameter("device_id", deviceId)
            .addQueryParameter("lang", language)
            .addQueryParameter("format", "envelope")
            .build()

        return Request.Builder()
            .url(url)
            .build()
    }

    @SuppressLint("HardwareIds")
    private fun getDeviceId(context: Context): String {
        return Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown-device"
    }

    private fun getCurrentLanguage(context: Context): String {
        // The application language (en / ar), also after it was changed in the app
        return context.resources.configuration.locales[0].language
            .ifEmpty { Locale.getDefault().language }
            .ifEmpty { "en" }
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
