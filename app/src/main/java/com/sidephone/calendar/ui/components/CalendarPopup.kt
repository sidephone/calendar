package com.sidephone.calendar.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.sidephone.calendar.ui.components.core.popup.Popup


@Composable
fun CalendarPopup(
	titleResId: Int,
	bodyResId: Int = 0,
	body: String = "",
	confirmButtonResId: Int = 0,
	extraButtonResId: Int = 0,
	cancelButtonResId: Int = android.R.string.cancel,
	onConfirm: (() -> Unit)? = null,
	onExtra: (() -> Unit)? = null,
	onDismiss: () -> Unit
) {
	Popup(
		titleResId = titleResId,
		bodyResId = bodyResId,
		body = body,
		confirmButtonResId = confirmButtonResId,
		extraButtonResId = extraButtonResId,
		cancelButtonResId = cancelButtonResId,
		titleColor = MaterialTheme.colorScheme.onSurface,
		bodyColor = MaterialTheme.colorScheme.onSecondaryContainer,
		backgroundColor = MaterialTheme.colorScheme.surface,
		buttonTextColor = MaterialTheme.colorScheme.onSurface,
		buttonSelectedTextColor = MaterialTheme.colorScheme.onPrimary,
		buttonSelectedBackground = MaterialTheme.colorScheme.primary,
		onConfirm = onConfirm,
		onExtra = onExtra,
		onDismiss = onDismiss
	)
}
