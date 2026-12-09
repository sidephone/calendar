package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.sidephone.calendar.R
import com.sidephone.calendar.Settings
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormDateField
import com.sidephone.calendar.ui.theme.Dimens
import java.time.DateTimeException
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun FormFieldEndDate(event: Event, endDateTooFarInFuture: Boolean, errorColor: Color, onChange: (Event, Boolean) -> Unit) {
	FormDateField(
		titleResId = R.string.event_form_end_date,
		day = event.endDate.dayOfMonth,
		month = event.endDate.monthValue,
		year = event.endDate.year,
		onDateChange = { day, month, year ->
			val start =
				LocalDate.of(event.startDate.year, event.startDate.monthValue, event.startDate.dayOfMonth)
			val maxEnd = start.plus(Settings.EVENT_DAYS_MAX, ChronoUnit.DAYS)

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

			if (event.startTime != null && event.endTime != null && event.endTime.isBefore(event.startTime) && !end.isAfter(
					start
				)
			) {
				end = start.plus(1, ChronoUnit.DAYS)
			}

			onChange(
				event.copy(endDate = LocalDate.of(end.year, end.monthValue, end.dayOfMonth)),
				end.isAfter(maxEnd)
			)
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
}
