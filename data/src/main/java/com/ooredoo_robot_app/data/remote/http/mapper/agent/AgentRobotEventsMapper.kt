package com.ooredoo_robot_app.data.remote.http.mapper.agent

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.BoothRecommendations
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.ToolCommand
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.TourUpdate

/** Json of tool.command; throws when the json is invalid or has no call id. */
fun toolCommandFromJson(json: String): ToolCommand {
    val data = JsonParser.parseString(json).asJsonObject
    val callId = data.text("call_id")
    require(callId.isNotBlank()) { "Payload has no call_id" }
    val arguments = data.get("arguments")?.takeIf { it.isJsonObject }?.asJsonObject
    return ToolCommand(callId, data.text("name"), arguments?.text("destination").orEmpty())
}

/** Json of ui.tour; throws when the json is invalid. */
fun tourUpdateFromJson(json: String): TourUpdate {
    val data = JsonParser.parseString(json).asJsonObject
    return TourUpdate(
        status = data.text("status"),
        mode = data.text("mode"),
        stops = data.items("stops").mapNotNull { it.asText() },
        stop = data.text("stop").toIntOrNull() ?: 0,
        next = data.text("next").takeIf { it.isNotBlank() }
    )
}

/** Json of ui.recommendations; "booths" can be null. */
fun boothRecommendationsFromJson(json: String): BoothRecommendations {
    val data = JsonParser.parseString(json).asJsonObject
    val booths = data.items("booths").mapNotNull { it.takeIf(JsonElement::isJsonObject)?.asJsonObject }
    return BoothRecommendations(
        requestId = data.text("request_id").takeIf { it.isNotBlank() },
        booths = booths.map { it.text("name") }.filter { it.isNotBlank() },
        reasons = booths
            .filter { it.text("name").isNotBlank() && it.text("reason").isNotBlank() }
            .associate { it.text("name") to it.text("reason") }
    )
}

private fun JsonObject.items(key: String): List<JsonElement> =
    get(key)?.takeIf { it.isJsonArray }?.asJsonArray?.toList().orEmpty()

private fun JsonElement.asText(): String? =
    takeIf { it.isJsonPrimitive }?.asString?.trim()?.takeIf { it.isNotBlank() }

private fun JsonObject.text(key: String) = get(key)?.asText().orEmpty()
