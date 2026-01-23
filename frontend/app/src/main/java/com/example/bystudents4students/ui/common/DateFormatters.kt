package com.example.bystudents4students.ui.common

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
fun formatTime(time: String?): String {
    if (time.isNullOrBlank()) return "-"
    return try {
        val parsed = LocalTime.parse(time)
        parsed.format(DateTimeFormatter.ofPattern("HH:mm"))
    } catch (e: Exception) {
        time
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun formatDate(date: String?): String {
    if (date.isNullOrBlank()) return "-"
    return try {
        val parsed = LocalDate.parse(date)
        parsed.format(
            DateTimeFormatter.ofPattern("dd. MMM yyyy", Locale("sr"))
        )
    } catch (e: Exception) {
        date
    }
}