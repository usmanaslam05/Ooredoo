package com.ooredoo_robot_app.navigation


/*
* This class is used to define the different screens in the app.*/
sealed class Screen(val route: String) {
    data object Welcome : Screen("welcome")
    data object Home : Screen("home")
    data object Booths : Screen("booths")
    data object Schedule : Screen("schedule")
}