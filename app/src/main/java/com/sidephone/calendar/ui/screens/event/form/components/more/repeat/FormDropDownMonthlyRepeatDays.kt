package com.sidephone.calendar.ui.screens.event.form.components.more.repeat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.theme.Dimens

@Composable
fun FormDropDownMonthlyRepeatDays(
	modifier: Modifier = Modifier,
	textColor: Color,
	event: Event,
	onChange: (Event) -> Unit
) {

	val focus = remember { FocusRequester() }
	val unit = MonthlyRepeatUnit.monthWeekFor(event.startDate, event.monthWeek)

	Row(
		modifier = modifier
			.fillMaxWidth()
			.padding(horizontal = Dimens.FORM_INPUT_SPACING),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.End
	) {

		// @todo: must display correct labels based on the current date
//		DropDown(
//			modifier = modifier.fillMaxWidth(fraction = 0.5f),
//			current = unit,
//			entries = MonthlyRepeatUnit.,
//			textColor = MaterialTheme.colorScheme.onSurface,
//			backgroundColor = MaterialTheme.colorScheme.surface,
//			borderColor = MaterialTheme.colorScheme.outline,
//			highlightedBorderColor = MaterialTheme.colorScheme.primary,
//			labelSpacing = Dimens.FORM_INPUT_SPACING,
//			focusRequester = focus,
//			onPrev = { },
//			onNext = { },
//			onSelect = { unit ->
//				// @todo: convert 0 -> 0, 1 -> -1, 1-4, depending on the week of the month
//				// 0 = same day of month; 1..4 = nth weekday; -1 = last weekday
//
//			}
//		)
	}
}
