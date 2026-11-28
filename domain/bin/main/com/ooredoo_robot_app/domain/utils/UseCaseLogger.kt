package com.ooredoo_robot_app.domain.utils

/**
 * Logging contract for the domain layer. The domain module is pure Kotlin/JVM, so the
 * Android implementation (backed by android.util.Log) lives in the app module.
 */
interface UseCaseLogger {
    fun d(tag: String, message: String)
    fun i(tag: String, message: String)
    fun e(tag: String, message: String, cause: Throwable? = null)
}
