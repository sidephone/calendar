package com.sidephone.calendar.ui.screens.event.form.components.more.repeat

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import com.sidephone.calendar.ui.components.DropDown
import com.sidephone.calendar.ui.theme.Dimens


@Composable
internal fun RepeatUnitSelector(
	modifier: Modifier = Modifier,
	unit: RepeatUnit,
	focusRequester: FocusRequester,
	onPrev: () -> Unit,
	onNext: () -> Unit,
	onSelect: (RepeatUnit) -> Unit,
) {
	DropDown(
		modifier = modifier,
		current = unit,
		entries = if (unit == RepeatUnit.NONE) RepeatUnitNoSelection.entries else RepeatUnit.entries,
		textColor = MaterialTheme.colorScheme.onSurface,
		backgroundColor = MaterialTheme.colorScheme.surface,
		borderColor = MaterialTheme.colorScheme.outline,
		highlightedBorderColor = MaterialTheme.colorScheme.primary,
		labelSpacing = Dimens.FORM_INPUT_SPACING,
		focusRequester = focusRequester,
		onPrev = onPrev,
		onNext = onNext,
		onSelect = { unit ->
			if (unit is RepeatUnit) onSelect(unit)
			else if (unit is RepeatUnitNoSelection) onSelect(RepeatUnit.from(unit.frequency))
		}
	)
}
