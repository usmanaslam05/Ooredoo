package com.ooredoo_robot_app.ui

import androidx.compose.ui.res.stringResource
import androidx.annotation.StringRes
import com.ooredoo_robot_app.R
import androidx.compose.ui.graphics.Color
import com.ooredoo_robot_app.core.design_system.theme.BrandOrange
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.OnlineGreen

/**
 * What obot is doing, shown under its name on the chat screen while the web socket is connected.
 * [fromServer] maps the status the server sends in its SERVER_STATUS event.
 */
enum class BotStatus(@StringRes val labelRes: Int, val color: Color) {
    Ready(R.string.bot_status_ready, OnlineGreen),
    Listening(R.string.bot_status_listening, color = BrandRed),
    Thinking(R.string.bot_status_thinking, color = BrandOrange),
    Speaking(R.string.bot_status_speaking, color = BrandRed);

    companion object {
        /** ONLINE / LISTENING / THINKING / SPEAKING, anything else is shown as Ready. */
        fun fromServer(status: String?): BotStatus = when (status?.uppercase()) {
            "LISTENING" -> Listening
            "THINKING" -> Thinking
            "SPEAKING" -> Speaking
            else -> Ready
        }
    }
}
