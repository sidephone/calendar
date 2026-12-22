package com.sidephone.calendar.ui.screens.event.form.util

import com.sidephone.calendar.core.events.EventOccurrence
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.db.EventOverride


/**
 * The draft shown in the form when [occurrence] of the recurring [base] event is opened: the base
 * event with the values of the occurrence (including any override) on top of it.
 */
fun occurrenceDraft(base: Event, occurrence: EventOccurrence): Event = base.copy(
	title = occurrence.title,
	description = occurrence.description,
	address = occurrence.address,
	startDate = occurrence.startDate,
	startTime = occurrence.startTime,
	endDate = occurrence.endDate,
	endTime = occurrence.endTime,
	reminders = occurrence.reminders,
)


/**
 * Whether any of the repeat settings in the [draft] differ from the stored [base] event. They can
 * be saved only for all occurrences. Weekdays are compared as shown in the form: "none selected"
 * is the same as only the weekday of the first occurrence.
 */
fun repeatChanged(base: Event, draft: Event): Boolean {
	fun weekdays(e: Event) = if (e.weekdays == 0) Event.dayBit(base.startDate.dayOfWeek) else e.weekdays

	return base.freq != draft.freq
		|| base.interval != draft.interval
		|| weekdays(base) != weekdays(draft)
		|| base.monthWeek != draft.monthWeek
		|| base.untilDate != draft.untilDate
		|| base.maxOccurrences != draft.maxOccurrences
}


/**
 * "Save all": every field of the [draft], except the dates. The start date of the series never
 * changes, and the end date is moved so that the first occurrence has the same length as the draft.
 */
fun seriesFromDraft(base: Event, draft: Event): Event = draft.copy(
	id = base.id,
	startDate = base.startDate,
	endDate = base.startDate.plusDays(draft.spanDays),
)


/**
 * "Save this one": an override of the occurrence originally starting on [occurrence].originalDate.
 * Only the fields that differ from the [base] event are set, so the rest keep following the series.
 * The start date never changes; the occurrence is moved only when its length differs from the base.
 */
fun overrideFromDraft(base: Event, occurrence: EventOccurrence, draft: Event): EventOverride {
	val start = occurrence.startDate
	val end = start.plusDays(draft.spanDays)
	val moved = start != occurrence.originalDate || end != occurrence.originalDate.plusDays(base.spanDays)

	val allDay = draft.startTime == null

	return EventOverride(
		eventId = base.id,
		originalDate = occurrence.originalDate,
		title = draft.title.takeIf { it != base.title },
		description = draft.description.takeIf { it != base.description },
		address = draft.address.takeIf { it != base.address },
		allDay = allDay.takeIf { it != (base.startTime == null) },
		startTime = draft.startTime.takeIf { it != base.startTime },
		endTime = draft.endTime.takeIf { it != base.endTime },
		movedStartDate = if (moved) start else null,
		movedEndDate = if (moved) end else null,
		reminders = draft.reminders.takeIf { it != base.reminders },
	)
}
