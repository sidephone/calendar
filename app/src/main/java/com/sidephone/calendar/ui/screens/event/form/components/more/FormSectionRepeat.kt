package com.sidephone.calendar.ui.screens.event.form.components.more

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.sidephone.calendar.core.events.EventRecurrence
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.FormDropDownRepeatFrequency
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.FormMultiselectWeekdayRepeat

@Composable
fun FormSectionRepeat(event: Event, textColor: Color, onChange: (Event) -> Unit) {
	FormDropDownRepeatFrequency(
		modifier = Modifier,
		frequency = event.freq,
		interval = event.interval,
		textColor = textColor,
		onChange = { freq, interval -> onChange(event.copy(freq = freq, interval = interval)) }
	)

	if (event.freq == EventRecurrence.Freq.WEEKLY) {
		FormMultiselectWeekdayRepeat(
			modifier = Modifier,
			textColor = textColor
		)
	}

	if (event.freq == EventRecurrence.Freq.MONTHLY) {
		// Repeat on:
		// * <current date>
		// * <current day of week>
	}

	// Ends
	// * never
	// * on <date>
	// * after <n repeats>

}
