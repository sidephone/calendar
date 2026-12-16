package com.sidephone.calendar.ui.screens.event.form.components.more.repeat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.components.DropDown
import com.sidephone.calendar.ui.theme.Dimens

@Composable
fun FormDropDownMonthlyRepeatDays(
	modifier: Modifier = Modifier,
	textColor: Color,
	event: Event,
	onChange: (Event) -> Unit
) {
	val focus = remember { FocusRequester() }
	val locale = LocalConfiguration.current.locales[0]

	val options = remember(event.startDate, locale) {
		MonthlyRepeatUnit.forDate(event.startDate, locale)
	}

	// Safety net: if startDate changed and the stored monthWeek no longer matches it (e.g. "third
	// Friday" but the date is now the 1st), repair the draft. The date handler of the form should
	// call MonthlyRepeatUnit.monthWeekFor(...) itself; then this never fires. No loop is possible:
	// after the repair, both values are equal.
	val monthWeek = MonthlyRepeatUnit.monthWeekFor(event.startDate, event.monthWeek)
	LaunchedEffect(monthWeek, event.monthWeek) {
		if (monthWeek != event.monthWeek) onChange(event.copy(monthWeek = monthWeek))
	}

	// monthWeekFor only returns values that forDate offers, so this always finds an option
	val current = options.first { it.monthWeek == monthWeek }

	Row(
		modifier = modifier
			.fillMaxWidth()
			.padding(horizontal = Dimens.FORM_INPUT_SPACING),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.End
	) {
		DropDown(
			current = current,
			entries = options,
			textColor = textColor,
			backgroundColor = MaterialTheme.colorScheme.surface,
			borderColor = MaterialTheme.colorScheme.outline,
			highlightedBorderColor = MaterialTheme.colorScheme.primary,
			labelSpacing = Dimens.FORM_INPUT_SPACING,
			focusRequester = focus,
			onPrev = { },
			onNext = { },
			onSelect = { option -> onChange(event.copy(monthWeek = option.monthWeek)) }
		)
	}
}
