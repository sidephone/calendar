package com.sidephone.calendar.ui.screens.event.form.components.more.repeat

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event

@Composable
fun FormMultiselectWeeklyRepeatDays(
	modifier: Modifier = Modifier,
	textColor: Color,
	event: Event,
	onChange: (Event) -> Unit
) {
	Column(
		modifier = modifier.fillMaxWidth(),
	) {
		Text(
			style = MaterialTheme.typography.titleMedium,
			text = stringResource(R.string.repeat_weekly_on_days_of_week),
			color = textColor
		)

		Row(
			modifier = modifier.fillMaxWidth(),
			verticalAlignment = Alignment.CenterVertically
		) {
			// TODO:
			//  - Compose Chips: [M] [T] [W] [T] [F] [S] [S], localized
			//  - First day of the week, depending on the locale
			//  - Store in event.weekdays, bit 0 = Mon ... bit 6 = Sun
		}
	}
}
