package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.runtime.Composable
import com.sidephone.calendar.db.Event

@Composable
fun FormSectionRepeat(event: Event, onChange: (Event) -> Unit) {
	// [ repeat count: Int ]   [ repeat unit: EventRecurrence.Freq ]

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
