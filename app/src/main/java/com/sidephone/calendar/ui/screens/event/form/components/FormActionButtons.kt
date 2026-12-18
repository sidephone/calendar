package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormButtonPrimary
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormButtonSecondary
import com.sidephone.calendar.ui.screens.event.form.util.SaveValidationStatus
import com.sidephone.calendar.ui.screens.event.form.util.canSave
import com.sidephone.calendar.ui.screens.event.form.util.validateEvent
import com.sidephone.calendar.ui.theme.Dimens


@Composable
fun FormActionButtons(
	event: Event,
	endDateTooFarInFuture: Boolean,
	onCancel: () -> Unit,
	onSave: () -> Unit,
	onValidate: (Triple<SaveValidationStatus, String, Int>) -> Unit,
) {
	Row(
			Modifier.padding(vertical = Dimens.FORM_INPUT_SPACING),
			horizontalArrangement = Arrangement.spacedBy(Dimens.FORM_INPUT_SPACING)
	) {
		FormButtonSecondary(
			modifier = Modifier.weight(1f),
			textResId = R.string.event_form_cancel,
			onClick = onCancel
		)

		FormButtonPrimary(
			modifier = Modifier.weight(1f),
			enabled = canSave(event, endDateTooFarInFuture),
			textResId = R.string.event_form_save,
			onClick = {
				val result = validateEvent(event)
				onValidate(result)
				if (canSave(event, endDateTooFarInFuture) && result.first == SaveValidationStatus.OK) {
					onSave()
				}
			}
		)
	}
}
