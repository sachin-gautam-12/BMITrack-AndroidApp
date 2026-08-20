package com.ivinnovations.bmitrack.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val shortDateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
    private val fullDateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    fun shortDate(millis: Long): String = shortDateFormat.format(Date(millis))
    fun fullDate(millis: Long): String = fullDateFormat.format(Date(millis))
}
