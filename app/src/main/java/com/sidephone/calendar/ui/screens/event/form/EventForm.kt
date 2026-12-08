package com.sidephone.calendar.ui.screens.event.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.sidephone.calendar.R
import com.sidephone.calendar.Settings
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.components.popup.PopupButton
import com.sidephone.calendar.ui.screens.calendar.util.toLocaleFormat
import com.sidephone.calendar.ui.screens.event.form.reminder.FormReminderField
import com.sidephone.calendar.ui.screens.event.form.validation.PopupInvalidForm
import com.sidephone.calendar.ui.screens.event.form.validation.SaveValidationStatus
import com.sidephone.calendar.ui.screens.event.form.validation.validateEvent
import com.sidephone.calendar.ui.screens.event.util.generateSaneEventTimes
import com.sidephone.calendar.ui.theme.DISABLED_ALPHA
import com.sidephone.calendar.ui.theme.Dimens
import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalTime


@Composable
fun EventForm(
	modifier: Modifier,
	event: Event,
	onChange: (Event) -> Unit,
	onSave: () -> Unit,
	onCancel: () -> Unit
) {
	var showMoreOptions by remember { mutableStateOf(false) }
	var validationStatus: Triple<SaveValidationStatus, String, Int> by remember { mutableStateOf(Triple(SaveValidationStatus.OK, "", 0)) }

	val (defaultStartTime, defaultEndTime, _) = generateSaneEventTimes(event.startDate)

	var isAllDay by remember { mutableStateOf(event.startTime == null) }
	var startHour by remember { mutableIntStateOf(event.startTime?.hour ?: defaultStartTime.hour) }
	var startMinute by remember { mutableIntStateOf(event.startTime?.minute ?: defaultStartTime.minute) }
	var endHour by remember { mutableIntStateOf(event.endTime?.hour ?: defaultEndTime.hour) }
	var endMinute by remember { mutableIntStateOf(event.endTime?.minute ?: defaultEndTime.minute) }

	var endDateTooFarInFuture by remember { mutableStateOf(event.endDate.isAfter(event.startDate.plusDays(Settings.EVENT_DAYS_MAX))) }

	val errorColor = MaterialTheme.colorScheme.error
	val highlightColor = MaterialTheme.colorScheme.secondary
	val textColor = MaterialTheme.colorScheme.onBackground

	Column(
		modifier = modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState()),
		verticalArrangement = Arrangement.spacedBy(Dimens.FORM_INPUT_SPACING)
	) {

		// header
		Row(
			modifier = Modifier.padding(vertical = Dimens.FORM_INPUT_SPACING).fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(Dimens.FORM_INPUT_SPACING),
			verticalAlignment = Alignment.CenterVertically
		) {
			Text(
				style = MaterialTheme.typography.titleLarge,
				text = stringResource(
					if (event.id == 0L) R.string.event_form_title_add else R.string.event_form_title_edit,
				)
			)

			Text(
				style = MaterialTheme.typography.titleMedium,
				text = "(${event.startDate.toLocaleFormat()})"
			)
		}

		// title
		FormTextField(
			value = event.title,
			titleResId = R.string.event_form_title,
			onValueChange = { onChange(event.copy(title = it)) },
			singleLine = true,
			outlineColor = highlightColor,
			cursorColor = textColor
		)

		// all-day switch
		FormSwitch(
			title = stringResource(R.string.event_form_all_day, event.startDate.toLocaleFormat()),
			value = isAllDay,
			disabled = false,
			onValueChange = { allDay ->
				isAllDay = allDay
				onChange(
					if (allDay) event.copy(startTime = null, endTime = null)
					else event.copy(
						startTime = LocalTime.of(startHour, startMinute),
						endTime = LocalTime.of(endHour, endMinute),
					)
				)
			}
		)

		if (!isAllDay) {
			// start time
			FormTimeField(
				titleResId = R.string.event_form_start_time,
				hour = startHour,
				minute = startMinute,
				onTimeChange = { hour, minute ->
					var start = LocalTime.of(hour, minute)
					// Local state is the source of truth (the `event` prop may lag behind).
					var end = LocalTime.of(endHour, endMinute)

					if (event.endDate == event.startDate && hour == 23) {
						if (minute == 59) {
							start = LocalTime.of(23, 58)
							end = LocalTime.of(23, 59)
						} else if (end.isBefore(start)) {
							end = LocalTime.of(23, 59)
						}
					} else if (event.endDate == event.startDate && end.isBefore(start)) {
						end = start.plusHours(1)
					}

					onChange(event.copy(startTime = start, endTime = end))
					startHour = start.hour
					startMinute = start.minute
					endHour = end.hour
					endMinute = end.minute
				},
				onDone = { /* no-op */ }
			)

			// end time
			FormTimeField(
				titleResId = R.string.event_form_end_time,
				hour = endHour,
				minute = endMinute,
				onTimeChange = { hour, minute ->
					var start = LocalTime.of(startHour, startMinute)
					var end = LocalTime.of(hour, minute)

					if (event.startDate == event.endDate && start.hour == 23 && end.isBefore(start)) {
						if (startMinute == 59) {
							start = LocalTime.of(23, 58)
						}
						end = start.plusMinutes(1)
					} else if (event.startDate == event.endDate && end.isBefore(start)) {
						end = start.plusHours(1)
					}

					onChange(event.copy(startTime = start, endTime = end))
					startHour = start.hour
					startMinute = start.minute
					endHour = end.hour
					endMinute = end.minute
				},
				onDone = { /* no-op */ }
			)
		}

		// end date
		FormDateField(
			titleResId = R.string.event_form_end_date,
			day = event.endDate.dayOfMonth,
			month = event.endDate.monthValue,
			year = event.endDate.year,
			onDateChange = { day, month, year ->
				val start = LocalDate.of(event.startDate.year, event.startDate.monthValue, event.startDate.dayOfMonth)
				val maxEnd = start.plus(Settings.EVENT_DAYS_MAX, java.time.temporal.ChronoUnit.DAYS)

				var end: LocalDate
				try {
					end = LocalDate.of(year, month, day)
				} catch (_: DateTimeException) {
					end = LocalDate.of(
						year.coerceIn(start.year, 2100),
						month.coerceIn(1, 12),
						day.coerceIn(1, 28),
					)
				}

				if (end.isBefore(start)) {
					end = start
				}

				if (event.startTime != null && event.endTime != null && event.endTime.isBefore(event.startTime) && !end.isAfter(start)) {
					end = start.plus(1, java.time.temporal.ChronoUnit.DAYS)
				}

				endDateTooFarInFuture = (end.isAfter(maxEnd))

				onChange(event.copy(endDate = LocalDate.of(end.year, end.monthValue, end.dayOfMonth)))
			}
		)

		// end date error
		if (endDateTooFarInFuture) {
			Text(
				modifier = Modifier
					.padding(horizontal = Dimens.FORM_INPUT_SPACING)
					.fillMaxWidth(),
				style = MaterialTheme.typography.bodyLarge,
				color = errorColor,
				text = stringResource(R.string.event_form_error_end_date_too_far_in_future)
			)
		}

		// reminders section
		if (event.reminders.isNotEmpty()) {
			FormCategory(titleResId = R.string.reminder_list_title)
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

		// add reminder
		PopupButton(
			text = stringResource(
				if (event.reminders.isEmpty()) R.string.reminder_add_new else R.string.add_more
			),
			textColor = MaterialTheme.colorScheme.onTertiary,
			backgroundColor = MaterialTheme.colorScheme.tertiary,
			selectedTextColor = MaterialTheme.colorScheme.tertiary,
			selectedBackground = MaterialTheme.colorScheme.onTertiary,
			onClick = {
				onChange(event.copy(reminders = event.reminders + Settings.REMINDER_DEFAULT))
			}
		)

		FormCategory()

		// more options
		PopupButton(
			text = stringResource(R.string.event_form_show_more_options) + (if (showMoreOptions) " ▲" else " ▼"),
			textColor = MaterialTheme.colorScheme.onTertiary,
			backgroundColor = MaterialTheme.colorScheme.tertiary,
			selectedTextColor = MaterialTheme.colorScheme.tertiary,
			selectedBackground = MaterialTheme.colorScheme.onTertiary,
			onClick = { showMoreOptions = !showMoreOptions }
		)

		if (showMoreOptions) {
			// description
			FormTextField(
				value = event.description,
				titleResId = R.string.event_form_description,
				onValueChange = { onChange(event.copy(description = it)) },
				singleLine = false,
				outlineColor = highlightColor,
				cursorColor = textColor
			)

			// address
			FormTextField(
				value = event.address ?: "",
				onValueChange = { onChange(event.copy(address = it)) },
				titleResId = R.string.event_form_address,
				singleLine = true,
				outlineColor = highlightColor,
				cursorColor = textColor
			)
		}

		// cancel / save
		Row(
			Modifier.padding(vertical = Dimens.FORM_INPUT_SPACING),
			horizontalArrangement = Arrangement.spacedBy(Dimens.FORM_INPUT_SPACING)
		) {
			PopupButton(
				modifier = Modifier.weight(1f),
				textResId = R.string.event_form_cancel,
				textColor = MaterialTheme.colorScheme.onTertiary,
				backgroundColor = MaterialTheme.colorScheme.tertiary,
				selectedTextColor = MaterialTheme.colorScheme.tertiary,
				selectedBackground = MaterialTheme.colorScheme.onTertiary,
				onClick = onCancel
			)

			PopupButton(
				modifier = Modifier.weight(1f),
				enabled = event.title.isNotBlank(),
				disabledAlpha = DISABLED_ALPHA,
				textResId = R.string.event_form_save,
				textColor = MaterialTheme.colorScheme.onPrimaryContainer,
				backgroundColor = MaterialTheme.colorScheme.primaryContainer,
				selectedTextColor = MaterialTheme.colorScheme.onPrimary,
				selectedBackground = MaterialTheme.colorScheme.primary,
				onClick = {
					val result = validateEvent(event)
					validationStatus = result
					if (event.title.isNotBlank() && !endDateTooFarInFuture && validationStatus.first == SaveValidationStatus.OK) {
						onSave()
					}
				}
			)
		}

		// JakeType keyboard covers the bottom of the form, when a text field is focused, so add some
		// padding to avoid it.
		Box(modifier = Modifier
			.fillMaxWidth()
			.height(Dimens.JAKE_TYPE_PADDING))

		PopupInvalidForm(validationStatus) { validationStatus = it }
	}
}
