package com.sidephone.calendar.ui.screens.event.form.components.more.repeat.end

import androidx.annotation.StringRes
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.components.core.DropDownEntry

internal enum class RepeatEndUnit(
	val endType: Int,
	@StringRes override val label: Int
) : DropDownEntry {
	NEVER(0, R.string.repeat_end_never),
	ON_DATE(1, R.string.repeat_end_date),
	AFTER_N(2, R.string.repeat_end_count);

	companion object {
		fun from(event: Event) = when {
			event.untilDate != null -> ON_DATE
			event.maxOccurrences != null -> AFTER_N
			else -> NEVER
		}
	}
}
