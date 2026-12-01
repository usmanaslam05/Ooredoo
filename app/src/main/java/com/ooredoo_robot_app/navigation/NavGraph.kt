package com.ooredoo_robot_app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ooredoo_robot_app.ui.all_services.AllServicesScreen
import com.ooredoo_robot_app.ui.booths.BoothsScreen
import com.ooredoo_robot_app.ui.home.HomeScreen
import com.ooredoo_robot_app.ui.idle.IdleScreen
import com.ooredoo_robot_app.ui.plans.PlansScreen
import com.ooredoo_robot_app.ui.schedule.ScheduleScreen

/*
 * App flow:
 *  Idle (tap) -> Home -> Postpaid / Prepaid / Business / View offer -> Plans
 *                     -> View all services -> All Plans & Services -> any tile -> Plans
 *                     -> Find a booth -> Booths -> Schedule
 *  "End conversation" (any screen with the chat) -> End session? -> How was your session? -> Thanks -> Idle
 */
@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Welcome.route
) {
    var sessionStep by remember { mutableStateOf(SessionEndStep.None) }
    val endConversation = { sessionStep = SessionEndStep.Confirm }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Welcome.route) {
            IdleScreen(/*onStart = { navController.navigate(Screen.Home.route) }*/)
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onOpenPlans = { navController.navigate(Screen.Plans.route) },
                onOpenAllServices = { navController.navigate(Screen.AllServices.route) },
                onOpenBooths = { navController.navigate(Screen.Booths.route) }
            )
        }
        composable(Screen.AllServices.route) {
            AllServicesScreen(
                onBack = { navController.popBackStack() },
                onOpenPlans = { navController.navigate(Screen.Plans.route) },
                onEndConversation = endConversation
            )
        }
        composable(Screen.Plans.route) {
            PlansScreen(
                onBack = { navController.popBackStack() },
                onEndConversation = endConversation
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

    /* End session dialogs: on top of whatever screen is open */
    SessionEndFlow(
        step = sessionStep,
        onStepChange = { sessionStep = it },
        onFinished = {
            sessionStep = SessionEndStep.None
            // back to the idle screen, the next visitor starts fresh
            navController.navigate(Screen.Welcome.route) {
                popUpTo(Screen.Welcome.route) { inclusive = true }
                launchSingleTop = true
            }
        }
    )
}
