package com.sidephone.calendar.ui.screens.calendar.util

import android.content.Context
import android.text.format.DateFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

fun LocalTime.toLocaleFormat(context: Context): String {
	val skeleton = if (DateFormat.is24HourFormat(context)) "Hm" else "hm"
	val pattern = DateFormat.getBestDateTimePattern(Locale.getDefault(), skeleton)
	return format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
}

fun LocalDate.toLocaleFormat(): String {
	val pattern = DateFormat.getBestDateTimePattern(Locale.getDefault(), "yMd")
	return format(DateTimeFormatter.ofPattern(pattern, Locale.getDefault()))
}
