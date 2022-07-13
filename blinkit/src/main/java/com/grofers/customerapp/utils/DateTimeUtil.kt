package com.grofers.customerapp.utils

import java.text.SimpleDateFormat
import java.util.*

object DateTimeUtil {
    fun getDate(milliSeconds: Long, dateFormat: String?): String? {
        val formatter = SimpleDateFormat(dateFormat, Locale.getDefault())
        val calendar: Calendar = Calendar.getInstance()
        calendar.timeInMillis = milliSeconds
        return formatter.format(calendar.time)
    }

    fun isTimestampOlderThan(timestamp: Long, numberOfDays: Int): Boolean {
        val refreshInterval = daysToMillisecond(numberOfDays)
        val timeSinceLastRefresh =
            (System.currentTimeMillis() - timestamp)
        return refreshInterval in 1 until timeSinceLastRefresh
    }

    private fun daysToMillisecond(numberOfDays: Int) = (numberOfDays * 24 * 60 * 60 * 1000)
}
