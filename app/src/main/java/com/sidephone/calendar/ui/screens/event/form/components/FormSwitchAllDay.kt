package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.calendar.util.toLocaleFormat
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormSwitch
import com.sidephone.calendar.ui.screens.event.form.util.applyAllDay
import java.time.LocalDateTime
import java.time.LocalTime

@Composable
fun FormSwitchAllDay(
	event: Event,
	isAllDay: Boolean,
	startHour: Int,
	startMinute: Int,
	endHour: Int,
	endMinute: Int,
	useDefaultTimes: Boolean,
	onChange: (Boolean, Event) -> Unit
) {
	FormSwitch(
		title = stringResource(R.string.event_form_all_day, event.startDate.toLocaleFormat()),
		value = isAllDay,
		disabled = false,
		onValueChange = { allDay -> onChange(
			allDay,
			applyAllDay(
				event, allDay, LocalTime.of(startHour, startMinute), LocalTime.of(endHour, endMinute),
				defaultTimesAt = if (useDefaultTimes) LocalDateTime.now() else null,
			)
		)}
	)
}
