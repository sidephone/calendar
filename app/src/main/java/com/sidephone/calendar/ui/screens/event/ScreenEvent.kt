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
import androidx.compose.ui.platform.LocalConfiguration
import com.sidephone.calendar.core.Calendar
import com.sidephone.calendar.core.events.EventOccurrence
import com.sidephone.calendar.core.events.EventRecurrence
import com.sidephone.calendar.core.grid.DayGrid
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.EventForm
import com.sidephone.calendar.ui.screens.event.form.util.occurrenceDraft
import com.sidephone.calendar.ui.screens.event.form.util.seriesFromDraft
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

	val locale = LocalConfiguration.current.locales[0]

	// New event: a blank draft exists immediately. Edit: starts empty until loaded.
	var draft by remember(eventId) {
		val selectedDate = calendar.date.value.let { (year, month, day) -> LocalDate.of(year, month, day) }
		mutableStateOf(if (eventId == 0L) Event.create(selectedDate, locale) else null)
	}

	// Recurring event: the stored event and the occurrence that was opened
	var recurringChild by remember(eventId) { mutableStateOf<Pair<Event, EventOccurrence>?>(null) }

	// Only runs for edits: fetch the saved event once and use it as the draft. For a recurring
	// event, show the opened occurrence, not the first one.
	if (eventId != 0L) {
		LaunchedEffect(eventId) {
			val base = calendar.getEvent(eventId)
			val occurrence = (calendar.grid.value as? DayGrid)?.occurrence()?.takeIf { it.eventId == eventId }

			if (base != null && occurrence != null && base.freq != EventRecurrence.Freq.NONE) {
				recurringChild = base to occurrence
				draft = occurrenceDraft(base, occurrence)
			} else {
				draft = base
			}

			if (draft == null) onBack()      // should never happen; just leave
		}
	}

	draft?.let { event ->
		EventForm(
			modifier = modifier.fillMaxSize().padding(Dimens.FORM_INPUT_SPACING),
			event = event,
			recurringChild = recurringChild,
			onChange = { draft = it },
			onSave = {
				recurringChild?.let { (base, _) -> calendar.saveSeries(seriesFromDraft(base, event)) } ?: calendar.saveEvent(event)
				onBack()
			},
			onSaveOccurrence = { override -> calendar.saveOccurrence(override); onBack() },
			onCancel = { onBack() },
		)
	}
}
