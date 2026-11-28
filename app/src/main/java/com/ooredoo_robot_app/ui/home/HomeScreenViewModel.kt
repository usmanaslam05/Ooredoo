package com.ooredoo_robot_app.ui.home

import com.ooredoo_robot_app.base.BaseViewModel

data class HomeScreenState(
    val title: String = "Welcome to GoBot",
    val description: String = "What would you like to explore?",
    val boothsAction: String = "Explore booths",
    val scheduleAction: String = "View schedule"
)

class HomeScreenViewModel : BaseViewModel<HomeScreenState>() {
    override fun createInitialState() = HomeScreenState()
}
