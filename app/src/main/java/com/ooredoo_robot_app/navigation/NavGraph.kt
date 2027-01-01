package com.ooredoo_robot_app.navigation

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.CompositionLocalProvider
import com.ooredoo_robot_app.logging.AppLog
import com.ooredoo_robot_app.ui.logs.LocalOpenLogs
import com.ooredoo_robot_app.ui.logs.LogOverlay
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
import com.ooredoo_robot_app.ui.booths.BoothNavigationScreen
import com.ooredoo_robot_app.ui.booths.BoothNavigationViewModel
import com.ooredoo_robot_app.ui.home.HomeScreen
import com.ooredoo_robot_app.ui.idle.IdleScreen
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
    val boothViewModel: BoothNavigationViewModel =
        viewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)

    /* Server sent SILENCE_DETECTED: ask "Still there?" unless another end-session dialog is already open */
    val voiceCommandViewModel: VoiceCommandViewModel =
        hiltViewModel(viewModelStoreOwner = LocalContext.current as ComponentActivity)
    val endConversation = {
        sessionStep = SessionEndStep.Confirm
        voiceCommandViewModel.requestSessionEnd()
    }
    val isSilenceDetected by voiceCommandViewModel.isSilenceDetected.collectAsStateWithLifecycle()
    val inactivityState by voiceCommandViewModel.inactivityState.collectAsStateWithLifecycle()
    val isSessionEndDetected by voiceCommandViewModel.isSessionEndDetected.collectAsStateWithLifecycle()
    val sessionEndReason by voiceCommandViewModel.sessionEndReason.collectAsStateWithLifecycle()
    val feedbackPrompt by voiceCommandViewModel.feedbackPrompt.collectAsStateWithLifecycle()
    LaunchedEffect(isSilenceDetected, inactivityState, isSessionEndDetected, sessionEndReason, feedbackPrompt) {
        if (isSilenceDetected) {
            if (sessionStep == SessionEndStep.None) sessionStep = SessionEndStep.Silence
            voiceCommandViewModel.dismissSilence()
        }
        if (inactivityState?.status == "cancelled" && sessionStep == SessionEndStep.Silence) {
            sessionStep = SessionEndStep.None
        }
        if (inactivityState?.status == "expired" && sessionStep == SessionEndStep.Silence) {
            sessionStep = SessionEndStep.None
        }

        when(isSessionEndDetected){
            "confirmed" -> {
                if (sessionStep == SessionEndStep.Confirm) sessionStep = SessionEndStep.None
                voiceCommandViewModel.stopMicrophone()
            }
            "cancelled" -> {
                if(sessionStep == SessionEndStep.Confirm){
                    sessionStep = SessionEndStep.None
                }
                voiceCommandViewModel.dismissEndSession()
            }
            "open" -> {
                sessionStep = SessionEndStep.Confirm
            }
            /* Keep the socket open through `ending`; show feedback only for a visitor-ended session. */
            "ended" -> {
                voiceCommandViewModel.stopMicrophone()
                if (sessionStep != SessionEndStep.Rating && sessionStep != SessionEndStep.Thanks &&
                    sessionStep != SessionEndStep.Voice_Thanks
                ) {
                    sessionStep = if (sessionEndReason == "visitor" &&
                        feedbackPrompt?.show == "after_session"
                    ) SessionEndStep.Rating
                    else SessionEndStep.Voice_Thanks
                }
            }
        }
        if (isSessionEndDetected == "ended" &&
            sessionEndReason == "visitor" &&
            feedbackPrompt?.show == "after_session" &&
            sessionStep == SessionEndStep.Voice_Thanks
        ) {
            sessionStep = SessionEndStep.Rating
        }
    }

    /* ui.show_plans: the Services screen shows the plans, so open it from any other screen */
    val planRequest by voiceCommandViewModel.planRequest.collectAsStateWithLifecycle()
    val servicesRoutes = remember {
        setOf(Screen.AllServices.route, Screen.Plans.route, Screen.QuickExplore.route)
    }

    var showLogs by remember { mutableStateOf(false) }
    LaunchedEffect(navController) {
        navController.currentBackStackEntryFlow.collect { AppLog.d("Screen", it.destination.route.orEmpty()) }
    }

    CompositionLocalProvider(LocalOpenLogs provides { showLogs = true }) {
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
                BoothNavigationScreen(
                    onBack = { navController.popBackStack() },
                    onEndConversation = endConversation,
                    onHomeClick = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Screen.Schedule.route) {
                ScheduleScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }

        /* ui.open_section: a fresh All Services screen, so it starts on the list */
        LaunchedEffect(navController) {
            voiceCommandViewModel.openSection.collect {
                navController.navigate(Screen.AllServices.route) {
                    popUpTo(Screen.AllServices.route) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }

        LaunchedEffect(planRequest?.id) {
            if (planRequest != null && navController.currentDestination?.route !in servicesRoutes) {
                navController.navigate(Screen.AllServices.route) { launchSingleTop = true }
            }
        }
        // leaving the Services screen ends the request, so it does not come back on the next visit
        LaunchedEffect(navController) {
            var previousRoute: String? = null
            navController.currentBackStackEntryFlow.collect { entry ->
                val route = entry.destination.route
                if (previousRoute in servicesRoutes && route !in servicesRoutes) {
                    voiceCommandViewModel.clearPlanRequest()
                }
                previousRoute = route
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
                boothViewModel.reset()
                // back to the idle screen, the next visitor starts fresh
                navController.navigate(Screen.Welcome.route) {
                    popUpTo(Screen.Welcome.route) { inclusive = true }
                    launchSingleTop = true
                }
            }
        )
    }

    if (showLogs) LogOverlay(onClose = { showLogs = false })
}
