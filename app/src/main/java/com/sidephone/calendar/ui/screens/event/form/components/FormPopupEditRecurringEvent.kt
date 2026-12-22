package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sidephone.calendar.R
import com.sidephone.calendar.core.events.EventOccurrence
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.db.EventOverride
import com.sidephone.calendar.ui.components.CalendarPopup
import com.sidephone.calendar.ui.screens.event.form.util.overrideFromDraft
import com.sidephone.calendar.ui.screens.event.form.util.repeatChanged

/**
 * Asks whether the changes in [draft] apply only to [occurrence], or to all occurrences of the
 * recurring [base] event.
 */
@Composable
fun FormPopupEditRecurringEvent(
	base: Event,
	occurrence: EventOccurrence,
	draft: Event,
	onSaveCurrent: (override: EventOverride) -> Unit,
	onSaveAll: () -> Unit,
	onDismiss: () -> Unit,
) {
	val title = draft.title.ifBlank { stringResource(R.string.event_no_title) }
	var body = stringResource(R.string.event_edit_recurring_question, title)
	if (repeatChanged(base, draft)) {
		body = "${body}\n\n${stringResource(R.string.event_edit_recurring_repeat_note)}"
	}

	CalendarPopup(
		titleResId = R.string.event_edit_recurring_title,
		body = body,
		confirmButtonResId = R.string.event_edit_recurring_all,
		extraButtonResId = R.string.event_edit_recurring_one,
		onConfirm = onSaveAll,
		onExtra = { onSaveCurrent(overrideFromDraft(base, occurrence, draft)) },
		onDismiss = onDismiss
	)
}
