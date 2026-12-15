package com.sidephone.calendar.ui.screens.event.form.components.more.repeat.end

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.sidephone.calendar.R
import com.sidephone.calendar.ui.components.DropDown
import com.sidephone.calendar.ui.theme.Dimens

@Composable
internal fun FormDropDownRepeatEnd(
	modifier: Modifier = Modifier,
	textColor: Color,
	endType: RepeatEndUnit,
	onChange: (RepeatEndUnit) -> Unit
) {
	val focus = remember { FocusRequester() }

	Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
		Text(
			style = MaterialTheme.typography.titleMedium,
			text = stringResource(R.string.repeat_end_title),
			color = textColor
		)

		DropDown(
			modifier = Modifier.padding(horizontal = Dimens.FORM_INPUT_SPACING),
			current = endType,
			entries = RepeatEndUnit.entries,
			textColor = MaterialTheme.colorScheme.onSurface,
			backgroundColor = MaterialTheme.colorScheme.surface,
			borderColor = MaterialTheme.colorScheme.outline,
			highlightedBorderColor = MaterialTheme.colorScheme.primary,
			labelSpacing = Dimens.FORM_INPUT_SPACING,
			focusRequester = focus,
			onPrev = { },
			onNext = { },
			onSelect = onChange
		)

	}
}
