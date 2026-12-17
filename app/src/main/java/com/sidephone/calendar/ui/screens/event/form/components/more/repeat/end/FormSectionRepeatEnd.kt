package com.sidephone.calendar.ui.screens.event.form.components.more.repeat.end

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.theme.Dimens

@Composable
fun FormRepeatEnd(modifier: Modifier = Modifier, event: Event, onChange: (Event) -> Unit) {
	var endType by remember { mutableStateOf(RepeatEndUnit.from(event)) }

	val dropdownFocus = remember { FocusRequester() }
	val dateFocus = remember { FocusRequester() }
	val timesFocus = remember { FocusRequester() }

	Row(
		modifier = modifier
			.fillMaxWidth()
			.padding(horizontal = Dimens.FORM_INPUT_SPACING)
	) {
		FormDropDownRepeatEnd(
			modifier = modifier,
			endType = endType,
			focusRequester = dropdownFocus,
			onNext = {
				if (endType == RepeatEndUnit.ON_DATE) {
					dateFocus.requestFocus()
				} else if (endType == RepeatEndUnit.AFTER_N) {
					timesFocus.requestFocus()
				}
			},
			onChange = { newEndType ->
				endType = newEndType
				onChange(
					when (newEndType) {
						RepeatEndUnit.NEVER -> event.copy(untilDate = null, maxOccurrences = null)
						RepeatEndUnit.ON_DATE -> event.copy(untilDate = event.untilDate ?: event.endDate, maxOccurrences = null)
						RepeatEndUnit.AFTER_N -> event.copy(untilDate = null, maxOccurrences = event.maxOccurrences ?: 1)
					}
				)
			}
		)

		if (endType == RepeatEndUnit.ON_DATE) {
			FormFieldRepeatEndDate(event = event, focusRequester = dateFocus, onPrev = { dropdownFocus.requestFocus() }, onChange = onChange)
		} else if (endType == RepeatEndUnit.AFTER_N) {
			FormFieldRepeatEndTimes(event = event, focusRequester = timesFocus, onPrev = { dropdownFocus.requestFocus() }, onChange = onChange)
		}
	}
}
