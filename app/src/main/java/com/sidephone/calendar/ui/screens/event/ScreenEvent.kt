package com.sidephone.calendar.ui.screens.event

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sidephone.calendar.core.Calendar
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.EventForm
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.MonthlyRepeatUnit
import com.sidephone.calendar.ui.theme.Dimens
import java.time.LocalDate

@Composable
fun ScreenEvent(
	modifier: Modifier,
	calendar: Calendar,
	eventId: Long,
	onBack: () -> Unit
) {
	BackHandler(enabled = true) { onBack() }

	// New event: a blank draft exists immediately. Edit: starts empty until loaded.
	var draft by remember(eventId) {
		val selectedDate = calendar.date.value.let { (year, month, day) -> LocalDate.of(year, month, day) }
		mutableStateOf(
			if (eventId == 0L) Event(title = "", startDate = selectedDate, monthWeek = MonthlyRepeatUnit.monthWeekFor(selectedDate, 0))
			else null
		)
	}

	// Only runs for edits: fetch the saved event once and use it as the draft.
	if (eventId != 0L) {
		LaunchedEffect(eventId) {
			draft = calendar.getEvent(eventId)
			if (draft == null) onBack()      // should never happen; just leave
		}
	}

	draft?.let { event ->
		EventForm(
			modifier = modifier.fillMaxSize().padding(Dimens.FORM_INPUT_SPACING),
			event = event,
			onChange = { draft = it },
			onSave = { calendar.saveEvent(event); onBack() },
			onCancel = { onBack() },
		)
	}
}
