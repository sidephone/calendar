package com.sidephone.calendar.ui.screens.event.form.util

import com.sidephone.calendar.Settings
import java.time.LocalDate
import java.time.YearMonth

/**
 * Turns raw day/month/year input into a valid date that is not before [notBefore]. Values out of range,
 * such as the 31st of February or month 0 while the user is still typing, are clamped to the closest
 * valid ones.
 */
fun normalizeDate(day: Int, month: Int, year: Int, notBefore: LocalDate): LocalDate {
	val yearMonth = YearMonth.of(
		year.coerceIn(notBefore.year, maxOf(notBefore.year, Settings.YEAR_MAX)),
		month.coerceIn(1, 12),
	)
	val date = yearMonth.atDay(day.coerceIn(1, yearMonth.lengthOfMonth()))

	return date.coerceAtLeast(notBefore)
}
