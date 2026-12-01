package com.ooredoo_robot_app.utils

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
}