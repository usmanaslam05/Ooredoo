package com.ooredoo_robot_app.utils

import android.content.Context
import com.ooredoo_robot_app.R
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

object DateTimeManager {
    /* Date function */
    fun getCurrentDate(): String {
        return LocalDate.now().format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy")
        )
    }

    /* Time function */
    fun getCurrentTime(): String {
        return LocalTime.now().format(
            DateTimeFormatter.ofPattern("hh:mm a")
        )
    }

    fun getGreetingTextAccordingToTime(context: Context): String{
        return when (LocalTime.now().hour) {
            in 5..11 -> context.getString(R.string.home_greeting_morning)
            in 12..16 -> context.getString(R.string.home_greeting_afternoon)
            in 17..20 -> context.getString(R.string.home_greeting_evening)
            else -> context.getString(R.string.home_greeting_night)
        }
    }
}