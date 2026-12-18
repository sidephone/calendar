package com.sidephone.calendar.ui.screens.event.form.components.basic

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sidephone.calendar.ui.components.core.popup.PopupButton

@Composable
fun FormButtonSecondary(
	modifier: Modifier = Modifier,
	textResId: Int = 0,
	text: String = "",
	onClick: () -> Unit,
) {
	PopupButton(
		modifier = modifier,
		textResId = textResId,
		text = text,
		textColor = MaterialTheme.colorScheme.onTertiary,
		backgroundColor = MaterialTheme.colorScheme.tertiary,
		selectedTextColor = MaterialTheme.colorScheme.tertiary,
		selectedBackground = MaterialTheme.colorScheme.onTertiary,
		onClick = onClick
	)
}
