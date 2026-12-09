package com.sidephone.calendar.ui.screens.event.form.components.reminder

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormCategory
import com.sidephone.calendar.ui.theme.Dimens


@Composable
fun FormRemindersList(event: Event, onChange: (Event) -> Unit) {
	if (event.reminders.isNotEmpty()) {
		// title
		FormCategory(titleResId = R.string.reminder_list_title)

		// note about all day events
		if (event.startTime == null) {
			Text(
				style = MaterialTheme.typography.bodyMedium,
				fontStyle = FontStyle.Italic,
				modifier = Modifier.padding(horizontal = Dimens.FORM_INPUT_SPACING),
				text = stringResource(R.string.event_form_all_day_starts_at),
			)
		}
	}

	// reminders list
	event.reminders.forEachIndexed { i, minutes ->
		FormReminderField(
			modifier = Modifier.padding(vertical = 0.dp), // the delete button produces padding itself
			minutes = minutes,
			onTimeChange = { minutes ->
				onChange(
					event.copy(
						reminders =
							event.reminders.toMutableList().apply { set(i, minutes) }
					))
			},
			onDeleteEntry = {
				onChange(
					event.copy(
						reminders =
							event.reminders.toMutableList().apply { removeAt(i) }
					))
			}
		)
	}
}
