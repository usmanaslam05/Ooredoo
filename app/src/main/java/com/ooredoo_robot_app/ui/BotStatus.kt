package com.ooredoo_robot_app.ui

import android.R
import androidx.compose.ui.graphics.Color
import com.ooredoo_robot_app.core.design_system.theme.BrandOrange
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.OnlineGreen

/**
 * What obot is doing, shown under its name on the chat screen while the web socket is connected.
 * [fromServer] maps the status the server sends in its SERVER_STATUS event.
 */
enum class BotStatus(val label: String, val color: Color) {
    Ready("Ready", OnlineGreen),
    Listening("Listening", color = BrandRed),
    Thinking("Thinking ...", color = BrandOrange),
    Speaking("Speaking ...", color = BrandRed);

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
