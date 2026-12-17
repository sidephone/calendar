package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.runtime.Composable
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormTextField


@Composable
fun FormFieldTitle(event: Event, onChange: (Event) -> Unit) {
	FormTextField(
		value = event.title,
		titleResId = R.string.event_form_title,
		singleLine = true,
		onValueChange = { onChange(event.copy(title = it)) },
	)
}
