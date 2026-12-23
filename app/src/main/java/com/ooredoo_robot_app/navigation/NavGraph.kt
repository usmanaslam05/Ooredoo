package com.ooredoo_robot_app.navigation

import androidx.activity.ComponentActivity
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
    val isSessionEndDetected by voiceCommandViewModel.isSessionEndDetected.collectAsStateWithLifecycle()
    LaunchedEffect(isSilenceDetected, isSessionEndDetected) {
        if (isSilenceDetected) {
            if (sessionStep == SessionEndStep.None) sessionStep = SessionEndStep.Silence
            voiceCommandViewModel.dismissSilence()
        }

        when(isSessionEndDetected){
            "confirmed" -> {
                if(sessionStep == SessionEndStep.Confirm){
                    voiceCommandViewModel.sendButton(id = "end_chat")
                    voiceCommandViewModel.stopMicrophone()
                    voiceCommandViewModel.disconnectWebSocket { status, msg ->
                        if(status == OoredooAppConstants.STATUS_OK){
                            sessionStep = SessionEndStep.Rating
                        }
                    }
                }
            }
            "cancelled" -> {
                if(sessionStep == SessionEndStep.Confirm){
                    sessionStep = SessionEndStep.None
                }
            }
            "open" -> {
                sessionStep = SessionEndStep.Confirm
            }
            /* ui.session ended: the visitor ended it -> rating form, otherwise (inactivity, battery ...) only thanks */
            "ended" -> {
                voiceCommandViewModel.stopMicrophone()
                voiceCommandViewModel.disconnectWebSocket { _, _ -> }
                if (sessionStep != SessionEndStep.Rating && sessionStep != SessionEndStep.Thanks &&
                    sessionStep != SessionEndStep.Voice_Thanks
                ) {
                    sessionStep = if (voiceCommandViewModel.isFeedbackOpen.value) SessionEndStep.Rating
                    else SessionEndStep.Voice_Thanks
                }
                voiceCommandViewModel.dismissEndSession()
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Welcome.route) {
            IdleScreen(onStart = { navController.navigate(Screen.Home.route) })
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onOpenPlans = { navController.navigate(Screen.Plans.createRoute(it)) },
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
                displayMedia = false,
                onBack = { navController.popBackStack() },
                onOpenBooths = { navController.navigate(Screen.Booths.route) },
                onEndConversation = endConversation,
                onHomeCLick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // One screen for both: the services list, and the plans once a service is tapped.
        // (AllServicesScreen and PlansScreen are not used anymore.)
        composable(
            Screen.AllServices.route
        ) {
            ServicesScreen(
                displayMedia = false,
                onBack = { navController.popBackStack() },
                onEndConversation = endConversation,
                onHomeCLick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(
            route = Screen.Plans.route,
            arguments = listOf(navArgument(Screen.Plans.serviceIdArg) { type = NavType.StringType })
        ) { backStackEntry ->
            ServicesScreen(
                displayMedia = true,
                initialServiceId = checkNotNull(backStackEntry.arguments?.getString(Screen.Plans.serviceIdArg)),
                onBack = { navController.popBackStack() },
                onEndConversation = endConversation,
                onHomeCLick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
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
