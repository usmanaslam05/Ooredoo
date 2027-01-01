package com.ooredoo_robot_app.data.remote.network

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Sends "+" in a path as "%2B", as in "Home+ Plans". Retrofit leaves it as it is,
 * and the server then answers 404. Query values are already encoded by Retrofit.
 */
class PlusEncodingInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        if ('+' !in path) return chain.proceed(request)
        val url = request.url.newBuilder().encodedPath(path.replace("+", "%2B")).build()
        return chain.proceed(request.newBuilder().url(url).build())
    }
}
