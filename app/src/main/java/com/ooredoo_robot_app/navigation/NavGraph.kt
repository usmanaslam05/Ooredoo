package com.ooredoo_robot_app.navigation

import androidx.activity.ComponentActivity
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ooredoo_robot_app.ui.VoiceCommandViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ooredoo_robot_app.ui.services.ServicesScreen
import com.ooredoo_robot_app.ui.booths.BoothsScreen
import com.ooredoo_robot_app.ui.home.HomeScreen
import com.ooredoo_robot_app.ui.idle.IdleScreen
import com.ooredoo_robot_app.ui.schedule.ScheduleScreen
import com.ooredoo_robot_app.utils.OoredooAppConstants
import com.ooredoo_robot_app.utils.OoredooAppConstants.TRANSITION_TIME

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

    /* Server sent SILENCE_DETECTED: ask "Still there?" unless another end-session dialog is already open */
    val voiceCommandViewModel: VoiceCommandViewModel =
        hiltViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)
    val isSilenceDetected by voiceCommandViewModel.isSilenceDetected.collectAsStateWithLifecycle()
    LaunchedEffect(isSilenceDetected) {
        if (isSilenceDetected) {
            if (sessionStep == SessionEndStep.None) sessionStep = SessionEndStep.Silence
            voiceCommandViewModel.dismissSilence()
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth },
                animationSpec = tween(
                    durationMillis = TRANSITION_TIME,
                    easing = LinearEasing
                )
            )
        },

        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -fullWidth },
                animationSpec = tween(
                    durationMillis = TRANSITION_TIME,
                    easing = LinearEasing
                )
            )
        },

        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -fullWidth },
                animationSpec = tween(
                    durationMillis = TRANSITION_TIME,
                    easing = LinearEasing
                )
            )
        },

        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth },
                animationSpec = tween(
                    durationMillis = TRANSITION_TIME,
                    easing = LinearEasing
                )
            )
        }
    ) {
        composable(Screen.Welcome.route) {
            IdleScreen(onStart = { navController.navigate(Screen.Home.route) })
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onOpenPlans = { navController.navigate(Screen.Plans.createRoute("postpaid")) },
                onOpenAllServices = { isQuickExplore ->

                    if(isQuickExplore){
                        navController.navigate(Screen.QuickExplore.createRoute(true))
                    }else {
                        navController.navigate(Screen.AllServices.route)
                    }

                },
                onOpenBooths = { navController.navigate(Screen.Booths.route) }
            )
        }

        composable(
            route = Screen.QuickExplore.route,
            arguments = listOf(navArgument(Screen.QuickExplore.quickExploreArg) { type = NavType.BoolType })
        ) { backStackEntry ->
            ServicesScreen(
                isQuickExplore = checkNotNull(backStackEntry.arguments?.getBoolean(Screen.QuickExplore.quickExploreArg)),
                onBack = { navController.popBackStack() },
                onOpenBooths = { navController.navigate(Screen.Booths.route) },
                onEndConversation = endConversation
            )
        }

        // One screen for both: the services list, and the plans once a service is tapped.
        // (AllServicesScreen and PlansScreen are not used anymore.)
        composable(
            Screen.AllServices.route
        ) {
            ServicesScreen(
                onBack = { navController.popBackStack() },
                onEndConversation = endConversation
            )
        }
        composable(
            route = Screen.Plans.route,
            arguments = listOf(navArgument(Screen.Plans.serviceIdArg) { type = NavType.StringType })
        ) { backStackEntry ->
            ServicesScreen(
                initialServiceId = checkNotNull(backStackEntry.arguments?.getString(Screen.Plans.serviceIdArg)),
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

    /* Server said I_DONT_KNOW: fallback card on top of whatever screen is open */
    ChatFallBackFlow(onFindBooth = { navController.navigate(Screen.Booths.route) })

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
