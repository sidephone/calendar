package com.sidephone.calendar.ui.screens.event.form.util

import com.sidephone.calendar.Settings
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.MonthlyRepeatUnit
import java.time.DayOfWeek
import java.time.LocalTime

/*
 * What happens to the event when the user changes a form field. These functions are free of
 * Compose and Android, so they can be tested on the JVM. The form components only call them.
 */


/**
 * The start time field changed. [end] is the end time the form shows (the form's local state is the
 * source of truth, `event.endTime` may lag behind). On single-day events, the end is pushed forward
 * so it never comes before the start.
 */
fun applyStartTime(event: Event, end: LocalTime, hour: Int, minute: Int): Event {
	var start = LocalTime.of(hour, minute)
	var newEnd = end

	if (event.endDate == event.startDate && hour == 23) {
		if (minute == 59) {
			start = LocalTime.of(23, 58)
			newEnd = LocalTime.of(23, 59)
		} else if (newEnd.isBefore(start)) {
			newEnd = LocalTime.of(23, 59)
		}
	} else if (event.endDate == event.startDate && newEnd.isBefore(start)) {
		newEnd = start.plusHours(1)
	}

	return event.copy(startTime = start, endTime = newEnd)
}


/**
 * The end time field changed. [start] is the start time the form shows. On single-day events, an end
 * before the start is pushed forward.
 */
fun applyEndTime(event: Event, start: LocalTime, hour: Int, minute: Int): Event {
	var newStart = start
	var end = LocalTime.of(hour, minute)

	if (event.startDate == event.endDate && newStart.hour == 23 && end.isBefore(newStart)) {
		if (newStart.minute == 59) {
			newStart = LocalTime.of(23, 58)
		}
		end = newStart.plusMinutes(1)
	} else if (event.startDate == event.endDate && end.isBefore(newStart)) {
		end = newStart.plusHours(1)
	}

	return event.copy(startTime = newStart, endTime = end)
}


/**
 * The all-day switch changed. [start] and [end] are the times the form shows. When switching back to
 * a timed event, the end date may have changed in the meantime, so the restored end time is corrected
 * the same way as in the end time field.
 */
fun applyAllDay(event: Event, allDay: Boolean, start: LocalTime, end: LocalTime): Event =
	if (allDay) event.copy(startTime = null, endTime = null)
	else applyEndTime(event, start, end.hour, end.minute)


/**
 * The end date field changed, with raw (possibly incomplete or out of range) input.
 * Returns the new event and whether its end date is too far after the start (more than
 * [Settings.EVENT_DAYS_MAX] days), which the form reports as an error.
 */
fun applyEndDate(event: Event, day: Int, month: Int, year: Int): Pair<Event, Boolean> {
	val start = event.startDate
	val maxEnd = start.plusDays(Settings.EVENT_DAYS_MAX)

	var end = normalizeDate(day, month, year, notBefore = start)

	// an overnight event can not end on the day it starts
	if (event.startTime != null && event.endTime != null && event.endTime.isBefore(event.startTime) && !end.isAfter(start)) {
		end = start.plusDays(1)
	}

	return Pair(event.copy(endDate = end), end.isAfter(maxEnd))
}


/**
 * A weekly repeat day was turned on or off. The start date moves to the first selected day, and the
 * end date moves with it. Returns null when the change is not allowed (no days would be selected).
 */
fun applyWeeklyRepeatDay(event: Event, day: DayOfWeek, on: Boolean): Event? {
	val (newMask, first, endDate) = event.toggleWeeklyRepeatDay(day, on) ?: return null

	return event.copy(
		weekdays = newMask,
		startDate = first,
		endDate = endDate,
		monthWeek = MonthlyRepeatUnit.monthWeekFor(first, event.monthWeek),
		untilDate = event.untilDate?.coerceAtLeast(endDate),
	)
}
