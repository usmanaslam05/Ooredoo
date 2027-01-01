package com.ooredoo_robot_app.data.remote.network

import com.google.gson.Gson
import com.ooredoo_robot_app.data.BuildConfig
import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
//import com.ooredoo_robot_app.data.remote.web_socket.repository_impl.AppWebSocketListener
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton


const val OoredooApiName = "OoredooApi"

@Module
@InstallIn(SingletonComponent::class)
object RemoteNetworkClient {

    // Commented out: duplicate OkHttpClient binding. The client is now provided by
    // web_socket_copy/di/WebSocketModule.kt.
//    @Provides
//    @Singleton
//    fun provideOkHttpClient(): OkHttpClient {
//
//        return OkHttpClient.Builder()
//            .connectTimeout(30, TimeUnit.SECONDS)
//            .readTimeout(0, TimeUnit.MILLISECONDS)
//            .writeTimeout(30, TimeUnit.SECONDS)
//            .pingInterval(20, TimeUnit.SECONDS)
//            .retryOnConnectionFailure(true)
//            .build()
//    }

    /* For HTTP/HTTPS */

    @Provides
    @Singleton
    @Named(OoredooApiName)
    fun createApiClient(
        gson: Gson,
        okHttpClient: OkHttpClient
    ): Retrofit{
        // The shared client already adds the APIM key; only API calls are written to the log screen
        val apiClient = okHttpClient.newBuilder()
            // before the log, so that the log shows the URL that is sent
            .addInterceptor(PlusEncodingInterceptor())
            .apply{ if (BuildConfig.DEBUG) addInterceptor(ApiLogInterceptor()) }
            .build()

        return Retrofit.Builder().baseUrl(BuildConfig.OOREDOO_DEV_URL).addConverterFactory(
            GsonConverterFactory.create(gson)
        ).client(apiClient).build()
    }

    @Provides
    fun provideOoredooApi(
        @Named(OoredooApiName) retrofit: Retrofit
    ): OoredooApi = retrofit.create(OoredooApi::class.java)


    /* For Web Socket */

//    @Provides
//    @Singleton
//    fun provideWebSocketClient(
//        okHttpClient: OkHttpClient,
////        listener: AppWebSocketListener
//    ): WebSocket{
//        val request = Request.Builder().url(
//            BuildConfig.OOREDOO_WEB_SOCKET_URL
//        ).build()
//
//        return okHttpClient.newWebSocket(
//            request,
////            listener = listener
//        )
//    }
}
