package com.ooredoo_robot_app.logging

import android.util.Log
import com.ooredoo_robot_app.domain.utils.UseCaseLogger
import javax.inject.Inject

class AndroidUseCaseLogger @Inject constructor() : UseCaseLogger {
    override fun d(tag: String, message: String) {
        Log.d(tag, message)
    }

    override fun i(tag: String, message: String) {
        Log.i(tag, message)
    }

    override fun e(tag: String, message: String, cause: Throwable?) {
        if (cause == null) Log.e(tag, message) else Log.e(tag, message, cause)
    }
}
