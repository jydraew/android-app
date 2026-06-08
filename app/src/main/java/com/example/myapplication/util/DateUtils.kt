package com.example.myapplication.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DateUtils {
    private val dateFormatter = SimpleDateFormat("MM/dd", Locale.getDefault())
    private val fullDateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun toDateString(timestamp: Long): String = dateFormatter.format(timestamp)
    fun toFullDateString(timestamp: Long): String = fullDateFormatter.format(timestamp)

    fun getDayStart(timestamp: Long): Long = Calendar.getInstance().apply {
        timeInMillis = timestamp
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun getDayEnd(timestamp: Long): Long = Calendar.getInstance().apply {
        timeInMillis = timestamp
        set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59); set(Calendar.MILLISECOND, 999)
    }.timeInMillis

    fun getTodayGreeting(): String {
        return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "좋은 아침이에요! ☀️"
            in 12..17 -> "좋은 오후예요! 🌤️"
            else -> "좋은 저녁이에요! 🌙"
        }
    }

    fun formatTimestamp(timestamp: Long): String {
        return SimpleDateFormat("a h:mm", Locale.KOREAN).format(timestamp)
    }
}

