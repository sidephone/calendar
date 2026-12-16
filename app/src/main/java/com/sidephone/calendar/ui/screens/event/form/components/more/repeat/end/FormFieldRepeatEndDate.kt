package com.sidephone.calendar.ui.screens.event.form.components.more.repeat.end

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.FocusRequester
import com.sidephone.calendar.db.Event

@Composable
fun FormFieldRepeatEndDate(focusRequester: FocusRequester, onPrev: () -> Boolean, event: Event) {
	Text(text = " <date field> ")
}
