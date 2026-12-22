package com.sidephone.calendar.ui.screens.event.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sidephone.calendar.Settings
import com.sidephone.calendar.core.events.EventOccurrence
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.db.EventOverride
import com.sidephone.calendar.ui.screens.event.form.components.FormActionButtons
import com.sidephone.calendar.ui.screens.event.form.components.FormButtonAddReminder
import com.sidephone.calendar.ui.screens.event.form.components.FormButtonMoreOptions
import com.sidephone.calendar.ui.screens.event.form.components.FormFieldEndDate
import com.sidephone.calendar.ui.screens.event.form.components.FormFieldEndTime
import com.sidephone.calendar.ui.screens.event.form.components.FormFieldStartTime
import com.sidephone.calendar.ui.screens.event.form.components.FormFieldTitle
import com.sidephone.calendar.ui.screens.event.form.components.FormHeader
import com.sidephone.calendar.ui.screens.event.form.components.FormPopupEditRecurringEvent
import com.sidephone.calendar.ui.screens.event.form.components.FormSwitchAllDay
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormCategory
import com.sidephone.calendar.ui.screens.event.form.components.more.FormFieldAddress
import com.sidephone.calendar.ui.screens.event.form.components.more.FormFieldDescription
import com.sidephone.calendar.ui.screens.event.form.components.more.FormSectionRepeat
import com.sidephone.calendar.ui.screens.event.form.components.reminder.FormRemindersList
import com.sidephone.calendar.ui.screens.event.form.components.FormPopupInvalidEvent
import com.sidephone.calendar.ui.screens.event.form.util.SaveValidationStatus
import com.sidephone.calendar.ui.screens.event.form.util.defaultTimes
import com.sidephone.calendar.ui.theme.Dimens
import java.time.LocalDateTime


@Composable
fun EventForm(
	modifier: Modifier,
	event: Event,
	recurringChild: Pair<Event, EventOccurrence>? = null,
	onChange: (Event) -> Unit,
	onSave: () -> Unit,
	onSaveOccurrence: (override: EventOverride) -> Unit,
	onCancel: () -> Unit,
) {
	var showMoreOptions by remember { mutableStateOf(false) }
	var showEditRecurring by remember { mutableStateOf(false) }
	var validationStatus: Triple<SaveValidationStatus, String, Int> by remember { mutableStateOf(Triple(SaveValidationStatus.OK, "", 0)) }

	var isAllDay by remember { mutableStateOf(event.startTime == null) }
	// true until the user sets a time: until then, switching "all day" off gives the default times
	var useDefaultTimes by remember { mutableStateOf(event.startTime == null) }
	val defaults = remember { defaultTimes(event.startDate, LocalDateTime.now()) }
	var startHour by remember { mutableIntStateOf(event.startTime?.hour ?: defaults.first.hour) }
	var startMinute by remember { mutableIntStateOf(event.startTime?.minute ?: defaults.first.minute) }
	var endHour by remember { mutableIntStateOf(event.endTime?.hour ?: defaults.second.hour) }
	var endMinute by remember { mutableIntStateOf(event.endTime?.minute ?: defaults.second.minute) }
	var endDateTooFarInFuture by remember { mutableStateOf(event.endDate.isAfter(event.startDate.plusDays(Settings.EVENT_DAYS_MAX))) }

	Column(
		modifier = modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState()),
		verticalArrangement = Arrangement.spacedBy(Dimens.FORM_INPUT_SPACING)
	) {

		FormHeader(event)
		FormFieldTitle(event, onChange)
		// sends the event up and keeps the times shown in the time fields in sync with it
		val onTimeChange: (Event) -> Unit = { updated ->
			onChange(updated)
			updated.startTime?.let { startHour = it.hour; startMinute = it.minute }
			updated.endTime?.let { endHour = it.hour; endMinute = it.minute }
		}

		FormSwitchAllDay(
			event, isAllDay, startHour, startMinute, endHour, endMinute, useDefaultTimes,
			onChange = { allDay, event ->
				isAllDay = allDay
				onTimeChange(event)
			},
		)

		if (!isAllDay) {
			val onUserTimeChange: (Event) -> Unit = { useDefaultTimes = false; onTimeChange(it) }
			FormFieldStartTime(event, startHour, startMinute, endHour, endMinute, onUserTimeChange)
			FormFieldEndTime(event, startHour, startMinute, endHour, endMinute, onUserTimeChange)
		}

		FormFieldEndDate(
			event, endDateTooFarInFuture,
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
			FormFieldDescription(event, onChange)
			FormFieldAddress(event, onChange)
			FormSectionRepeat(event) { onChange(it) }
		}

		// cancel / save
		Spacer(Modifier.height(Dimens.FORM_INPUT_SPACING))
		FormActionButtons(
			event = event,
			endDateTooFarInFuture = endDateTooFarInFuture,
			onCancel = onCancel,
			onSave = { if (recurringChild != null) showEditRecurring = true else onSave() },
			onValidate = { validationStatus = it }
		)

		// JakeType keyboard covers the bottom of the form, when a text field is focused, so add some
		// padding to avoid it.
		Box(modifier = Modifier
			.fillMaxWidth()
			.height(Dimens.JAKE_TYPE_PADDING))

		FormPopupInvalidEvent(validationStatus) { validationStatus = it }
		if (showEditRecurring && recurringChild != null) {
			FormPopupEditRecurringEvent(
				base = recurringChild.first,
				occurrence = recurringChild.second,
				draft = event,
				onSaveCurrent = onSaveOccurrence,
				onSaveAll = onSave,
				onDismiss = { showEditRecurring = false }
			)
		}
	}
}
