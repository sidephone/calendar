package com.sidephone.calendar.ui.screens.event.form.components.basic

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import com.sidephone.calendar.ui.components.core.timeField.DateField
import com.sidephone.calendar.ui.theme.Dimens

@Composable
fun FormDateField(
	titleResId: Int,
	day: Int,
	month: Int,
	year: Int,
	focusRequester: FocusRequester? = null,
	onDateChange: (day: Int, month: Int, year: Int) -> Unit,
	onDone: () -> Unit = {},
	onPrev: (() -> Unit)? = null,
	onNext: (() -> Unit)? = null,
) {
	DateField(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = Dimens.FORM_INPUT_SPACING),
		titleResId = titleResId,
		day = day,
		month = month,
		year = year,
		labelTextColor = MaterialTheme.colorScheme.onBackground,
		inputTextColor = MaterialTheme.colorScheme.onSurface,
		inputBackgroundColor = MaterialTheme.colorScheme.surface,
		borderColor = MaterialTheme.colorScheme.outline,
		selectedBorderColor = MaterialTheme.colorScheme.secondary,
		borderRadius = Dimens.FORM_INPUT_BORDER_RADIUS,
		inputSpacing = Dimens.FORM_INPUT_SPACING,
		inputWidth = Dimens.FORM_TIME_FIELD_WIDTH,
		externalFocusRequester = focusRequester,
		onDateChange = onDateChange,
		onPrev = onPrev,
		onNext = onNext,
		onDone = onDone
	)
}
