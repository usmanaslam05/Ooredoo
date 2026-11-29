package com.ooredoo_robot_app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ooredoo_robot_app.ui.all_services.AllServicesScreen
import com.ooredoo_robot_app.ui.booths.BoothsScreen
import com.ooredoo_robot_app.ui.home.HomeScreen
import com.ooredoo_robot_app.ui.idle.IdleScreen
import com.ooredoo_robot_app.ui.plans.PlansScreen
import com.ooredoo_robot_app.ui.schedule.ScheduleScreen
import com.ooredoo_robot_app.ui.welcome.GoBotWelcomeScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Welcome.route
) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Welcome.route) {
//            GoBotWelcomeScreen(
//                onStart = { navController.navigate(Screen.Home.route) }
//            )
//            IdleScreen()
//            AllServicesScreen()
            PlansScreen()
        }
        composable(Screen.Home.route) {
            HomeScreen(
//                onBack = { navController.popBackStack() },
//                onOpenBooths = { navController.navigate(Screen.Booths.route) },
//                onOpenSchedule = { navController.navigate(Screen.Schedule.route) }
            )
        }
        composable(Screen.Booths.route) {
            BoothsScreen(
                onBack = { navController.popBackStack() },
                onOpenSchedule = { navController.navigate(Screen.Schedule.route) }
            )
        }
        composable(Screen.Schedule.route) {
            ScheduleScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}