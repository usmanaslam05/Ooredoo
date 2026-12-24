package com.ooredoo_robot_app

import android.app.Application
import android.util.Log
import com.csjbot.coshandler.aiui.aiui_soft.send_msg.AIUIConstants
import com.csjbot.coshandler.core.CsjRobot
import com.csjbot.coshandler.listener.OnAuthenticationListener
import com.csjbot.coshandler.util.DeviceIdUtil
import dagger.hilt.android.HiltAndroidApp


//import com.csjbot.sdk.core.InitResult
//import com.csjbot.sdk.core.RobotSDK
//import com.csjbot.sdk.core.config.SDKConfig


import android.os.Environment
import com.csjbot.asragent.aiui_soft.util.FileUtil
import java.io.File

@HiltAndroidApp
class OoredooApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // 1. Speech mode: must be set before init()
        AIUIConstants.isIn18 = USE_INTERNATIONAL_SPEECH
        if (USE_INTERNATIONAL_SPEECH) {
            FileUtil.writeToFile(
                File(Environment.getExternalStorageDirectory(), ".robot_info/google.use"),
                SPEECH_LANGUAGE
            )
        }

        // 2. Authorize the SDK
        Log.d(TAG, "Device ID: ${DeviceIdUtil.getDeviceId(this)}")
        CsjRobot.authentication(
            this,
            APP_KEY,
            APP_SECRET,
            object : OnAuthenticationListener {
                override fun success() {
                    Log.d(TAG, "Authorization succeeded")
                }

                override fun error() {
                    Log.e(TAG, "Authorization failed")
                }
            }
        )

        // Same wait as the demo: the first authorization needs a network reply
        try {
            Thread.sleep(1500)
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }

        // 3. Person detection (laser, depth camera, ultrasonic), then start the SDK
        CsjRobot.getInstance().setPersonCheckType(true, true, true)
        CsjRobot.getInstance().init(this)
        Log.d(TAG, "Robot SDK init called")
    }

    private companion object {
        const val TAG = "OoredooApp"

        // true  = the demo variant that works for you is Timo_i18n
        // false = the demo variant that works for you is Timo
        const val USE_INTERNATIONAL_SPEECH = false

        // Used only in international mode. English: "en-US", Arabic: "ar-AE"
        const val SPEECH_LANGUAGE = "en-US"

        const val APP_KEY = "d4a61373-b07e-4de9-bc8e-e7d983d6a905"
        const val APP_SECRET = "5113A3B3F36144D0FFC5AA835F824FCB"
    }
}