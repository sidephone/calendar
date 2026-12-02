package com.sidephone.calendar.ui.screens.calendar.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun CellYear(
	modifier: Modifier,
	onClick: () -> Unit,
	textColor: Color,
	highlightBackground: Color,
	highlightTextColor: Color,
	isHighlighted: Boolean,
	month: Int,
	eventCount: Int,
	eventColor: Color
) {
	Box(
		contentAlignment = Alignment.Center,
		modifier =
			if (isHighlighted) modifier
				.background(highlightBackground)
				.focusProperties { canFocus = false }
				.clickable { onClick() }
			else modifier
				.focusProperties { canFocus = false }
				.clickable { onClick() }
	) {
		Column(horizontalAlignment = Alignment.CenterHorizontally) {
			// month
			Text(
				color = if (isHighlighted) highlightTextColor else textColor,
				text = LocalDate
					.of(2000, month, 1)
					.format(DateTimeFormatter.ofPattern("MMM"))
			)

			// event markers
			EventMarkers(
				isHighlighted = isHighlighted,
				isToday = false,
				eventCount = eventCount,
				highlightTextColor = highlightTextColor,
				todayTextColor = Color.Transparent,
				eventColor = eventColor
			)
		}
	}
}

