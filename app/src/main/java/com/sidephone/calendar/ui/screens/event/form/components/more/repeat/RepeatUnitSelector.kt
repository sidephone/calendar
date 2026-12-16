package com.sidephone.calendar.ui.screens.event.form.components.more.repeat

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormDropDown


@Composable
internal fun RepeatUnitSelector(
	modifier: Modifier = Modifier,
	unit: RepeatUnit,
	focusRequester: FocusRequester,
	onPrev: () -> Unit,
	onNext: () -> Unit,
	onSelect: (RepeatUnit) -> Unit,
) {
	FormDropDown(
		modifier = modifier,
		current = unit,
		entries = if (unit == RepeatUnit.NONE) RepeatUnitNoSelection.entries else RepeatUnit.entries,
		focusRequester = focusRequester,
		onPrev = onPrev,
		onNext = onNext,
		onSelect = { unit ->
			if (unit is RepeatUnit) onSelect(unit)
			else if (unit is RepeatUnitNoSelection) onSelect(RepeatUnit.from(unit.frequency))
		}
	)
}
