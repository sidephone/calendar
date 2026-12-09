package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sidephone.calendar.R
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormButtonSecondary

@Composable
fun FormButtonMoreOptions(showMoreOptions: Boolean, onClick: () -> Unit) {
	FormButtonSecondary(
		text = stringResource(R.string.event_form_show_more_options) + (if (showMoreOptions) " ▲" else " ▼"),
		onClick = onClick
	)
}
