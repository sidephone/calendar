package com.sidephone.calendar.ui.screens.event.form.components.more.repeat

import androidx.annotation.StringRes
import com.sidephone.calendar.R
import com.sidephone.calendar.core.events.EventRecurrence
import com.sidephone.calendar.ui.components.core.DropDownEntry


internal enum class RepeatUnit(
	val frequency: EventRecurrence.Freq,
	@StringRes override val label: Int
) : DropDownEntry {
	NONE(EventRecurrence.Freq.NONE, R.string.repeat_option_none),
	DAILY(EventRecurrence.Freq.DAILY, R.string.repeat_option_daily),
	WEEKLY(EventRecurrence.Freq.WEEKLY, R.string.repeat_option_weekly),
	MONTHLY(EventRecurrence.Freq.MONTHLY, R.string.repeat_option_monthly),
	YEARLY(EventRecurrence.Freq.YEARLY, R.string.repeat_option_yearly);

	companion object {
		fun from(freq: EventRecurrence.Freq) = when (freq) {
			EventRecurrence.Freq.NONE -> NONE
			EventRecurrence.Freq.DAILY -> DAILY
			EventRecurrence.Freq.WEEKLY -> WEEKLY
			EventRecurrence.Freq.MONTHLY -> MONTHLY
			EventRecurrence.Freq.YEARLY -> YEARLY
		}
	}
}

internal enum class RepeatUnitNoSelection(val frequency: EventRecurrence.Freq, @StringRes override val label: Int) : DropDownEntry {
	NONE(EventRecurrence.Freq.NONE, R.string.repeat_option_none),
	DAILY(EventRecurrence.Freq.DAILY, R.string.repeat_option_daily_no_selection),
	WEEKLY(EventRecurrence.Freq.WEEKLY, R.string.repeat_option_weekly_no_selection),
	MONTHLY(EventRecurrence.Freq.MONTHLY, R.string.repeat_option_monthly_no_selection),
	YEARLY(EventRecurrence.Freq.YEARLY, R.string.repeat_option_yearly_no_selection);
}
