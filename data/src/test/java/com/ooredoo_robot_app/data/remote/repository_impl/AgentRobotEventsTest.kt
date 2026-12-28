package com.ooredoo_robot_app.data.remote.repository_impl

import com.ooredoo_robot_app.data.remote.http.mapper.agent.boothRecommendationsFromJson
import com.ooredoo_robot_app.data.remote.http.mapper.agent.toolCommandFromJson
import com.ooredoo_robot_app.data.remote.http.mapper.agent.tourUpdateFromJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentRobotEventsTest {

    @Test
    fun `navigate_to carries its call id and destination`() {
        val command = toolCommandFromJson(
            """{"call_id":"call_abc123","name":"navigate_to","arguments":{"destination":"Edge AI Vision"}}"""
        )

        assertEquals("call_abc123", command.callId)
        assertEquals("navigate_to", command.name)
        assertEquals("Edge AI Vision", command.destination)
    }

    @Test
    fun `a started tour holds only the stops this robot does`() {
        val tour = tourUpdateFromJson(
            """{"turn":1,"status":"started","mode":"full","stops":["Edge AI Vision","Sovereign AI Cloud"],
                "of":2,"skipped":["Campaign Studio"]}"""
        )

        assertEquals("started", tour.status)
        assertEquals(listOf("Edge AI Vision", "Sovereign AI Cloud"), tour.stops)
    }

    @Test
    fun `continue names the next stop and its number`() {
        val tour = tourUpdateFromJson("""{"status":"continue","next":"Sovereign AI Cloud","stop":2,"of":2}""")

        assertEquals(2, tour.stop)
        assertEquals("Sovereign AI Cloud", tour.next)
        assertNull(tourUpdateFromJson("""{"status":"stop","next":null}""").next)
    }

    @Test
    fun `recommendations list the booth names, and null means none`() {
        val some = boothRecommendationsFromJson(
            """{"booths":[{"name":"Sovereign AI Cloud","area":"internal"},{"name":"Edge AI Vision","area":"internal"}],
                "request_id":"r-15"}"""
        )
        val none = boothRecommendationsFromJson("""{"turn":1,"booths":null,"request_id":"r-15"}""")

        assertEquals("r-15", some.requestId)
        assertEquals(listOf("Sovereign AI Cloud", "Edge AI Vision"), some.booths)
        assertTrue(none.booths.isEmpty())
    }
}
