package com.sidephone.calendar.ui.screens.event.form.components.more

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormTextField


@Composable
fun FormFieldDescription(event: Event, onChange: (Event) -> Unit, highlightColor: Color, textColor: Color) {
	FormTextField(
		value = event.description,
		titleResId = R.string.event_form_description,
		onValueChange = { onChange(event.copy(description = it)) },
		singleLine = false,
		outlineColor = highlightColor,
		cursorColor = textColor
	)
}
