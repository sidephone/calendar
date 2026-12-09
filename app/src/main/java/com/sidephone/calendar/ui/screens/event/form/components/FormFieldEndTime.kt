package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.runtime.Composable
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormTimeField
import java.time.LocalTime


@Composable
fun FormFieldEndTime(
	event: Event,
	startHour: Int,
	startMinute: Int,
	endHour: Int,
	endMinute: Int,
	onChange: (Event, LocalTime, LocalTime) -> Unit
) {
	FormTimeField(
		titleResId = R.string.event_form_end_time,
		hour = endHour,
		minute = endMinute,
		onTimeChange = { hour, minute ->
			var start = LocalTime.of(startHour, startMinute)
			var end = LocalTime.of(hour, minute)

			if (event.startDate == event.endDate && start.hour == 23 && end.isBefore(start)) {
				if (startMinute == 59) {
					start = LocalTime.of(23, 58)
				}
				end = start.plusMinutes(1)
			} else if (event.startDate == event.endDate && end.isBefore(start)) {
				end = start.plusHours(1)
			}

			onChange(event, start, end)
		},
		onDone = { /* no-op */ }
	)
}
