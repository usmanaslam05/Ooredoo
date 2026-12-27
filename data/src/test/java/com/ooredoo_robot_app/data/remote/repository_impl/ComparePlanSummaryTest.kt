package com.ooredoo_robot_app.data.remote.repository_impl

import com.ooredoo_robot_app.data.remote.http.mapper.plans.comparePlanSummaryFromJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ComparePlanSummaryTest {

    @Test
    fun `reads the answer to a screen comparison`() {
        val result = comparePlanSummaryFromJson(
            """{"status":"ok","plans":["Shahry+ Go","Shahry+ Super"],"summary":"More data.",
                "origin":"screen","request_id":"r-20"}"""
        )

        assertEquals(listOf("Shahry+ Go", "Shahry+ Super"), result.plans)
        assertEquals("More data.", result.summary)
        assertEquals("r-20", result.requestId)
        assertEquals(false, result.isVoice)
    }

    @Test
    fun `a voice comparison has no request id`() {
        val result = comparePlanSummaryFromJson(
            """{"status":"ok","plans":["A","B"],"summary":"S","origin":"voice"}"""
        )

        assertTrue(result.isVoice)
        assertNull(result.requestId)
    }

    @Test
    fun `there is no summary unless the status is ok`() {
        val result = comparePlanSummaryFromJson(
            """{"status":"not_found","plans":["A","B"],"summary":null,"msg":"No information","request_id":"r-20"}"""
        )

        assertNull(result.summary)
        assertEquals("not_found", result.status)
    }

    @Test
    fun `a payload without a status is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { comparePlanSummaryFromJson("""{"plans":[]}""") }
    }
}
