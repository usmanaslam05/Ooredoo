package com.ooredoo_robot_app.utils

object OoredooAppConstants {
    const val EVENT_SENDING_MESSAGE = "USER_MESSAGE"
    const val EVENT_NAVIGATE = "NAVIGATE"
    const val EVENT_SERVER_MESSAGE = "SERVER_MESSAGE"
    const val EVENT_ACTION = "EVENT_ACTION"
    const val EVENT_SERVER_STATUS = "SERVER_STATUS"
    const val EVENT_I_DONT_KNOW = "I_DONT_KNOW"
    const val EVENT_REPEATED_SPEECH = "EVENT_REPEATED_SPEECH"
    const val PLAN_PRODUCT_DATA = "PLAN_PRODUCT_DATA"
    const val SILENCE_DETECTED = "SILENCE_DETECTED"
    // FIXME: confirm the event name with the server team
    const val EVENT_ASK_QUESTION = "ASK_QUESTION"
    const val STATUS = "status"
    const val VIDEO_URL = "videoUrl"
    const val STATUS_OK = 200
    const val STATUS_FAILED = 100
    const val SCREEN = "screen"
    const val ACTION = "action"
    const val LANGUAGE = "language"
    const val HOME = "home"
    const val IDLE = "idle"
    const val ALL_SERVICES = "all_services"
    const val PLANS = "plans"
    const val PLAN = "plan"
    const val CHANGE_LANGUAGE = "CHANGE_LANGUAGE"

    /* Agent web socket events (envelope format), see the websocket messages document */
    const val AGENT_STATE = "ui.state"
    const val AGENT_INPUT = "ui.input"
    const val AGENT_TRANSCRIPT = "ui.transcript"
    const val AGENT_PHRASE = "ui.phrase"
    const val AGENT_INTERRUPT = "ui.interrupt"
    const val AGENT_INACTIVITY = "ui.inactivity"
    const val AGENT_LANGUAGE = "ui.language"
    const val CONFIRM_END = "ui.confirm_end"
    const val AGENT_ERROR = "agent.error"
    const val AGENT_SESSION = "ui.session"
    const val AGENT_FEEDBACK = "ui.feedback"
    const val AGENT_SHOW_PLANS = "ui.show_plans"
    const val AGENT_DISMISS = "ui.dismiss"
    const val AGENT_FALLBACK = "ui.fallback"
    const val AGENT_ACK = "ack"
    const val AGENT_ASSIST = "ui.assist"
    const val AGENT_SUGGESTIONS = "ui.suggestions"
    const val AGENT_COMPARE_SUMMARY = "ui.compare_plan_summary"
    /* events the app does not act on yet */
    val AGENT_LOG_ONLY = setOf("tool.command", "ui.navigation", "ui.tour")
    const val AGENT_AUDIO_DELTA = "response.audio.delta"
    const val SEND_CHAT_MESSAGE = "chat.message"
    const val SEND_BUTTON_PRESS = "button.press"
    const val SCREEN_PLAN_SELECTED = "screen.plan_selected"
    const val SUGGESTION_SELECTED = "suggestion.selected"
    const val SCREEN_PLANS_COMPARED = "screen.plans_compared"
    const val SESSION_END_REQUEST = "session.end"
    const val SEND_AUDIO = "input_audio_buffer.append"
}