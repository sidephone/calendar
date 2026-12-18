package com.sidephone.calendar.ui.screens.event.form.components.basic

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import com.sidephone.calendar.ui.components.core.Chip
import com.sidephone.calendar.ui.theme.Dimens

@Composable
fun FormDayChip(
	modifier: Modifier,
	label: String,
	description: String,
	selected: Boolean,
	focusRequester: FocusRequester,
	onPrev: (() -> Unit)? = null,
	onNext: (() -> Unit)? = null,
	onToggle: (Boolean) -> Unit,
) {
	val colors = MaterialTheme.colorScheme

	Chip(modifier = modifier,
		label = label,
		description = description,
		selected = selected,
		focusRequester = focusRequester,
		textColor = colors.onSurface,
		textColorSelected = colors.onPrimary,
		background = colors.surface,
		backgroundSelected = colors.primary,
		borderColor = colors.outline,
		borderRadius = Dimens.FORM_INPUT_BORDER_RADIUS,
		onPrev = onPrev,
		onNext = onNext,
		onToggle = onToggle
	)
}
