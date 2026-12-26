package com.ooredoo_robot_app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.compose.rememberNavController
import com.csjbot.coshandler.core.CsjRobot
import com.csjbot.coshandler.listener.OnConnectListener
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.VoiceCommandDestination
import com.ooredoo_robot_app.navigation.AppNavGraph
import com.ooredoo_robot_app.navigation.Screen
import com.ooredoo_robot_app.ui.sdk_demo.SdkDemoScreen
import com.ooredoo_robot_app.utils.SpeechToTextUtils
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val voiceCommandViewModel: VoiceCommandViewModel by viewModels()

    private var hasRequestedMicrophonePermission = false
    private var isRobotConnected by mutableStateOf(false)

    private val robotConnectListener = object : OnConnectListener {
        // The SDK calls this on a background thread
        override fun success() {
            runOnUiThread {
                Log.i(TAG, "Robot connected")
                isRobotConnected = true
            }
        }

        // The SDK does not report these in the connection mode you use
        override fun faild() {}
        override fun timeout() {}
        override fun disconnect() {}
    }

    private val microphonePermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                Log.i(TAG, "Microphone permission granted.")
                SpeechToTextUtils.startListening()
            } else {
                Log.w(TAG, "Microphone permission was denied; voice is disabled.")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        hideSystemBars()
        logScreenSize()

        // Register first, then check, so a connection in between is not missed
        val robot = CsjRobot.getInstance()
        robot.registerConnectListener(robotConnectListener)
        isRobotConnected = robot.state?.isConnect == true

        setContent {
            Ooredoo_Robot_AppTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                ) {
//                    RobotAppContent(voiceCommandViewModel)
                    //FIXME Uncomment below code and remove above line.
                    if (isRobotConnected) {
//                        RobotAppContent(voiceCommandViewModel)
                        // Temporary screen to try the CSJ SDK
                        SdkDemoScreen()
                    } else {
                        RobotConnectingScreen()
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        SpeechToTextUtils.setAppInForeground(true)

        val micGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (micGranted) {
            SpeechToTextUtils.startListening()
        } else if (!hasRequestedMicrophonePermission) {
            hasRequestedMicrophonePermission = true
            microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    override fun onStop() {
        SpeechToTextUtils.setAppInForeground(false)
        super.onStop()
    }

    override fun onDestroy() {
        CsjRobot.getInstance().unRegisterConnectListener(robotConnectListener)
        super.onDestroy()
    }

    // Bars come back after dialogs, the keyboard and permission screens
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    /** Kiosk mode: hides the status and navigation bars. */
    private fun hideSystemBars() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    private fun logScreenSize() {
        val metrics = Resources.getSystem().displayMetrics
        Log.d(
            "DeviceInfo",
            "Width: ${metrics.widthPixels}, Height: ${metrics.heightPixels}, " +
                    "Density: ${metrics.density}, DPI: ${metrics.densityDpi}"
        )
    }

    private companion object {
        const val TAG = "MainActivity"
    }
}

@Composable
private fun RobotAppContent(viewModel: VoiceCommandViewModel) {
    val navController = rememberNavController()

    LaunchedEffect(navController) {
        viewModel.destinations.collect { destination ->
            val route = destination.toRoute()
            if (route != null && navController.currentDestination?.route != route) {
                navController.navigate(route) {
                    launchSingleTop = true
                }
            }
        }
    }

    AppNavGraph(navController = navController)
}

@Composable
private fun RobotConnectingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Connecting to robot…")
    }
}

private fun VoiceCommandDestination.toRoute(): String? = when (this) {
    VoiceCommandDestination.HOME -> Screen.Home.route
    VoiceCommandDestination.BOOTHS -> Screen.Booths.route
    VoiceCommandDestination.SCHEDULE -> Screen.Schedule.route
    VoiceCommandDestination.WELCOME -> Screen.Welcome.route
    VoiceCommandDestination.ALL_SERVICES -> Screen.AllServices.route
    VoiceCommandDestination.SERVICE_PLANS -> Screen.Plans.createRoute("Home_Internet")
    VoiceCommandDestination.UNKNOWN -> null
}





//package com.ooredoo_robot_app.ui
//
//import android.content.Intent
//import android.content.res.Resources
//import android.graphics.Color
//import android.os.Build
//import android.os.Bundle
//import android.os.Environment
//import android.util.Log
//import androidx.activity.ComponentActivity
//import androidx.activity.SystemBarStyle
//import androidx.activity.compose.setContent
//import androidx.activity.enableEdgeToEdge
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.activity.viewModels
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.navigationBarsPadding
//import androidx.compose.material3.Surface
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.core.view.WindowInsetsCompat
//import androidx.core.view.WindowInsetsControllerCompat
//import androidx.navigation.compose.rememberNavController
//import com.csjbot.coshandler.core.CsjRobot
//import com.csjbot.coshandler.listener.OnConnectListener
//import com.csjbot.coshandler.log.BaseLogger
//import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
//import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.VoiceCommandDestination
//import com.ooredoo_robot_app.navigation.AppNavGraph
//import com.ooredoo_robot_app.navigation.Screen
//import com.ooredoo_robot_app.utils.SpeechToTextUtils
//import dagger.hilt.android.AndroidEntryPoint
//
//
//@AndroidEntryPoint
//class MainActivity : ComponentActivity() {
//    private var hasRequestedMicrophonePermission = false
//    private var robotAuthenticationStarted = false
//
//    private val storagePermissionLauncher =
//        registerForActivityResult(
//            ActivityResultContracts.StartActivityForResult()
//        ) {
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()) {
////                authenticateRobot()
//            } else {
//                Log.e(TAG, "All-files access was denied; robot authentication was skipped.")
//            }
//        }
//
//
//    private val microphonePermissionLauncher =
//        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
//            if (isGranted) {
//                Log.i(TAG, "Microphone permission granted.")
//                SpeechToTextUtils.startListening()
//            } else {
//                Log.w(TAG, "Microphone permission was denied; voice navigation is disabled.")
//            }
//        }
//
//    private val voiceCommandViewModel: VoiceCommandViewModel by viewModels()
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge(
//            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
//            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
//        )
//        hideSystemBars()
////        val commandViewModel = voiceCommandViewModel
//
////        if (Settings.canDrawOverlays(this)) {
////
////            // Overlay permission already granted
////            CsjRobot.authentication(
////                this,
////                "d4a61373-b07e-4de9-bc8e-e7d983d6a905",
////                "5113A3B3F36144D0FFC5AA835F824FCB",
////                object : OnAuthenticationListener {
////                    override fun success() {
////                        val robotInstance =  CsjRobot.getInstance()
////                        robotInstance?.let {
////                            Log.d("TAG", "Authorization succeeded!")
////                        }
////                    }
////
////                    override fun error() {
////                        Log.d("TAG", "privilege grant failed!")
////                    }
////                })
////
////        } else {
////
////            val intent = Intent(
////                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
////                "package:$packageName".toUri()
////            )
////
////            permissionLauncher.launch(
////                intent
////            )
//////            startActivityForResult(intent, 1000)
//////            finish()
////        }
//
//
//        if (CsjRobot.getInstance().state.isConnect) {
//
//            setContent {
//                Ooredoo_Robot_AppTheme {
//                    Surface(modifier = Modifier
//                        .fillMaxSize()
//                        .navigationBarsPadding()) {
//                        val navController = rememberNavController()
//                        LaunchedEffect(navController) {
//                            voiceCommandViewModel.destinations.collect { destination ->
//                                val route = when (destination) {
//                                    VoiceCommandDestination.HOME ->
//                                        Screen.Home.route
//                                    VoiceCommandDestination.BOOTHS ->
//                                        Screen.Booths.route
//                                    VoiceCommandDestination.SCHEDULE ->
//                                        Screen.Schedule.route
//                                    VoiceCommandDestination.WELCOME ->
//                                        Screen.Welcome.route
//                                    VoiceCommandDestination.UNKNOWN ->
//                                        null
//
//                                    VoiceCommandDestination.ALL_SERVICES -> {
//                                        Screen.AllServices.route
//                                    }
//                                    VoiceCommandDestination.SERVICE_PLANS -> {
//                                        Screen.Plans.createRoute("Home_Internet")
//                                    }
//                                }
//                                if (route != null && navController.currentDestination?.route != route) {
//                                    navController.navigate(route) {
//                                        launchSingleTop = true
//                                    }
//                                }
//                            }
//                        }
//                        AppNavGraph(navController = navController)
//                    }
//                }
//            }
//
////            BaseLogger.debug("CsjRobot.getInstance().getState().isConnect()")
////            startActivity(Intent(this@SplashActivity, MainActivity::class.java))
////            finish()
//        } else {
//            CsjRobot.getInstance().registerConnectListener(object : OnConnectListener {
//                override fun success() {
//
//                    setContent {
//                        Ooredoo_Robot_AppTheme {
//                            Surface(modifier = Modifier
//                                .fillMaxSize()
//                                .navigationBarsPadding()) {
//                                val navController = rememberNavController()
//                                LaunchedEffect(navController) {
//                                    voiceCommandViewModel.destinations.collect { destination ->
//                                        val route = when (destination) {
//                                            VoiceCommandDestination.HOME ->
//                                                Screen.Home.route
//                                            VoiceCommandDestination.BOOTHS ->
//                                                Screen.Booths.route
//                                            VoiceCommandDestination.SCHEDULE ->
//                                                Screen.Schedule.route
//                                            VoiceCommandDestination.WELCOME ->
//                                                Screen.Welcome.route
//                                            VoiceCommandDestination.UNKNOWN ->
//                                                null
//
//                                            VoiceCommandDestination.ALL_SERVICES -> {
//                                                Screen.AllServices.route
//                                            }
//                                            VoiceCommandDestination.SERVICE_PLANS -> {
//                                                Screen.Plans.createRoute("Home_Internet")
//                                            }
//                                        }
//                                        if (route != null && navController.currentDestination?.route != route) {
//                                            navController.navigate(route) {
//                                                launchSingleTop = true
//                                            }
//                                        }
//                                    }
//                                }
//                                AppNavGraph(navController = navController)
//                            }
//                        }
//                    }
//
////                    startActivity(Intent(this@SplashActivity, MainActivity::class.java))
////                    finish()
////                    BaseLogger.debug("OnConnectListener success")
//                }
//
//                override fun faild() {
//                }
//
//                override fun timeout() {
//                }
//
//                override fun disconnect() {
//                }
//            })
//        }
//
//
//
////        checkStorageThenAuthenticate()
//
//        val metrics = Resources.getSystem().displayMetrics
//
//        Log.d("DeviceInfo", """
//            Width: ${metrics.widthPixels}
//            Height: ${metrics.heightPixels}
//            Density: ${metrics.density}
//            Density DPI: ${metrics.densityDpi}
//        """.trimIndent()
//        )
//
//
//        setContent {
//            Ooredoo_Robot_AppTheme {
//                Surface(modifier = Modifier
//                    .fillMaxSize()
//                    .navigationBarsPadding()) {
//                    val navController = rememberNavController()
//                    LaunchedEffect(navController) {
//                        voiceCommandViewModel.destinations.collect { destination ->
//                            val route = when (destination) {
//                                VoiceCommandDestination.HOME ->
//                                    Screen.Home.route
//                                VoiceCommandDestination.BOOTHS ->
//                                    Screen.Booths.route
//                                VoiceCommandDestination.SCHEDULE ->
//                                    Screen.Schedule.route
//                                VoiceCommandDestination.WELCOME ->
//                                    Screen.Welcome.route
//                                VoiceCommandDestination.UNKNOWN ->
//                                    null
//
//                                VoiceCommandDestination.ALL_SERVICES -> {
//                                    Screen.AllServices.route
//                                }
//                                VoiceCommandDestination.SERVICE_PLANS -> {
//                                    Screen.Plans.createRoute("Home_Internet")
//                                }
//                            }
//                            if (route != null && navController.currentDestination?.route != route) {
//                                navController.navigate(route) {
//                                    launchSingleTop = true
//                                }
//                            }
//                        }
//                    }
//                    AppNavGraph(navController = navController)
//                }
//            }
//        }
//    }
//
//    /** Kiosk mode: hide the status bar (time, battery...) and the navigation bar. A swipe from the edge shows them briefly. */
//    private fun hideSystemBars() {
//        WindowInsetsControllerCompat(window, window.decorView).apply {
//            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
//            hide(WindowInsetsCompat.Type.systemBars())
//        }
//    }
//
//    // bars come back after dialogs / keyboard / permission screens, so hide them again
//    override fun onWindowFocusChanged(hasFocus: Boolean) {
//        super.onWindowFocusChanged(hasFocus)
//        if (hasFocus) hideSystemBars()
//    }
//
//    override fun onStart() {
//        super.onStart()
////        SpeechToTextUtils.setAppInForeground(true)
////        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
////            PackageManager.PERMISSION_GRANTED
////        ) {
////            Log.i(TAG, "Microphone permission is available.")
////            SpeechToTextUtils.startListening()
////        } else if (
////            SpeechToTextUtils.state.value != SpeechToTextState.ERROR &&
////            !hasRequestedMicrophonePermission
////        ) {
////            hasRequestedMicrophonePermission = true
////            Log.i(TAG, "Requesting microphone permission for voice navigation.")
////            microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
////        } else if (!hasRequestedMicrophonePermission) {
////            Log.e(TAG, "Speech recognition initialization failed; microphone permission not requested.")
////        }
//    }
//
//    override fun onStop() {
//        SpeechToTextUtils.setAppInForeground(false)
//        super.onStop()
//    }
//
//    private companion object {
//        const val TAG = "MainActivity"
//    }
//
////    private fun checkStorageThenAuthenticate() {
////        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
////            val intent = Intent(
////                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
////                Uri.parse("package:$packageName")
////            )
////            storagePermissionLauncher.launch(intent)
////            return
////        }
////
////        authenticateRobot()
////    }
////
////    private fun authenticateRobot() {
////        if (robotAuthenticationStarted) return
////
////        val logFile = try {
////            RobotFlowLogger.ensureLogFile(this)
////        } catch (exception: IOException) {
////            Log.e(TAG, "Could not prepare robot log file; robot authentication was skipped.", exception)
////            return
////        } catch (exception: SecurityException) {
////            Log.e(TAG, "Storage access denied; robot authentication was skipped.", exception)
////            return
////        }
////
////        robotAuthenticationStarted = true
////        Log.i(TAG, "Robot log file is ready: ${logFile.absolutePath}")
////        CsjRobot.authentication(
////            this,
////            "d4a61373-b07e-4de9-bc8e-e7d983d6a905",
////            "5113A3B3F36144D0FFC5AA835F824FCB",
////            object : OnAuthenticationListener {
////                override fun success() {
////                    Log.d(TAG, "Authorization succeeded!")
////                    RobotSession.isAuthenticated = true
////                    RobotFlowLogger.log(this@MainActivity, "Authorization succeeded!")
////                }
////
////                override fun error() {
////                    Log.e(TAG, "Robot authorization failed.")
////                    RobotSession.isAuthenticated = false
////                    RobotFlowLogger.log(this@MainActivity, "Authorization failed.")
////                }
////            }
////        )
////    }
//}
//
//@Composable
//fun Greeting(name: String, modifier: Modifier = Modifier) {
//    Text(
//        text = "Hello $name!",
//        modifier = modifier
//    )
//}
//
//@Preview(showBackground = true)
//@Composable
//fun GreetingPreview() {
//    Ooredoo_Robot_AppTheme {
//        Greeting("Android")
//    }
//}