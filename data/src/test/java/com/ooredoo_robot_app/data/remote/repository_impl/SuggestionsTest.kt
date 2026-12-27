package com.ooredoo_robot_app.data.remote.repository_impl

import com.ooredoo_robot_app.data.remote.http.mapper.plans.planRequestFromJson
import com.ooredoo_robot_app.data.remote.http.mapper.plans.suggestionsFromJson
import com.ooredoo_robot_app.domain.remote.http.model.chat.ChatSuggestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SuggestionsTest {

    @Test
    fun `reads id, type and text in order`() {
        val json = """{"turn":7,"language":"en","suggestions":[
            {"id":"s4-1","type":"more_plans","text":"View more postpaid plans"},
            {"id":"s4-2","type":"question","text":"What does Shahry+ Go include?"}]}"""

        assertEquals(
            listOf(
                ChatSuggestion("s4-1", "more_plans", "View more postpaid plans"),
                ChatSuggestion("s4-2", "question", "What does Shahry+ Go include?")
            ),
            suggestionsFromJson(json)
        )
    }

    @Test
    fun `an empty list removes the buttons`() {
        assertEquals(emptyList<ChatSuggestion>(), suggestionsFromJson("""{"suggestions":[]}"""))
    }

    @Test
    fun `skips items without id or text and keeps three at most`() {
        val items = listOf("""{"text":"no id"}""", """{"id":"x"}""") +
            (1..4).map { """{"id":"s$it","type":"question","text":"Q$it"}""" }

        val result = suggestionsFromJson("""{"suggestions":[${items.joinToString()}]}""")

        assertEquals(listOf("s1", "s2", "s3"), result.map { it.id })
    }

    @Test
    fun `a payload without the array is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { suggestionsFromJson("""{"turn":1}""") }
    }

    @Test
    fun `only a view more list is longer than eight plans`() {
        val plans = (1..12).joinToString { """{"name":"Plan $it","source":"website"}""" }

        val normal = planRequestFromJson("""{"source":"website","plans":[$plans]}""", 1)
        val more = planRequestFromJson("""{"source":"website","origin":"more","plans":[$plans]}""", 2)

        assertEquals(8, normal?.names?.size)
        assertEquals(12, more?.names?.size)
    }
}
