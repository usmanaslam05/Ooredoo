package com.ooredoo_robot_app.utils.extensions

import android.util.Log
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.VoiceCommandDestination
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.WebSocketMessage
import com.ooredoo_robot_app.domain.utils.Result
//import com.ooredoo_robot_app.ui.VoiceCommandViewModel.Companion.TAG
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_NAVIGATE
import com.ooredoo_robot_app.utils.OoredooAppConstants.EVENT_SERVER_MESSAGE
import org.json.JSONObject
import java.util.Locale

/**
 * Resolves a screen from a server message:
 * - SERVER_MESSAGE: the typed text in data.message is matched with the same keyword matcher
 *   as voice commands, e.g. "home", "booths" or "open schedule".
 * - NAVIGATE: {"event":"NAVIGATE","data":{"screen":"home"}} with home, booths or schedule.
 * Anything else is ignored.
// */
//private suspend fun WebSocketMessage.toDestination(): VoiceCommandDestination? = when {
//    event.equals(EVENT_SERVER_MESSAGE, ignoreCase = true) -> msg?.let { resolveFromText(it) }
//    event.equals(EVENT_NAVIGATE, ignoreCase = true) -> resolveFromScreenField(payload)
//    else -> {
//        Log.d(WebSocketMessage::class.java.simpleName, "Not a navigation message, event='$event'")
//        null
//    }
//}
//
//
//private suspend fun resolveFromText(text: String): VoiceCommandDestination? =
//    when (val result = getVoiceCommandDestination(recognizedText = text, isPartial = false)) {
//        is com.ooredoo_robot_app.domain.utils.Result.Success -> result.data.takeIf { it != VoiceCommandDestination.UNKNOWN }
//            .also { if (it == null) Log.d(TAG, "No screen matched in server message '$text'") }
//        is Result.Error -> {
//            Log.e(TAG, "Could not resolve server message '$text': ${result.error.msg}")
//            null
//        }
//    }
//
//private fun resolveFromScreenField(payload: String?): VoiceCommandDestination? {
//    Log.d(TAG,"Payload: ${payload.toString()}")
//    val screen = runCatching { JSONObject(payload.orEmpty()).optString("screen") }
//        .getOrDefault("")
//    return when (screen.lowercase(Locale.ROOT)) {
//        "home" -> VoiceCommandDestination.HOME
//        "booth", "booths" -> VoiceCommandDestination.BOOTHS
//        "schedule" -> VoiceCommandDestination.SCHEDULE
//        "all_services" -> VoiceCommandDestination.ALL_SERVICES
//        "plans","plan" -> VoiceCommandDestination.SERVICE_PLANS
//        "welcome" -> VoiceCommandDestination.WELCOME
//        else -> {
//            Log.w(TAG, "NAVIGATE message with unknown screen: '$screen'")
//            null
//        }
//    }
//}