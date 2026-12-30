package com.ooredoo_robot_app.logging

import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The latest log lines, kept in memory for the hidden log screen and also sent to Logcat. */
object AppLog {
    private const val MAX_LINES = 500

    private val _lines = MutableStateFlow<List<String>>(emptyList())
    val lines = _lines.asStateFlow()

    fun d(tag: String, message: String) {
        Log.d(tag, message)
        add(tag, message)
    }

    fun e(tag: String, message: String, cause: Throwable? = null) {
        Log.e(tag, message, cause)
        add(tag, if (cause == null) message else "$message: ${cause.message}")
    }

    fun clear() {
        _lines.value = emptyList()
    }

    private fun add(tag: String, message: String) {
        val time = SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(Date())
        _lines.update { (it + "$time  $tag: $message").takeLast(MAX_LINES) }
    }
}
