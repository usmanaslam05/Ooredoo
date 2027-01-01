package com.ooredoo_robot_app

import com.ooredoo_robot_app.logging.AppLog
import com.ooredoo_robot_app.utils.SpeechMode
import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import dagger.hilt.android.HiltAndroidApp
import com.csjbot.sdk.core.InitResult
import com.csjbot.sdk.core.RobotSDK
import com.csjbot.sdk.core.config.SDKConfig
import kotlinx.coroutines.flow.MutableStateFlow

/** [Failed] also covers an SDK that did not answer in time. */
enum class SdkState { Starting, Ready, Failed }

@HiltAndroidApp
class OoredooApp : Application() {
    override fun onCreate() {
        super.onCreate()

        if (getCurrentProcessNameCompat() != packageName) {
            return
        }

        // The robot is 64-bit and parts of the SDK (face recognition) only exist for 64-bit:
        // on a 32-bit test phone, starting it crashes the app.
        if (!android.os.Process.is64Bit()) {
            AppLog.d(TAG, "32-bit device, the Robot SDK is not started")
            sdkState.value = SdkState.Failed // continue without it
            return
        }

        val result = RobotSDK.init(this, SDKConfig.DEFAULT)
        AppLog.d(TAG, "${SpeechMode.description}; SDK init: $result")
        RobotSDK.setOnReadyListener { result ->
            sdkState.value = if (result is InitResult.Failure) SdkState.Failed else SdkState.Ready
            when (result) {
                is InitResult.Success ->
                    AppLog.d(TAG, "SDK ready: ${result.readyCapabilities.joinToString()}")
                is InitResult.PartialSuccess ->
                    AppLog.d(
                        TAG,
                        "SDK partially ready; failed: " +
                            result.failedCapabilities.joinToString { it.capabilityName }
                    )
                is InitResult.Failure ->
                    AppLog.e(TAG, "SDK init failed: ${result.diagnostics}")
                InitResult.AlreadyInitialized ->
                    AppLog.d(TAG, "SDK already initialized")
            }
        }

        if (result is InitResult.Failure) sdkState.value = SdkState.Failed
        // The app must not stay on the startup screen; a later "ready" still counts
        Handler(Looper.getMainLooper()).postDelayed({
            if (sdkState.compareAndSet(SdkState.Starting, SdkState.Failed)) {
                AppLog.e(TAG, "SDK did not answer in ${SDK_TIMEOUT_MS / 1_000} seconds, continuing")
            }
        }, SDK_TIMEOUT_MS)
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
        private const val SDK_TIMEOUT_MS = 20_000L
        val sdkState = MutableStateFlow(SdkState.Starting)
    }
}