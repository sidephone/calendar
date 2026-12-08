package com.sidephone.calendar.ui.screens.event.util

import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Generates sane start time, end time and end date for a new event, based on the current start date,
 * and the time of day.
 * If start date is not today (i.e. in the future), events always start at 9:00 and end at 10:00 on
 * the same date.
 * If start date is today:
 *  - Before 23:30, start time is the next round 30 minutes. End time is 1 hour later.
 *  - From 23:30 onwards, start time is the current time + 10 minutes, capped at a maximum of 23:59,
 *    so the start never rolls over into the next day. End time is 1 hour later.
 * End date could be today or tomorrow, depending on whether the end time wraps past midnight.
 *
 * @return Triple<start time, end time, end date>
 */
fun generateSaneEventTimes(
	startDate: LocalDate,
	clock: Clock = Clock.systemDefaultZone() // injectable for testing
): Triple<LocalTime, LocalTime, LocalDate> {
	val now = LocalDateTime.now(clock)

	// Any date other than today (future, or a past date picked by the user): default 9:00-10:00
	if (startDate != now.toLocalDate()) {
		return Triple(LocalTime.of(9, 0), LocalTime.of(10, 0), startDate)
	}

	val minutesOfDay = now.hour * 60 + now.minute
	val lateThreshold = 23 * 60 + 30   // 23:30
	val maxStart = 23 * 60 + 59        // 23:59

	val startMinutes = if (minutesOfDay >= lateThreshold) {
		// Late in the day: now + 10 minutes, capped at 23:59
		minOf(minutesOfDay + 10, maxStart)
	} else {
		// Next round 30 minutes strictly after now, e.g. 10:00 -> 10:30, 10:01 -> 10:30
		(minutesOfDay / 30 + 1) * 30
	}

	val startTime = LocalTime.of(startMinutes / 60, startMinutes % 60)
	val endTime = startTime.plusHours(1)

	// If adding an hour wrapped around midnight, the event ends tomorrow
	val endDate = if (endTime.isBefore(startTime)) startDate.plusDays(1) else startDate

	return Triple(startTime, endTime, endDate)
}
