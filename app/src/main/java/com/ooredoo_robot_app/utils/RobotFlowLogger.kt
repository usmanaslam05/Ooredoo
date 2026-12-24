package com.ooredoo_robot_app.utils

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

object RobotFlowLogger {
    private const val TAG = "RobotFlowLogger"
    private const val DIRECTORY = "Ooredoo"
    private const val FILE_NAME = "robot-flow.txt"

    private val writer = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "robot-flow-log")
    }

    @Throws(IOException::class, SecurityException::class)
    fun ensureLogFile(context: Context): File {
        val directory = context.applicationContext.getExternalFilesDir(DIRECTORY)
            ?: throw IOException("App-specific external storage is unavailable.")
        if (!directory.exists() && !directory.mkdirs() && !directory.isDirectory) {
            throw IOException("Could not create robot log directory: ${directory.absolutePath}")
        }
        if (!directory.isDirectory) {
            throw IOException("Robot log path is not a directory: ${directory.absolutePath}")
        }

        val file = File(directory, FILE_NAME)
        FileOutputStream(file, true).use { }
        return file
    }

    fun log(context: Context, message: String, error: Throwable? = null) {
        val line = buildString {
            append(message.replace('\r', ' ').replace('\n', ' '))
            if (error != null) {
                append(" | ")
                append(error.javaClass.simpleName)
                error.message?.let { append(": ").append(it.replace('\r', ' ').replace('\n', ' ')) }
            }
        }

        if (error == null) {
            Log.i(TAG, line)
        } else {
            Log.e(TAG, line, error)
        }

        val appContext = context.applicationContext
        writer.execute {
            try {
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
                    .format(Date())
                val file = ensureLogFile(appContext)
                OutputStreamWriter(FileOutputStream(file, true), Charsets.UTF_8).use { output ->
                    output.append(timestamp).append(" ").append(line).append('\n')
                }
            } catch (exception: IOException) {
                Log.e(TAG, "Could not write robot flow log.", exception)
            } catch (exception: SecurityException) {
                Log.e(TAG, "Permission denied while writing robot flow log.", exception)
            }
        }
    }
}
