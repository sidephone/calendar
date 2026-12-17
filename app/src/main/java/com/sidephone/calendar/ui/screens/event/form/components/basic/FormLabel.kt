package com.sidephone.calendar.ui.screens.event.form.components.basic

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

@Composable
fun FormLabel(
	modifier: Modifier = Modifier,
	@StringRes strResId: Int,
) {
	Text(
		modifier = modifier,
		style = MaterialTheme.typography.titleMedium,
		text = stringResource(strResId),
		color = MaterialTheme.colorScheme.onBackground
	)
}
