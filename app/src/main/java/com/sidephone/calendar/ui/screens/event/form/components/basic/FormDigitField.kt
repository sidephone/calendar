package com.sidephone.calendar.ui.screens.event.form.components.basic

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.FocusRequester
import com.sidephone.calendar.ui.components.timeField.DigitField
import com.sidephone.calendar.ui.theme.Dimens

@Composable
fun FormDigitField(
	number: Int,
	max: Int,
	maxFirstDigit: Int = 9,
	leadingZero: Boolean = true,
	maxDigits: Int = 2,
	min: Int = 0,
	focusRequester: FocusRequester,
	onCommit: (Int) -> Unit,
	onPrev: (() -> Unit)?,
	onNext: (() -> Unit)?,
	onConfirm: () -> Unit,
	onFilled: (() -> Unit)? = onNext,
) {
	DigitField(
		number = number,
		max = max,
		maxFirstDigit = maxFirstDigit,
		leadingZero = leadingZero,
		maxDigits = maxDigits,
		min = min,
		focusRequester = focusRequester,
		textColor = MaterialTheme.colorScheme.onSurface,
		inputBackgroundColor = MaterialTheme.colorScheme.surface,
		borderColor = MaterialTheme.colorScheme.outline,
		selectedBorderColor = MaterialTheme.colorScheme.secondary,
		borderRadius = Dimens.FORM_INPUT_BORDER_RADIUS,
		width = Dimens.FORM_TIME_FIELD_WIDTH,
		height = Dimens.FORM_TIME_FIELD_HEIGHT,
		onCommit = onCommit,
		onPrev = onPrev,
		onNext = onNext,
		onConfirm = onConfirm,
		onFilled = onFilled,
	)
}
