package com.ooredoo_robot_app.navigation


/*
* This class is used to define the different screens in the app.*/
sealed class Screen(val route: String) {
    data object Welcome : Screen("welcome")
    data object Home : Screen("home")
    data object AllServices : Screen("all_services")
    data object Plans : Screen("plans/{serviceId}") {
        const val serviceIdArg = "serviceId"

        fun createRoute(serviceId: String) = "plans/$serviceId"
    }

    data object QuickExplore : Screen("quick_explore/{quickExplore}") {
        const val quickExploreArg = "quickExplore"

        fun createRoute(quickExplore: Boolean) = "quick_explore/$quickExplore"
    }
    data object Booths : Screen("booths")
    data object Schedule : Screen("schedule")
}