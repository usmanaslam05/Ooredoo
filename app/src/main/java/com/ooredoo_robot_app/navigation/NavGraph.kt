package com.ooredoo_robot_app.navigation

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
import com.ooredoo_robot_app.ui.booths.BoothsScreen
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
            voiceCommandViewModel.stopMicrophone()
            sessionStep = SessionEndStep.InactivityRating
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
            /* The visitor's own end asks for the rating, and so does an end on "Still there?". */
            "ended" -> {
                voiceCommandViewModel.stopMicrophone()
                sessionStep = when {
                    // a rating or a thanks screen is already up
                    sessionStep == SessionEndStep.Rating || sessionStep == SessionEndStep.Thanks ||
                        sessionStep == SessionEndStep.InactivityRating ||
                        sessionStep == SessionEndStep.InactivityThanks -> sessionStep
                    sessionStep == SessionEndStep.Silence -> SessionEndStep.InactivityRating
                    sessionEndReason == "visitor" -> SessionEndStep.Rating
                    else -> SessionEndStep.Voice_Thanks
                }
            }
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

    val isStillTherePrompt = sessionStep == SessionEndStep.Silence
    // the card is closed for good, like the sheets, so it does not return after the prompt
    val fallbackQuestion by voiceCommandViewModel.fallbackQuestion.collectAsStateWithLifecycle()
    LaunchedEffect(isStillTherePrompt, fallbackQuestion) {
        if (isStillTherePrompt && fallbackQuestion != null) voiceCommandViewModel.dismissFallback()
    }
    CompositionLocalProvider(
        LocalOpenLogs provides { showLogs = true },
        LocalStillTherePrompt provides isStillTherePrompt
    ) {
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
        // not while "Still there?" is asked: a card opened later would cover it
        if (!isStillTherePrompt) {
            ChatFallBackFlow(onFindBooth = { navController.navigate(Screen.Booths.route) })
        }

        /* End session dialogs: on top of whatever screen is open */
        SessionEndFlow(
            step = sessionStep,
            onStepChange = { sessionStep = it },
            onFinished = {
                sessionStep = SessionEndStep.None
                // a late feedback event must not open the end of this session again
                voiceCommandViewModel.dismissEndSession()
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
