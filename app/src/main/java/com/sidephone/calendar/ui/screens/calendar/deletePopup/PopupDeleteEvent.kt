package com.sidephone.calendar.ui.screens.calendar.deletePopup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.res.stringResource
import com.sidephone.calendar.R
import com.sidephone.calendar.core.Action
import com.sidephone.calendar.core.Calendar
import com.sidephone.calendar.core.grid.DayGrid
import com.sidephone.calendar.ui.components.CalendarPopup


@Composable
fun PopupDeleteEvent(calendar: Calendar, onDismiss: () -> Unit) {
	val grid = calendar.grid.collectAsState().value

	if (grid !is DayGrid || grid.occurrence() == null) {
		PopupDeleteError(onDismiss)
		return
	}

	val title = grid.occurrenceTitle().ifBlank { stringResource(R.string.event_no_title) }

	if (grid.eventRecurs()) PopupDeleteMulti(calendar, title, onDismiss)
	else PopupDeleteSingle(calendar, title, onDismiss)
}


@Composable
private fun PopupDeleteMulti(calendar: Calendar, title: String, onDismiss: () -> Unit) {
		CalendarPopup(
			titleResId = R.string.event_delete_single_title,
			body = stringResource(R.string.event_delete_recurring_question, title),
			confirmButtonResId = R.string.event_delete_recurring_all,
			extraButtonResId = R.string.event_delete_recurring_one,
			onConfirm = { calendar.onAction(Action.DELETE) },
			onExtra = { calendar.onAction(Action.DELETE_OCCURRENCE) },
			onDismiss = onDismiss
		)
}


@Composable
private fun PopupDeleteSingle(calendar: Calendar, title: String, onDismiss: () -> Unit) {
	CalendarPopup(
			titleResId = R.string.event_delete_single_title,
			body = stringResource(R.string.event_delete_single_question, title),
			confirmButtonResId = R.string.delete,
			onConfirm = { calendar.onAction(Action.DELETE) },
			onDismiss = onDismiss
		)
}


@Composable
private fun PopupDeleteError(onDismiss: () -> Unit) {
	CalendarPopup(
		titleResId = R.string.error,
		bodyResId = R.string.event_delete_error,
		cancelButtonResId = android.R.string.ok,
		onDismiss = onDismiss
	)
}
