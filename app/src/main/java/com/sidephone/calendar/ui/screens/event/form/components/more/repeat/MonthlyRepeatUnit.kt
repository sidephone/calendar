package com.sidephone.calendar.ui.screens.event.form.components.more.repeat

import androidx.annotation.StringRes
import com.sidephone.calendar.R
import com.sidephone.calendar.ui.components.DropDownEntry

internal enum class MonthlyRepeatUnit(
	val type: Int,
	@StringRes override val label: Int
) : DropDownEntry {
	ON_DATE(0, R.string.repeat_monthly_on_date),
	ON_WEEK_DAY(1, R.string.repeat_monthly_on_same_day_first_week);

	companion object {
		fun from(eventMonthWeek: Int) = if (eventMonthWeek == 0) ON_DATE else ON_WEEK_DAY
	}
}
