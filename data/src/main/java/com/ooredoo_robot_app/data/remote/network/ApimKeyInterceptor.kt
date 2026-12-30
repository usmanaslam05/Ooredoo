package com.ooredoo_robot_app.data.remote.network

import com.ooredoo_robot_app.data.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds the APIM subscription key header to API calls and to the web socket connection. It goes only
 * over a secure connection to the APIM gateways, never to another server and never in the URL.
 */
class ApimKeyInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val isApim = request.url.isHttps && request.url.host in APIM_HOSTS
        if (!isApim || BuildConfig.APIM_SUBSCRIPTION_KEY.isBlank()) return chain.proceed(request)

        return chain.proceed(
            request.newBuilder()
                .header(HEADER, BuildConfig.APIM_SUBSCRIPTION_KEY)
                .build()
        )
    }

    private companion object {
        const val HEADER = "Ocp-Apim-Subscription-Key"
        val APIM_HOSTS = setOf(
            "ai-hub-apim-non-prod.ooredoo.qa",
            "apim-ai-hub-non-prod.azure-api.net"
        )
    }
}
