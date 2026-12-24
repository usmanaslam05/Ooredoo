package com.ooredoo_robot_app.ui

import android.content.Intent
import android.content.res.Resources
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import java.io.IOException
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.compose.rememberNavController
import com.ooredoo_robot_app.domain.remote.web_socket_copy.model.VoiceCommandDestination
import com.ooredoo_robot_app.navigation.AppNavGraph
import com.ooredoo_robot_app.navigation.Screen
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.utils.SpeechToTextUtils
import dagger.hilt.android.AndroidEntryPoint
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.csjbot.coshandler.core.CsjRobot
import com.csjbot.coshandler.listener.OnAuthenticationListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import com.ooredoo_robot_app.utils.RobotFlowLogger

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var hasRequestedMicrophonePermission = false
    private var robotAuthenticationStarted = false

    private val storagePermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()) {
                authenticateRobot()
            } else {
                Log.e(TAG, "All-files access was denied; robot authentication was skipped.")
            }
        }


    private val microphonePermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                Log.i(TAG, "Microphone permission granted.")
                SpeechToTextUtils.startListening()
            } else {
                Log.w(TAG, "Microphone permission was denied; voice navigation is disabled.")
            }
        }

    private val voiceCommandViewModel: VoiceCommandViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        hideSystemBars()
//        val commandViewModel = voiceCommandViewModel

//        if (Settings.canDrawOverlays(this)) {
//
//            // Overlay permission already granted
//            CsjRobot.authentication(
//                this,
//                "d4a61373-b07e-4de9-bc8e-e7d983d6a905",
//                "5113A3B3F36144D0FFC5AA835F824FCB",
//                object : OnAuthenticationListener {
//                    override fun success() {
//                        val robotInstance =  CsjRobot.getInstance()
//                        robotInstance?.let {
//                            Log.d("TAG", "Authorization succeeded!")
//                        }
//                    }
//
//                    override fun error() {
//                        Log.d("TAG", "privilege grant failed!")
//                    }
//                })
//
//        } else {
//
//            val intent = Intent(
//                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
//                "package:$packageName".toUri()
//            )
//
//            permissionLauncher.launch(
//                intent
//            )
////            startActivityForResult(intent, 1000)
////            finish()
//        }



        checkStorageThenAuthenticate()

        val metrics = Resources.getSystem().displayMetrics

        Log.d("DeviceInfo", """
            Width: ${metrics.widthPixels}
            Height: ${metrics.heightPixels}
            Density: ${metrics.density}
            Density DPI: ${metrics.densityDpi}
        """.trimIndent()
        )


        setContent {
            Ooredoo_Robot_AppTheme {
                Surface(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
                    val navController = rememberNavController()
                    LaunchedEffect(navController) {
                        voiceCommandViewModel.destinations.collect { destination ->
                            val route = when (destination) {
                                VoiceCommandDestination.HOME ->
                                    Screen.Home.route
                                VoiceCommandDestination.BOOTHS ->
                                    Screen.Booths.route
                                VoiceCommandDestination.SCHEDULE ->
                                    Screen.Schedule.route
                                VoiceCommandDestination.WELCOME ->
                                    Screen.Welcome.route
                                VoiceCommandDestination.UNKNOWN ->
                                    null

                                VoiceCommandDestination.ALL_SERVICES -> {
                                    Screen.AllServices.route
                                }
                                VoiceCommandDestination.SERVICE_PLANS -> {
                                    Screen.Plans.createRoute("Home_Internet")
                                }
                            }
                            if (route != null && navController.currentDestination?.route != route) {
                                navController.navigate(route) {
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                    AppNavGraph(navController = navController)
                }
            }
        }
    }

    /** Kiosk mode: hide the status bar (time, battery...) and the navigation bar. A swipe from the edge shows them briefly. */
    private fun hideSystemBars() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    // bars come back after dialogs / keyboard / permission screens, so hide them again
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onStart() {
        super.onStart()
//        SpeechToTextUtils.setAppInForeground(true)
//        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
//            PackageManager.PERMISSION_GRANTED
//        ) {
//            Log.i(TAG, "Microphone permission is available.")
//            SpeechToTextUtils.startListening()
//        } else if (
//            SpeechToTextUtils.state.value != SpeechToTextState.ERROR &&
//            !hasRequestedMicrophonePermission
//        ) {
//            hasRequestedMicrophonePermission = true
//            Log.i(TAG, "Requesting microphone permission for voice navigation.")
//            microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
//        } else if (!hasRequestedMicrophonePermission) {
//            Log.e(TAG, "Speech recognition initialization failed; microphone permission not requested.")
//        }
    }

    override fun onStop() {
        SpeechToTextUtils.setAppInForeground(false)
        super.onStop()
    }

    private companion object {
        const val TAG = "MainActivity"
    }

    private fun checkStorageThenAuthenticate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            val intent = Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:$packageName")
            )
            storagePermissionLauncher.launch(intent)
            return
        }

        authenticateRobot()
    }

    private fun authenticateRobot() {
        if (robotAuthenticationStarted) return

        val logFile = try {
            RobotFlowLogger.ensureLogFile(this)
        } catch (exception: IOException) {
            Log.e(TAG, "Could not prepare robot log file; robot authentication was skipped.", exception)
            return
        } catch (exception: SecurityException) {
            Log.e(TAG, "Storage access denied; robot authentication was skipped.", exception)
            return
        }

        robotAuthenticationStarted = true
        Log.i(TAG, "Robot log file is ready: ${logFile.absolutePath}")
        CsjRobot.authentication(
            this,
            "d4a61373-b07e-4de9-bc8e-e7d983d6a905",
            "5113A3B3F36144D0FFC5AA835F824FCB",
            object : OnAuthenticationListener {
                override fun success() {
                    Log.d(TAG, "Authorization succeeded!")
                    RobotFlowLogger.log(this@MainActivity, "Authorization succeeded!")
                }

                override fun error() {
                    Log.e(TAG, "Robot authorization failed.")
                    RobotFlowLogger.log(this@MainActivity, "Authorization failed.")
                }
            }
        )
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Ooredoo_Robot_AppTheme {
        Greeting("Android")
    }
}