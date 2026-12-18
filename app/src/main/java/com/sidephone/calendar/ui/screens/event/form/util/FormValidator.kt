package com.sidephone.calendar.ui.screens.event.form.util

import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.reminder.ReminderUnit
import java.time.LocalDateTime
import java.time.LocalTime


enum class SaveValidationStatus { REMINDER_IN_THE_PAST, OK }


/**
 * Checks the event when save is pressed. Returns the status, and for an error the amount and the
 * string resource of the unit of the offending reminder, e.g. ("2", "hours before").
 * [now] is a parameter only for testing.
 */
fun validateEvent(event: Event, now: LocalDateTime = LocalDateTime.now()): Triple<SaveValidationStatus, String, Int> {
	val start = event.startDate.atTime(event.startTime ?: LocalTime.of(0, 0))

	// The first occurrence has already started, so do not reject the event; future recurring occurrences are handled normally.
	if (start.isBefore(now)) {
		return Triple(SaveValidationStatus.OK, "", 0)
	}

	event.reminders.forEach { minutes ->
		val reminderTime = start.minusMinutes(minutes.toLong())
		if (now.isAfter(reminderTime)) {
			val (unit, factor) = ReminderUnit.fromPluralized(minutes)
			return Triple(SaveValidationStatus.REMINDER_IN_THE_PAST, "${minutes / factor}", unit)
		}
	}

	return Triple(SaveValidationStatus.OK, "", 0)
}
