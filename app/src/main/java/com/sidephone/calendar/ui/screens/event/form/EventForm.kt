package com.sidephone.calendar.ui.screens.event.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sidephone.calendar.Settings
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.FormActionButtons
import com.sidephone.calendar.ui.screens.event.form.components.FormButtonAddReminder
import com.sidephone.calendar.ui.screens.event.form.components.FormButtonMoreOptions
import com.sidephone.calendar.ui.screens.event.form.components.more.FormFieldAddress
import com.sidephone.calendar.ui.screens.event.form.components.more.FormFieldDescription
import com.sidephone.calendar.ui.screens.event.form.components.FormFieldEndDate
import com.sidephone.calendar.ui.screens.event.form.components.FormFieldEndTime
import com.sidephone.calendar.ui.screens.event.form.components.FormFieldStartTime
import com.sidephone.calendar.ui.screens.event.form.components.FormFieldTitle
import com.sidephone.calendar.ui.screens.event.form.components.FormHeader
import com.sidephone.calendar.ui.screens.event.form.components.more.FormSectionRepeat
import com.sidephone.calendar.ui.screens.event.form.components.FormSwitchAllDay
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormCategory
import com.sidephone.calendar.ui.screens.event.form.components.reminder.FormRemindersList
import com.sidephone.calendar.ui.screens.event.form.validation.PopupInvalidForm
import com.sidephone.calendar.ui.screens.event.form.validation.SaveValidationStatus
import com.sidephone.calendar.ui.theme.Dimens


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

	var isAllDay by remember { mutableStateOf(event.startTime == null) }
	var startHour by remember { mutableIntStateOf(event.startTime?.hour ?: 9) }
	var startMinute by remember { mutableIntStateOf(event.startTime?.minute ?: 0) }
	var endHour by remember { mutableIntStateOf(event.endTime?.hour ?: 10) }
	var endMinute by remember { mutableIntStateOf(event.endTime?.minute ?: 0) }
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

		FormHeader(event)
		FormFieldTitle(event, onChange, highlightColor, textColor)
		FormSwitchAllDay(
			event, isAllDay, startHour, startMinute, endHour, endMinute,
			onChange = { allDay, event ->
				isAllDay = allDay
				onChange(event)
			},
		)

		if (!isAllDay) {
			FormFieldStartTime(
				event, startHour, startMinute, endHour, endMinute,
				onChange = { event, start, end ->
					onChange(event.copy(startTime = start, endTime = end))
					startHour = start.hour
					startMinute = start.minute
					endHour = end.hour
					endMinute = end.minute
				}
			)

			FormFieldEndTime(
				event, startHour, startMinute, endHour, endMinute,
				onChange = { event, start, end ->
					onChange(event.copy(startTime = start, endTime = end))
					startHour = start.hour
					startMinute = start.minute
					endHour = end.hour
					endMinute = end.minute
				}
			)
		}

		FormFieldEndDate(
			event, endDateTooFarInFuture, errorColor,
			onChange = { event, tooFarInTheFuture ->
				endDateTooFarInFuture = tooFarInTheFuture
				onChange(event)
			}
		)

		FormRemindersList(event, onChange)
		FormButtonAddReminder(event, onChange)

		FormCategory()

		FormButtonMoreOptions(showMoreOptions) { showMoreOptions = !showMoreOptions }
		if (showMoreOptions) {
			FormSectionRepeat(event, textColor) { onChange(it) }
			FormFieldDescription(event, onChange, highlightColor, textColor)
			FormFieldAddress(event, onChange, highlightColor, textColor)
		}

		// cancel / save
		FormActionButtons(
			event = event,
			endDateTooFarInFuture = endDateTooFarInFuture,
			onCancel = onCancel,
			onSave = onSave,
			onValidate = { validationStatus = it }
		)

		// JakeType keyboard covers the bottom of the form, when a text field is focused, so add some
		// padding to avoid it.
		Box(modifier = Modifier
			.fillMaxWidth()
			.height(Dimens.JAKE_TYPE_PADDING))

		PopupInvalidForm(validationStatus) { validationStatus = it }
	}
}
