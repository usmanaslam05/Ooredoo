package com.ooredoo_robot_app

import android.app.ActivityManager
import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
//import com.csjbot.coshandler.core.CsjRobot
//import com.csjbot.coshandler.listener.OnAuthenticationListener
import dagger.hilt.android.HiltAndroidApp
import androidx.core.net.toUri
import com.csjbot.sdk.core.ASRCapability
import com.csjbot.sdk.core.InitResult
import com.csjbot.sdk.core.RobotSDK
import com.csjbot.sdk.core.SpeakOptions
import com.csjbot.sdk.core.config.SDKConfig
import kotlinx.coroutines.runBlocking

@HiltAndroidApp
class OoredooApp : Application() {
    override fun onCreate() {
        super.onCreate()

        /* Go Bot R2 SDK initialization */

//        if (packageName != getProcessName()) return
//
//        RobotSDK.init(this, SDKConfig.DEFAULT)
//        RobotSDK.setOnReadyListener { result ->
//            when (result) {
//                is InitResult.Success -> {
//                    Log.i(TAG, "SDK ready: ${result.readyCapabilities.joinToString()}")
//                    Log.i(TAG, "SDK ready Result: $result.")
//                    runBlocking {
//                        val lang = SpeakOptions()
//                        RobotSDK.speech.speak("Hello, I am go bot", options = lang.copy(
//                            language = "en"
//                        ))
//                        RobotSDK.robotState.collect { state ->
//                            Log.i("ROBOT_STATE","Battery: ${state.battery?.level}")
//                            RobotSDK.speech.speak(
//                                text = "Battery level is  ${state.battery?.level}",
//                                options = lang.copy(
//                                    language = "en"
//                                )
//                            )
//                        }
//                        RobotSDK.asr.startListening()
//                    }
//                }
//                is InitResult.PartialSuccess ->
//                    Log.w(
//                        TAG,
//                        "SDK partially ready, failed: " +
//                            result.failedCapabilities.joinToString { it.capabilityName }
//                    )
//                is InitResult.Failure ->
//                    Log.e(TAG, "SDK init failed: ${result.diagnostics}")
//                InitResult.AlreadyInitialized ->
//                    Log.i(TAG, "SDK already initialized")
//            }
//        }
        /* Go Bot R2 SDK initialization */










//        try {
//            TextToSpeechUtils.initialize(this)
//        } catch (exception: Exception) {
//            Log.e("OoredooApp", "Text-to-speech initialization failed.", exception)
//        }
//        SpeechToTextUtils.initialize(this)

//        /* Here are the sdk work */
//        // Application.onCreate runs once per process (main + :robot_* sub-processes),
//        // so the SDK may only be initialized in the main process.
//        if (packageName != getProcessName()) return
//
//        RobotSDK.init(this, SDKConfig.DEFAULT)
//        RobotSDK.setOnReadyListener { result ->
//            when (result) {
//                is InitResult.Success -> {
//                    Log.i(TAG, "SDK ready: ${result.readyCapabilities.joinToString()}")
//                    Log.i(TAG, "SDK ready Result: $result.")
//                }
//                is InitResult.PartialSuccess ->
//                    Log.w(
//                        TAG,
//                        "SDK partially ready, failed: " +
//                            result.failedCapabilities.joinToString { it.capabilityName }
//                    )
//                is InitResult.Failure ->
//                    Log.e(TAG, "SDK init failed: ${result.diagnostics}")
//                InitResult.AlreadyInitialized ->
//                    Log.i(TAG, "SDK already initialized")
//            }
//        }
        /* Here are the sdk work */


    }

    private companion object {
        const val TAG = "OoredooApp"
    }

//    override fun onTerminate() {
//        SpeechToTextUtils.release()
//        super.onTerminate()
//    }
}