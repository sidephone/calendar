package com.sidephone.calendar.ui.screens.event.form.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.calendar.util.toLocaleFormat
import com.sidephone.calendar.ui.theme.Dimens


@Composable
fun FormHeader(event: Event) {
	Row(
		modifier = Modifier.padding(vertical = Dimens.FORM_INPUT_SPACING).fillMaxWidth(),
		horizontalArrangement = Arrangement.spacedBy(Dimens.FORM_INPUT_SPACING),
		verticalAlignment = Alignment.CenterVertically
	) {
		Text(
			style = MaterialTheme.typography.titleLarge,
			text = stringResource(
				if (event.id == 0L) R.string.event_form_title_add else R.string.event_form_title_edit,
			)
		)

		Text(
			style = MaterialTheme.typography.titleMedium,
			text = "(${event.startDate.toLocaleFormat()})"
		)
	}
}
