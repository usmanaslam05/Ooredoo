package com.ooredoo_robot_app.data.remote.http.api.plans

import com.ooredoo_robot_app.data.remote.http.api.all_services.AllServicesMockData
import com.ooredoo_robot_app.domain.remote.http.model.all_services.AllServicesAudience
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlansMockDataTest {
    @Test
    fun `every personal service has a matching plans catalog`() {
        val serviceIds = listOf(
            "home_internet",
            "devices",
            "postpaid",
            "prepaid",
            "family_plans",
            "kids_plans",
            "data_sim",
            "visitor_sim",
            "switch_to_ooredoo",
            "esim",
            "recharge",
            "pay_bills",
            "nojoom",
            "addons",
            "roaming",
            "ooredoo_money"
        )

        serviceIds.forEach { serviceId ->
            val catalog = PlansMockData.getPlans(serviceId)
            assertNotNull(catalog)
            assertEquals(serviceId, catalog?.serviceId)
        }
    }

    @Test
    fun `every business service has a matching non-empty plans catalog`() {
        val services = AllServicesMockData
            .getAllServices(AllServicesAudience.Business)
            .services

        services.forEach { service ->
            val catalog = PlansMockData.getPlans(service.id)
            assertNotNull("Missing catalog for ${service.id}", catalog)
            assertEquals(service.id, catalog?.serviceId)
            assertTrue("No offers for ${service.id}", catalog?.plans?.isNotEmpty() == true)
        }
    }

    @Test
    fun `unknown service id has no catalog`() {
        assertNull(PlansMockData.getPlans("unknown_service"))
    }

    @Test
    fun `postpaid catalog contains both postpaid plan families`() {
        val catalog = PlansMockData.getPlans("postpaid")
        assertNotNull(catalog)
        val plans = catalog?.plans.orEmpty()

        assertEquals(
            setOf("Shahry+", "Qatarna+"),
            plans.map { it.category }.toSet()
        )
    }

    @Test
    fun `business connectivity catalogs contain published plan tiers`() {
        assertEquals(
            listOf("QR 135", "QR 200", "QR 300", "QR 500", "QR 750", "QR 1,000", "QR 1,500"),
            PlansMockData.getPlans("business_mobile_plans")?.plans?.map { it.price }
        )
        assertEquals(6, PlansMockData.getPlans("mobile_broadband")?.plans?.size)
        assertEquals(5, PlansMockData.getPlans("business_broadband")?.plans?.size)
        assertEquals(1, PlansMockData.getPlans("startup_solutions")?.plans?.size)
        assertEquals(4, PlansMockData.getPlans("fleet_management")?.plans?.size)
        assertEquals(4, PlansMockData.getPlans("goconnect")?.plans?.size)
        assertEquals(15, PlansMockData.getPlans("ooredoo_tv_business")?.plans?.size)
        assertEquals(2, PlansMockData.getPlans("otv_enterprise")?.plans?.size)
    }
}
