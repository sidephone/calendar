package com.sidephone.calendar.ui.screens.event.form.components.more.repeat.end

import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.FocusRequester
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormDateField
import com.sidephone.calendar.ui.screens.event.form.util.normalizeDate

@Composable
fun FormFieldRepeatEndDate(event: Event, focusRequester: FocusRequester, onPrev: () -> Boolean, onChange: (Event) -> Unit) {
	FormDateField(
		titleResId = 0,
		day = event.untilDate?.dayOfMonth ?: event.endDate.dayOfMonth,
		month = event.untilDate?.monthValue ?: event.endDate.monthValue,
		year = event.untilDate?.year ?: event.endDate.year,
		focusRequester = focusRequester,
		onPrev = { onPrev() },
		onDateChange = { day, month, year ->
			onChange(event.copy(
				maxOccurrences = null,
				untilDate = normalizeDate(day, month, year, notBefore = event.endDate),
			))
		},
	)
}
