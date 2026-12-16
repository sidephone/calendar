package com.sidephone.calendar.ui.screens.event.form.components.more.repeat.end

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import com.sidephone.calendar.R
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormDropDown
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormLabel
import com.sidephone.calendar.ui.theme.Dimens

@Composable
internal fun FormDropDownRepeatEnd(
	modifier: Modifier = Modifier,
	endType: RepeatEndUnit,
	onChange: (RepeatEndUnit) -> Unit
) {
	val focus = remember { FocusRequester() }

	Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
		FormLabel(strResId = R.string.repeat_end_title)

		FormDropDown(
			modifier = Modifier.padding(horizontal = Dimens.FORM_INPUT_SPACING),
			current = endType,
			entries = RepeatEndUnit.entries,
			focusRequester = focus,
			onSelect = onChange
		)
	}
}
