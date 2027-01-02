package com.ooredoo_robot_app.domain.remote.web_socket_copy.model

/** tool.command: the agent asks the robot to act, answered with tool.result and the same [callId]. */
data class ToolCommand(
    val callId: String,
    val name: String,
    val destination: String
)

/** ui.tour. [stops] are the stops this robot does; [stop] and [next] come with "continue". */
data class TourUpdate(
    val status: String,
    val mode: String,
    val stops: List<String>,
    val stop: Int,
    val next: String?
)

/** ui.recommendations: [booths] is empty when there is nothing to recommend yet. */
data class BoothRecommendations(
    val requestId: String?,
    val booths: List<String>,
    /** Why a booth is suggested, by booth name; only those the agent gave a reason for. */
    val reasons: Map<String, String> = emptyMap()
)
