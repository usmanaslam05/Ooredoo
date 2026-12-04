package com.ooredoo_robot_app.data.remote.http.api.plans

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
}
