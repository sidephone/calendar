package com.sidephone.calendar.ui.screens.calendar.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sidephone.calendar.R
import com.sidephone.calendar.core.events.EventOccurrence
import com.sidephone.calendar.ui.screens.calendar.util.toLocaleFormat
import com.sidephone.calendar.ui.screens.event.form.components.reminder.ReminderUnit
import com.sidephone.calendar.ui.theme.Dimens

@Composable
fun CellEvent(
	modifier: Modifier,
	event: EventOccurrence? = null,
	altText: String? = null,
	textColor: Color,
	onClick: () -> Unit,
	onLongClick: (() -> Unit)? = null,
	backgroundColor: Color,
	metaTextColor: Color
) {
	val context = LocalContext.current

	// title
	val altTitle = if (altText.isNullOrBlank()) "" else altText
	val title = event?.title?.ifBlank { stringResource(R.string.event_no_title) } ?: altTitle

	val heading: String = if (event == null) {
		if (altText.isNullOrBlank()) "" else altText
	} else {
		title
	}

	// start time
	val startTime = if (event == null) {
		""
	} else if (event.startTime == null) {
		stringResource(R.string.event_all_day)
	} else if (event.isMultiDay) {
		"${event.startDate.toLocaleFormat()} ${event.startTime.toLocaleFormat(context)}"
	} else if (event.endTime != null) {
		// If the event ends in the same day, we display the start and the end on the same line.
		// But if it spans across multiple days, we split it and display the end time and date below.
		"${event.startTime.toLocaleFormat(context)} - ${event.endTime.toLocaleFormat(context)}"
	} else {
		event.startTime.toLocaleFormat(context)
	}

	// end time (separate line), only displayed when the event ends on a different day, for readability
	val endTime = if (event?.endTime != null && event.isMultiDay && event.startTime != null) { // startTime == null is "all day"
		"${event.endDate.toLocaleFormat()} ${event.endTime.toLocaleFormat(context)}"
	} else {
		""
	}

	// other properties
	val address = event?.address ?: ""
	val description = event?.description ?: ""
	val reminders = event?.reminders ?: emptyList()

	Column(
		modifier = modifier
			.combinedClickable(
				onClick = onClick,
				onLongClick = if (event == null || onLongClick == null) null else onLongClick,
				onLongClickLabel = if (event == null || onLongClick == null) null else stringResource(R.string.event_delete_single_title) + ", " + title, // for accessibility
			)
			.padding( // margin, actually
				horizontal = Dimens.EVENT_LIST_MARGIN.first,
				vertical = Dimens.EVENT_LIST_MARGIN.second
			)
			.fillMaxWidth()
			.clip(RoundedCornerShape(Dimens.EVENT_LIST_BORDER_RADIUS))
			.background(backgroundColor)
			.padding( // padding
				horizontal = Dimens.EVENT_LIST_PADDING.first,
				vertical = Dimens.EVENT_LIST_PADDING.second
			)
	) {
		Text(
			style = MaterialTheme.typography.titleMedium,
			color = textColor,
			text = heading,
		)


		EventMetadataEntry(iconResId = R.drawable.ic_event_start, text = startTime, textColor = metaTextColor)
		EventMetadataEntry(iconResId = R.drawable.ic_event_end, text = endTime, textColor = metaTextColor)
		EventMetadataEntry(iconResId = R.drawable.ic_address, text = address, textColor = metaTextColor)
		EventMetadataEntry(iconResId = R.drawable.ic_description, text = description, textColor = metaTextColor)

		reminders.forEachIndexed { i, minutes ->
			val reminderText = ReminderUnit.fromPluralized(minutes).let { (unit, factor) ->
				if (unit == R.string.reminder_option_at_event) {
					stringResource(unit)
				} else {
					val time = minutes / factor
					"$time ${stringResource(unit, time)}"
				}
			}

			EventMetadataEntry(
				modifier = Modifier.padding(top = if (i == 0) Dimens.EVENT_LIST_META_PADDING else 0.dp),
				iconResId = R.drawable.ic_reminder,
				text = reminderText,
				textColor = metaTextColor
			)
		}
	}
}
