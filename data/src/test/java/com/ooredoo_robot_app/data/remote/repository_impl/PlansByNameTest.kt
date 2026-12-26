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
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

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
    fun oneMissingPlanDoesNotHideTheOthers() = runBlocking {
        val repository = PlansRepositoryImpl(api(failing = setOf("Missing")))

        val result = repository.getPlansByName(listOf("Shahry+ Super", "Missing", "Shahry+ Go"))

        val catalog = (result as Result.Success<PlansCatalog>).data
        assertEquals(listOf("Shahry+ Super", "Shahry+ Go"), catalog.plans.map { it.name })
    }

    @Test
    fun failsWhenNoPlanCouldBeLoaded() = runBlocking {
        val repository = PlansRepositoryImpl(api(failing = setOf("Missing")))

        assertTrue(repository.getPlansByName(listOf("Missing")) is Result.Error)
    }

    /* Only getPlansByName is used: one product named as asked, or 404 for the failing names. */
    private fun api(failing: Set<String>): OoredooApi = Proxy.newProxyInstance(
        OoredooApi::class.java.classLoader,
        arrayOf(OoredooApi::class.java)
    ) { _, _, args ->
        val name = args[0] as String
        if (name in failing) {
            Response.error<Any>(404, "".toResponseBody(null))
        } else {
            val product = Gson().fromJson("""{"id":"$name","name":"$name"}""", PlanProductData::class.java)
            Response.success(BaseResponseData("true", null, "200", null, listOf(product)))
        }
    } as OoredooApi
}
