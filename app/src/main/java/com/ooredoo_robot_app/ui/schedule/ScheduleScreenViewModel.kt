package com.ooredoo_robot_app.ui.schedule

import com.ooredoo_robot_app.base.BaseViewModel

data class ScheduleScreenState(
    val title: String = "Event schedule",
    val description: String = "Talks and sessions will appear here."
)

class ScheduleScreenViewModel : BaseViewModel<ScheduleScreenState>() {
    override fun createInitialState() = ScheduleScreenState()
}
