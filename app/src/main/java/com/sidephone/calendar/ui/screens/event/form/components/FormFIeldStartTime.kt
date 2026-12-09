package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.runtime.Composable
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormTimeField
import java.time.LocalTime


@Composable
fun FormFieldStartTime(event: Event, startHour: Int, startMinute: Int, endHour: Int, endMinute: Int, onChange: (Event, LocalTime, LocalTime) -> Unit) {
	FormTimeField(
		titleResId = R.string.event_form_start_time,
		hour = startHour,
		minute = startMinute,
		onTimeChange = { hour, minute ->
			var start = LocalTime.of(hour, minute)
			// Local state is the source of truth (the `event` prop may lag behind).
			var end = LocalTime.of(endHour, endMinute)

			if (event.endDate == event.startDate && hour == 23) {
				if (minute == 59) {
					start = LocalTime.of(23, 58)
					end = LocalTime.of(23, 59)
				} else if (end.isBefore(start)) {
					end = LocalTime.of(23, 59)
				}
			} else if (event.endDate == event.startDate && end.isBefore(start)) {
				end = start.plusHours(1)
			}

			onChange(event, start, end)
		},
		onDone = { /* no-op */ }
	)
}
