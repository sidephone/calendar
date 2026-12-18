package com.sidephone.calendar.ui.screens.event.form.components.basic

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import com.sidephone.calendar.ui.components.core.IconButton
import com.sidephone.calendar.ui.components.core.keypadClickable


@Composable
fun FormIconButton(
	imageIconResId: Int,
	accessibilityTitleResId: Int,
	focusRequester: FocusRequester,
	onPrev: (() -> Unit)? = null,
	onClick: () -> Unit,
) {
	IconButton(
		modifier = Modifier.keypadClickable(onClick = onClick),
		focusRequester = focusRequester,
		imageIconResId = imageIconResId,
		accessibilityTitle = stringResource(accessibilityTitleResId),
		color = MaterialTheme.colorScheme.onTertiary,
		highlightColor = MaterialTheme.colorScheme.onTertiary,
		highlightBackground = MaterialTheme.colorScheme.tertiary,
		onPrev = onPrev,
		onClick = onClick
	)
}
