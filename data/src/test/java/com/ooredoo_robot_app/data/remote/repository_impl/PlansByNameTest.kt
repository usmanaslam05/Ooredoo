package com.ooredoo_robot_app.data.remote.repository_impl

import com.google.gson.Gson
import com.ooredoo_robot_app.data.remote.base.BaseResponseData
import com.ooredoo_robot_app.data.remote.http.dto.plans.PlanProductData
import com.ooredoo_robot_app.data.remote.http.api.OoredooApi
import com.ooredoo_robot_app.data.remote.http.mapper.plans.planRequestFromJson
import com.ooredoo_robot_app.data.remote.http.repository_impl.plans.PlansRepositoryImpl
import com.ooredoo_robot_app.domain.remote.http.model.plans.PlansCatalog
import com.ooredoo_robot_app.domain.utils.Result
import java.lang.reflect.Proxy
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PlansByNameTest {

    @Test
    fun websitePlansBecomeARequestInOrder() {
        val json = """{"turn":3,"source":"website","plans":[{"name":"Shahry+ Go","source":"website"},
            {"name":"Shahry+ Super"},{"name":""},{"name":"Business Internet","source":"b2b"}]}"""

        val request = planRequestFromJson(json, id = 1)

        assertEquals(listOf("Shahry+ Go", "Shahry+ Super"), request?.names)
        assertEquals("website", request?.source)
    }

    @Test
    fun otherSourcesAreNotRequested() {
        val json = """{"source":"showcases","plans":[{"name":"Edge AI Vision","source":"showcases"}]}"""

        assertNull(planRequestFromJson(json, id = 1))
    }

    @Test
    fun allNamesGoInOneRequest() = runBlocking {
        var url: HttpUrl? = null
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            url = chain.request().url
            okhttp3.Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body("""{"Success":true,"StatusCode":200,"data":[]}""".toResponseBody(null))
                .build()
        }.build()
        val api = Retrofit.Builder()
            .baseUrl("https://localhost/api/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OoredooApi::class.java)

        PlansRepositoryImpl(api).getPlansByName(listOf("Data SIM+ Super", "Shahry+ Shahid"))

        assertEquals("/api/product-plans/product-names", url?.encodedPath)
        assertEquals(
            "productNames=Data%20SIM%2B%20Super&productNames=Shahry%2B%20Shahid",
            url?.encodedQuery
        )
    }

    @Test
    fun failsWhenTheRequestFails() = runBlocking {
        val repository = PlansRepositoryImpl(api(code = 404))

        assertTrue(repository.getPlansByName(listOf("Missing")) is Result.Error)
    }

    @Test
    fun returnsThePlansOfTheResponse() = runBlocking {
        val repository = PlansRepositoryImpl(api(code = 200))

        val result = repository.getPlansByName(listOf("Shahry+ Super", "Shahry+ Go"))

        val catalog = (result as Result.Success<PlansCatalog>).data
        assertEquals(listOf("Shahry+ Super", "Shahry+ Go"), catalog.plans.map { it.name })
    }

    /* Only getPlansByName is used: one product per asked name, or the given error code. */
    private fun api(code: Int): OoredooApi = Proxy.newProxyInstance(
        OoredooApi::class.java.classLoader,
        arrayOf(OoredooApi::class.java)
    ) { _, _, args ->
        if (code != 200) {
            Response.error<Any>(code, "".toResponseBody(null))
        } else {
            val products = (args[0] as List<*>).map { name ->
                Gson().fromJson("""{"id":"$name","name":"$name"}""", PlanProductData::class.java)
            }
            Response.success(BaseResponseData("true", null, "200", null, products))
        }
    } as OoredooApi
}
