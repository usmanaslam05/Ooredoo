package com.ooredoo_robot_app.utils

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings

object AppManager {

    @SuppressLint("HardwareIds")
    fun getDeviceId(context: Context): String {
        return Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        )
    }
}