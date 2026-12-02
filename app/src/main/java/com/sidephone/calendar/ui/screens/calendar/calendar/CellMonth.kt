package com.sidephone.calendar.ui.screens.calendar.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign


@Composable
fun CellMonth(
	modifier: Modifier,
	onClick: () -> Unit,
	textColor: Color,
	highlightBackground: Color,
	highlightTextColor: Color,
	todayBackground: Color,
	todayTextColor: Color,
	inactiveTextColor: Color,
	isHighlighted: Boolean,
	day: Int,
	isToday: Boolean = false,
	eventCount: Int,
	eventColor: Color,
) {
	val clickable = modifier
		.focusProperties { canFocus = false }
		.clickable { onClick() }

	Column(
		modifier =
			if (isHighlighted) clickable.background(highlightBackground)
			else if (isToday) clickable.background(todayBackground)
			else clickable
	) {
		// day number
		Text(
			modifier = Modifier.fillMaxWidth(),
			textAlign = TextAlign.Center,
			fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
			color =
				if (isHighlighted) highlightTextColor
				else if (isToday) todayTextColor
				else if (day < 0) inactiveTextColor
				else textColor,
			text =
				if (day < 0) (-day).toString()
				else day.toString()
		)

		// event markers
		EventMarkers(
			isHighlighted = isHighlighted,
			isToday = isToday,
			eventCount = eventCount,
			highlightTextColor = highlightTextColor,
			todayTextColor = todayTextColor,
			eventColor = eventColor
		)
	}
}
