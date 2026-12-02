package com.sidephone.calendar.ui.screens.calendar.calendar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.sidephone.calendar.ui.theme.Dimens


@Composable
internal fun EventMarkers(isHighlighted: Boolean, isToday: Boolean, eventCount: Int, highlightTextColor: Color, todayTextColor: Color, eventColor: Color) {
	if (eventCount <= 0) return

	val eventBoxes = minOf(eventCount, Dimens.EVENT_MARKERS_MAX_SLOTS)
	val eventOverflow = eventCount > Dimens.EVENT_MARKERS_MAX_SLOTS

	Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(Dimens.EVENT_MARKER_SPACING, Alignment.CenterHorizontally),
			verticalAlignment = Alignment.CenterVertically
		) {
			val color =
				if (isHighlighted) highlightTextColor
				else if (isToday) todayTextColor
				else eventColor

			repeat(eventBoxes) { i ->
				if (eventOverflow && i == eventBoxes - 1) PlusMarker(Modifier.size(Dimens.EVENT_MARKER_SIZE), color)
				else Box(Modifier.size(Dimens.EVENT_MARKER_SIZE).background(color))
			}
		}
}


@Composable
internal fun PlusMarker(modifier: Modifier, color: Color) {
	Canvas(modifier) {
		val t = size.width / 3f
		drawRect(color, topLeft = Offset(0f, t), size = Size(size.width, t))   // horizontal bar
		drawRect(color, topLeft = Offset(t, 0f), size = Size(t, size.height))  // vertical bar
	}
}
