package com.sidephone.calendar.ui.screens.event.form.components.more

import androidx.compose.runtime.Composable
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormTextField


@Composable
fun FormFieldAddress(event: Event, onChange: (Event) -> Unit) {
	FormTextField(
		value = event.address ?: "",
		onValueChange = { onChange(event.copy(address = it)) },
		singleLine = true,
		titleResId = R.string.event_form_address,
	)
}
