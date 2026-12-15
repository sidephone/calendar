package com.sidephone.calendar.ui.screens.event.form.components.more

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.sidephone.calendar.core.events.EventRecurrence
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.FormDropDownMonthlyRepeatDays
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.FormDropDownRepeatFrequency
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.FormMultiselectWeeklyRepeatDays
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.end.FormRepeatEnd

@Composable
fun FormSectionRepeat(event: Event, textColor: Color, onChange: (Event) -> Unit) {
	FormDropDownRepeatFrequency(
		frequency = event.freq,
		interval = event.interval,
		textColor = textColor,
		event = event,
		onChange = onChange
	)

	if (event.freq == EventRecurrence.Freq.WEEKLY) {
		FormMultiselectWeeklyRepeatDays(modifier = Modifier, textColor = textColor, event = event, onChange = onChange)
	}

	if (event.freq == EventRecurrence.Freq.MONTHLY) {
		FormDropDownMonthlyRepeatDays(modifier = Modifier, textColor = textColor, event = event, onChange = onChange)
	}

	if (event.freq != EventRecurrence.Freq.NONE) {
		FormRepeatEnd(modifier = Modifier, textColor = textColor, event = event, onChange = onChange)
	}
}
