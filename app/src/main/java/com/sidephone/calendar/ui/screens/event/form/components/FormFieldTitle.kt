package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormTextField


@Composable
fun FormFieldTitle(event: Event, onChange: (Event) -> Unit, highlightColor: Color, textColor: Color) {
	FormTextField(
		value = event.title,
		titleResId = R.string.event_form_title,
		onValueChange = { onChange(event.copy(title = it)) },
		singleLine = true,
		outlineColor = highlightColor,
		cursorColor = textColor
	)
}
