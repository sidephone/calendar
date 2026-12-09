package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.runtime.Composable
import com.sidephone.calendar.R
import com.sidephone.calendar.Settings
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormButtonSecondary

@Composable
fun FormButtonAddReminder(event: Event, onChange: (Event) -> Unit) {
	FormButtonSecondary(
		textResId = if (event.reminders.isEmpty()) R.string.reminder_add_new else R.string.add_more,
		onClick = { onChange(event.copy(reminders = event.reminders + Settings.REMINDER_DEFAULT)) }
	)
}
