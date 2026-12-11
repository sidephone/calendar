package com.sidephone.calendar.ui.screens.event.form.components.more

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormTextField


@Composable
fun FormFieldAddress(event: Event, onChange: (Event) -> Unit, highlightColor: Color, textColor: Color) {
	FormTextField(
		value = event.address ?: "",
		onValueChange = { onChange(event.copy(address = it)) },
		titleResId = R.string.event_form_address,
		singleLine = true,
		outlineColor = highlightColor,
		cursorColor = textColor
	)
}
