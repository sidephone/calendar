package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormDateField
import com.sidephone.calendar.ui.screens.event.form.util.applyEndDate
import com.sidephone.calendar.ui.theme.Dimens

@Composable
fun FormFieldEndDate(event: Event, endDateTooFarInFuture: Boolean, onChange: (Event, Boolean) -> Unit) {
	FormDateField(
		titleResId = R.string.event_form_end_date,
		day = event.endDate.dayOfMonth,
		month = event.endDate.monthValue,
		year = event.endDate.year,
		onDateChange = { day, month, year ->
			val (updated, tooFarInFuture) = applyEndDate(event, day, month, year)
			onChange(updated, tooFarInFuture)
		},
	)

	// end date error
	if (endDateTooFarInFuture) {
		Text(
			modifier = Modifier
				.padding(horizontal = Dimens.FORM_INPUT_SPACING)
				.fillMaxWidth(),
			style = MaterialTheme.typography.bodyLarge,
			color = MaterialTheme.colorScheme.error,
			text = stringResource(R.string.event_form_error_end_date_too_far_in_future)
		)
	}
}
