package com.sidephone.calendar.ui.screens.event.form.components.basic


import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import com.sidephone.calendar.ui.components.core.DropDown
import com.sidephone.calendar.ui.components.core.DropDownEntry
import com.sidephone.calendar.ui.theme.Dimens


@Composable
internal fun <T : DropDownEntry> FormDropDown(
	modifier: Modifier = Modifier,
	entries: List<T>,
	current: T,
	focusRequester: FocusRequester,
	onPrev: () -> Unit = {},
	onNext: () -> Unit = {},
	onSelect: (T) -> Unit,
) {
	DropDown(
		modifier = modifier,
		current = current,
		entries = entries,
		textColor = MaterialTheme.colorScheme.onSurface,
		backgroundColor = MaterialTheme.colorScheme.surface,
		borderColor = MaterialTheme.colorScheme.outline,
		highlightedBorderColor = MaterialTheme.colorScheme.secondary,
		labelSpacing = Dimens.FORM_INPUT_SPACING,
		borderRadius = Dimens.FORM_INPUT_BORDER_RADIUS,
		focusRequester = focusRequester,
		onPrev = onPrev,
		onNext = onNext,
		onSelect = onSelect
	)
}
