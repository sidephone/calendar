package com.sidephone.calendar.ui.screens.event.form.components.basic

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sidephone.calendar.ui.components.core.popup.PopupButton
import com.sidephone.calendar.ui.theme.DISABLED_ALPHA

@Composable
fun FormButtonPrimary(
	modifier: Modifier = Modifier,
	textResId: Int = 0,
	text: String = "",
	enabled: Boolean = true,
	onClick: () -> Unit,
) {
	PopupButton(
		modifier = modifier,
		textResId = textResId,
		text = text,
		enabled = enabled,
		disabledAlpha = DISABLED_ALPHA,
		textColor = MaterialTheme.colorScheme.onPrimaryContainer,
		backgroundColor = MaterialTheme.colorScheme.primaryContainer,
		selectedTextColor = MaterialTheme.colorScheme.onPrimary,
		selectedBackground = MaterialTheme.colorScheme.primary,
		onClick = onClick
	)
}
