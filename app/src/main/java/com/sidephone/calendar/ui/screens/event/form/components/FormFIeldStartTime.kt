package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.runtime.Composable
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormTimeField
import com.sidephone.calendar.ui.screens.event.form.util.applyStartTime
import java.time.LocalTime


@Composable
fun FormFieldStartTime(event: Event, startHour: Int, startMinute: Int, endHour: Int, endMinute: Int, onChange: (Event) -> Unit) {
	FormTimeField(
		titleResId = R.string.event_form_start_time,
		hour = startHour,
		minute = startMinute,
		onTimeChange = { hour, minute ->
			// Local state is the source of truth (the `event` prop may lag behind).
			onChange(applyStartTime(event, LocalTime.of(endHour, endMinute), hour, minute))
		},
		onDone = { /* no-op */ }
	)
}
