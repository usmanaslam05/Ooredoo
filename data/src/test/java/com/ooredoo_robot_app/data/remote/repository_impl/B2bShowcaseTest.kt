package com.ooredoo_robot_app.data.remote.repository_impl

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ooredoo_robot_app.data.remote.base.BaseResponseData
import com.ooredoo_robot_app.data.remote.http.dto.b2b.B2bShowcaseData
import com.ooredoo_robot_app.data.remote.http.mapper.b2b.toBusinessCatalog
import com.ooredoo_robot_app.data.remote.http.mapper.b2b.toBusinessServices
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class B2bShowcaseTest {

    private val response: BaseResponseData<List<B2bShowcaseData>> = Gson().fromJson(
        """{"success":true,"statusCode":200,"count":2,"data":[
            {"id":"wsq27-showcase-01","category":"","title":"GPU Bar: AI Compute on Demand",
             "description":"GPU-as-a-Service live.","partner":null,"uspSections":[]},
            {"id":"wsq27-startup-pods","category":"","title":"Startup Pods",
             "description":"Four startup pods.","recordType":"SupportingSection"}]}""",
        object : TypeToken<BaseResponseData<List<B2bShowcaseData>>>() {}.type
    )

    @Test
    fun `every showcase without a category gets its own tile, in order`() {
        assertTrue(response.isSuccess)
        val tiles = response.data.orEmpty().toBusinessServices().services

        assertEquals(listOf("GPU Bar: AI Compute on Demand", "Startup Pods"), tiles.map { it.title })
        assertEquals("GPU-as-a-Service live.", tiles.first().subtitle)
    }

    @Test
    fun `a showcase card carries its title and description`() {
        val card = response.data.orEmpty().take(1).toBusinessCatalog("GPU Bar").plans.single()

        assertEquals("GPU Bar: AI Compute on Demand", card.name)
        assertEquals("Showcase", card.category)
        assertEquals(listOf("GPU-as-a-Service live."), card.features)
    }
}
