package com.sidephone.calendar.ui.screens.event.form.components.more.repeat.end

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import com.sidephone.calendar.R
import com.sidephone.calendar.Settings
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormDigitField
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormLabel
import com.sidephone.calendar.ui.screens.event.form.util.applyRepeatCount
import com.sidephone.calendar.ui.theme.Dimens

@Composable
fun FormFieldRepeatEndTimes(event: Event, focusRequester: FocusRequester, onPrev: () -> Unit, onChange: (Event) -> Unit) {
	FormDigitField(
		number = event.maxOccurrences?: 1,
		max = Settings.REPEAT_MAX,
		maxFirstDigit = 9,
		leadingZero = false,
		min = 1,
		focusRequester = focusRequester,
		onPrev = onPrev,
		onCommit = { onChange(applyRepeatCount(event, it)) },
		onConfirm = { },
	)

	FormLabel(
		modifier = Modifier.padding(horizontal = Dimens.FORM_INPUT_SPACING),
		strResId = R.string.repeat_end_count_times
	)
}
