package com.sidephone.calendar.ui.screens.event.form.more

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.sidephone.calendar.db.Event

@Composable
fun FormSectionRepeat(event: Event, textColor: Color, onChange: (Event) -> Unit) {
	// [ repeat count: Int ]   [ repeat unit: EventRecurrence.Freq ]
	FormDropDownRepeatFrequency(
		modifier = Modifier,
		frequency = event.freq,
		interval = event.interval,
		textColor = textColor,
		onChange = { freq, interval -> onChange(event.copy(freq = freq, interval = interval)) }
	)

	// WHEN WEEKLY
	// Repeat on: [M] [T] [W] [T] [F] [S] [S]

	// WHEN MONTHLY
	// Repeat on:
	// * <current date>
	// * <current day of week>

	// Ends
	// * never
	// * on <date>
	// * after <n repeats>

}
