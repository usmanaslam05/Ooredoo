package com.ooredoo_robot_app.ui.booths

import com.ooredoo_robot_app.base.BaseViewModel

data class BoothsScreenState(
    val title: String = "Explore booths",
    val description: String = "Discover exhibitors and find the Ooredoo booth.",
    val scheduleAction: String = "View schedule"
)

class BoothsScreenViewModel : BaseViewModel<BoothsScreenState>() {
    override fun createInitialState() = BoothsScreenState()
}
