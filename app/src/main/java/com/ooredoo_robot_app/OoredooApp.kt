package com.ooredoo_robot_app

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.os.Build
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import com.csjbot.sdk.core.InitResult
import com.csjbot.sdk.core.RobotSDK
import com.csjbot.sdk.core.config.SDKConfig
import kotlinx.coroutines.flow.MutableStateFlow

@HiltAndroidApp
class OoredooApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Before the process check, so the SDK's robot processes log their crashes too
        installCrashLogger()

        if (getCurrentProcessNameCompat() != packageName) {
            return
        }

        try {
            initRobotSdk()
        } catch (e: Throwable) {
            Log.e(TAG, "SDK init crashed", e)
            Log.e(TAG, NOT_CONNECTED_MESSAGE)
            sdkStatus.value = "$NOT_CONNECTED_MESSAGE Init crashed: ${e.message}"
        }
    }

    /** Logs any uncaught exception, then lets Android close the process as usual. */
    private fun installCrashLogger() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, e ->
            Log.e(TAG, "Uncaught crash in ${getCurrentProcessNameCompat()}, thread ${thread.name}", e)
            previous?.uncaughtException(thread, e)
        }
    }

    private fun initRobotSdk() {
        val result = RobotSDK.init(this, SDKConfig.DEFAULT)
        Log.d(TAG,result.toString())
        // init() only reports a preliminary result; an immediate failure is shown right away
        if (result is InitResult.Failure) {
            Log.e(TAG, NOT_CONNECTED_MESSAGE)
            sdkStatus.value = "$NOT_CONNECTED_MESSAGE Init failed: ${result.diagnostics}"
        }
        RobotSDK.setOnReadyListener { result ->
            when (result) {
                is InitResult.Success -> {
                    Log.i(TAG, "SDK ready: ${result.readyCapabilities.joinToString()}")
                    sdkStatus.value = "Ready: ${result.readyCapabilities.joinToString()}"
                    isSdkReady.value = true
                }
                is InitResult.PartialSuccess -> {
                    val failed = result.failedCapabilities.joinToString { it.capabilityName }
                    Log.w(TAG, "SDK partially ready; failed: $failed")
                    sdkStatus.value = "Partially ready, failed: $failed"
                    isSdkReady.value = true
                }
                is InitResult.Failure -> {
                    Log.e(TAG, "SDK init failed: ${result.diagnostics}")
                    Log.e(TAG, NOT_CONNECTED_MESSAGE)
                    sdkStatus.value = "$NOT_CONNECTED_MESSAGE Init failed: ${result.diagnostics}"
                }
                InitResult.AlreadyInitialized -> {
                    Log.i(TAG, "SDK already initialized")
                    sdkStatus.value = "Already initialized"
                    isSdkReady.value = true
                }
            }
        }
    }

    private fun getCurrentProcessNameCompat(): String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return getProcessName()
        }

        val myPid = android.os.Process.myPid()
        val activityManager = getSystemService(ACTIVITY_SERVICE) as? ActivityManager
        return activityManager?.runningAppProcesses
            ?.firstOrNull { it.pid == myPid }
            ?.processName
    }

    companion object {
        private const val TAG = "OoredooApp"
        const val NOT_CONNECTED_MESSAGE = "I am not able to connect."

        val isSdkReady = MutableStateFlow(false)
        val sdkStatus = MutableStateFlow("Initializing")
    }
}