package com.ooredoo_robot_app.ui

data class AgentInputState(
    val voiceEnabled: Boolean,
    val textEnabled: Boolean,
    val reason: String?
)

data class AgentEventButton(val id: String, val label: String)

data class AgentInactivityState(
    val status: String,
    val seconds: Int?,
    val buttons: List<AgentEventButton>
)

data class AgentFeedbackOption(
    val value: String,
    val label: String
)

data class AgentFeedbackPrompt(
    val sessionId: String,
    val language: String,
    val show: String,
    val question: List<String>,
    val options: List<AgentFeedbackOption>,
    val acknowledgement: List<String>
)

data class AgentAcknowledgement(
    val requestId: String,
    val status: String,
    val event: String
)
