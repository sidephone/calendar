package com.sidephone.calendar.ui.screens.event.form.components.more.repeat

import androidx.annotation.StringRes
import com.sidephone.calendar.R
import com.sidephone.calendar.ui.components.core.DropDownEntry
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

internal data class MonthlyRepeatUnit(
	val monthWeek: Int,
	@StringRes override val label: Int,
	override val labelArgs: List<Any>,
) : DropDownEntry {

	companion object {
		/**
		 * The rules that make sense for [startDate], e.g. for Friday 15 January:
		 * "on 15", "on the third Friday". Near the end of a month there is also "on the last Friday",
		 * and the 5th weekday is never offered: it does not exist in every month, "last" covers it.
		 */
		fun forDate(startDate: LocalDate, locale: Locale): List<MonthlyRepeatUnit> {
			val day = startDate.dayOfMonth
			val weekday = startDate.dayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, locale)
			val nth = nthWeekday(startDate)

			val options = mutableListOf(
				MonthlyRepeatUnit(0, R.string.repeat_monthly_on_date, listOf(day))
			)
			if (nth <= 4) {
				options += MonthlyRepeatUnit(nth, nthWeekLabel(nth), listOf(weekday))
			}
			if (isInLastWeek(startDate)) {
				options += MonthlyRepeatUnit(
					-1,
					R.string.repeat_monthly_on_same_day_last_week,
					listOf(weekday)
				)
			}
			return options
		}


		/**
		 * The monthWeek value that keeps the KIND of rule the user chose valid for [startDate]:
		 * "by date" stays "by date", "Nth weekday" follows the new date, "last" stays "last" as long as
		 * the date is still in the last week of its month. Call it whenever startDate changes:
		 * `event.copy(startDate = d, monthWeek = MonthlyRepeatUnit.monthWeekFor(d, event.monthWeek))`
		 */
		fun monthWeekFor(startDate: LocalDate, current: Int): Int = when (current) {
				0 -> 0
				-1 if isInLastWeek(startDate) -> -1
				else -> nthWeekday(startDate).takeIf { it <= 4 } ?: -1
		}


		/** 1 for days 1-7, 2 for 8-14, 3 for 15-21, 4 for 22-28, 5 for 29-31. */
		private fun nthWeekday(date: LocalDate): Int = (date.dayOfMonth - 1) / 7 + 1


		private fun isInLastWeek(date: LocalDate): Boolean = date.plusDays(7).month != date.month


		@StringRes
		private fun nthWeekLabel(n: Int): Int = when (n) {
			1 -> R.string.repeat_monthly_on_same_day_first_week
			2 -> R.string.repeat_monthly_on_same_day_second_week
			3 -> R.string.repeat_monthly_on_same_day_third_week
			else -> R.string.repeat_monthly_on_same_day_fourth_week
		}
	}
}
