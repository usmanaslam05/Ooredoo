package com.ooredoo_robot_app.data.remote.repository_impl

import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import com.ooredoo_robot_app.data.remote.network.PlusEncodingInterceptor
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PlusEncodingTest {

    @Test
    fun plusInACategoryIsSentEncoded() = runBlocking {
        var url: HttpUrl? = null
        val client = OkHttpClient.Builder()
            .addInterceptor(PlusEncodingInterceptor())
            .addInterceptor { chain ->
                url = chain.request().url
                okhttp3.Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("""{"Success":true,"StatusCode":200,"Data":[]}""".toResponseBody(null))
                    .build()
            }
            .build()
        val api = Retrofit.Builder()
            .baseUrl("https://localhost/api/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OoredooApi::class.java)

        api.getPlansByCategory("Home+ Plans", "B2C")

        assertEquals("/api/product-plans/category/Home%2B%20Plans", url?.encodedPath)
        assertEquals("businessModel=B2C", url?.encodedQuery)
    }
}
