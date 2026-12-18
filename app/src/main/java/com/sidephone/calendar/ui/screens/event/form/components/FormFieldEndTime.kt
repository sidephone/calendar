package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.runtime.Composable
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormTimeField
import com.sidephone.calendar.ui.screens.event.form.util.applyEndTime
import java.time.LocalTime


@Composable
fun FormFieldEndTime(
	event: Event,
	startHour: Int,
	startMinute: Int,
	endHour: Int,
	endMinute: Int,
	onChange: (Event) -> Unit
) {
	FormTimeField(
		titleResId = R.string.event_form_end_time,
		hour = endHour,
		minute = endMinute,
		onTimeChange = { hour, minute ->
			onChange(applyEndTime(event, LocalTime.of(startHour, startMinute), hour, minute))
		},
		onDone = { /* no-op */ }
	)
}
