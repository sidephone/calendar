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
import androidx.compose.ui.graphics.Color
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.theme.Dimens

@Composable
fun FormRepeatEnd(modifier: Modifier = Modifier, textColor: Color, event: Event, onChange: (Event) -> Unit) {

	var endType by remember { mutableStateOf(RepeatEndUnit.NEVER) }

	Row(
		modifier = modifier
			.fillMaxWidth()
			.padding(horizontal = Dimens.FORM_INPUT_SPACING)
	) {
		FormDropDownRepeatEnd(
			modifier = modifier,
			textColor = textColor,
			endType = endType,
			onChange = { newEndType ->
				endType = newEndType

				if (endType == RepeatEndUnit.NEVER) {
					onChange(event.copy(untilDate = null, maxOccurrences = null))
				}
			}
		)

		if (endType == RepeatEndUnit.ON_DATE) {
			FormFieldRepeatEndDate()
		} else if (endType == RepeatEndUnit.AFTER_N) {
			FormFieldRepeatEndTimes()
		}
	}
}
