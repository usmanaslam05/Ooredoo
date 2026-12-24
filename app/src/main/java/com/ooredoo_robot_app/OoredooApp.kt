package com.ooredoo_robot_app

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
//import com.csjbot.coshandler.core.CsjRobot
//import com.csjbot.coshandler.listener.OnAuthenticationListener
import dagger.hilt.android.HiltAndroidApp


//import com.csjbot.sdk.core.InitResult
//import com.csjbot.sdk.core.RobotSDK
//import com.csjbot.sdk.core.config.SDKConfig

@HiltAndroidApp
class OoredooApp : Application() {
    override fun onCreate() {
        super.onCreate()

//        if (getCurrentProcessNameCompat() != packageName) {
//            return
//        }

//        val result = RobotSDK.init(this, SDKConfig.DEFAULT)
//        Log.d(TAG,result.toString())
//        RobotSDK.setOnReadyListener { result ->
//            when (result) {
//                is InitResult.Success ->
//                    Log.i(TAG, "SDK ready: ${result.readyCapabilities.joinToString()}")
//                is InitResult.PartialSuccess ->
//                    Log.w(
//                        TAG,
//                        "SDK partially ready; failed: " +
//                            result.failedCapabilities.joinToString { it.capabilityName }
//                    )
//                is InitResult.Failure ->
//                    Log.e(TAG, "SDK init failed: ${result.diagnostics}")
//                InitResult.AlreadyInitialized ->
//                    Log.i(TAG, "SDK already initialized")
//            }
//        }
    }

//    private fun getCurrentProcessNameCompat(): String? {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
//            return getProcessName()
//        }
//
//        val myPid = android.os.Process.myPid()
//        val activityManager = getSystemService(ACTIVITY_SERVICE) as? ActivityManager
//        return activityManager?.runningAppProcesses
//            ?.firstOrNull { it.pid == myPid }
//            ?.processName
//    }

    private companion object {
        const val TAG = "OoredooApp"
    }
}