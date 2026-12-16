package com.sidephone.calendar.ui.screens.event.form.components.more.repeat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sidephone.calendar.R
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.basic.FormDayChip
import com.sidephone.calendar.ui.theme.Dimens
import java.time.format.TextStyle
import java.time.temporal.WeekFields


@Composable
fun FormMultiselectWeeklyRepeatDays(
	modifier: Modifier = Modifier,
	textColor: Color,
	event: Event,
	onChange: (Event) -> Unit
) {
	val locale = LocalConfiguration.current.locales[0]

	// (day, narrow label, full name for accessibility), in the locale's week order
	val days = remember(locale) {
		val first = WeekFields.of(locale).firstDayOfWeek
		(0L..6L).map { first.plus(it) }.map {
			Triple(
				it,
				it.getDisplayName(TextStyle.NARROW_STANDALONE, locale),
				it.getDisplayName(TextStyle.FULL_STANDALONE, locale)
			)
		}
	}

	Column(
		modifier = modifier
			.fillMaxWidth()
			.padding(
				top = 0.dp,
				bottom = Dimens.FORM_INPUT_SPACING,
				start = Dimens.FORM_INPUT_SPACING,
				end = Dimens.FORM_INPUT_SPACING,
			),
		verticalArrangement = Arrangement.spacedBy(Dimens.FORM_INPUT_SPACING / 2),
	) {
		Text(
			style = MaterialTheme.typography.titleMedium,
			text = stringResource(R.string.repeat_weekly_on_days_of_week),
			color = textColor
		)

		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(Dimens.FORM_INPUT_SPACING / 2),
			verticalAlignment = Alignment.CenterVertically
		) {
			for ((day, label, description) in days) {
				FormDayChip(
					modifier = Modifier.weight(1f),
					label = label,
					description = description,
					selected = event.weeklyRepeatDaySelected(day),
					textColor = textColor,
					onToggle = {
						val (newMask, first, endDate) = event.toggleWeeklyRepeatDay(day, it)
						onChange(event.copy(
							weekdays = newMask,
							startDate = first,
							endDate = endDate,
							monthWeek = MonthlyRepeatUnit.monthWeekFor(first, event.monthWeek)
						))
					},
				)
			}
		}
	}
}
