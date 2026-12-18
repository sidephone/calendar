package com.sidephone.calendar.ui.screens.event.form.components.reminder

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import com.sidephone.calendar.R
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormDigitField
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormIconButton
import com.sidephone.calendar.ui.screens.event.form.util.reminderAmount
import com.sidephone.calendar.ui.screens.event.form.util.reminderMaxAmount
import com.sidephone.calendar.ui.screens.event.form.util.reminderMinutes
import com.sidephone.calendar.ui.screens.event.form.util.reminderMinutesForUnit
import com.sidephone.calendar.ui.theme.Dimens

/**
 * Edits one reminder as "[amount] [unit] before". [minutes] is the stored value (>= 0).
 *
 * D-pad order: amount  <->  unit selector. OK on the amount jumps to the selector, OK on the
 * selector opens the menu, Left on the selector goes back to the amount. When "at event" is chosen,
 * the amount field is removed and the value is 0.
 */
@Composable
fun FormReminderField(
	modifier: Modifier = Modifier,
	minutes: Int,
	onTimeChange: (minutes: Int) -> Unit,
	onDeleteEntry: () -> Unit,
) {
	val inputFocus = remember { FocusRequester() }
	val unitFocus = remember { FocusRequester() }
	val deleteFocus = remember { FocusRequester() }

	// The unit is UI state: it is kept while the user types, and derived again from the minutes once
	// the field commits its value, so typing "60" only becomes "1 hour" after the user moves on.
	var unit by remember(minutes) { mutableStateOf(ReminderUnit.from(minutes)) }

	val amount = reminderAmount(minutes, unit)

	fun commit(value: Int) {
		if (value == 0) unit = ReminderUnit.AT_EVENT
		onTimeChange(value)
	}

	Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
		// Amount (hidden for "at event")
		if (unit != ReminderUnit.AT_EVENT) {
			// key(unit): reset the field's internal state when the unit (and so its max) changes
			key(unit) {
				FormDigitField(
					number = amount,
					max = reminderMaxAmount(unit),
					leadingZero = false,
					focusRequester = inputFocus,
					onCommit = { commit(reminderMinutes(it, unit)) },
					onPrev = null,
					onNext = { unitFocus.requestFocus() },
					onConfirm = { unitFocus.requestFocus() },
				)
			}
			Spacer(Modifier.width(Dimens.FORM_INPUT_SPACING))
		}

		// Unit dropdown
		ReminderUnitSelector(
			unit = unit,
			focusRequester = unitFocus,
			onPrev = { if (unit != ReminderUnit.AT_EVENT) inputFocus.requestFocus() },
			onNext = { deleteFocus.requestFocus() },
			onSelect = { new ->
				val value = reminderMinutesForUnit(minutes, unit, new)
				unit = new
				commit(value)
			},
		)

		FormIconButton(
			focusRequester = deleteFocus,
			imageIconResId = R.drawable.ic_delete,
			accessibilityTitleResId = R.string.reminder_delete,
			onPrev = { unitFocus.requestFocus() },
			onClick = { onDeleteEntry() }
		)
	}
}
