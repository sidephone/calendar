package com.sidephone.calendar

import com.sidephone.calendar.core.events.EventRecurrence
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.util.SaveValidationStatus
import com.sidephone.calendar.ui.screens.event.form.util.validateEvent
import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals

private val TODAY = LocalDate.of(2026, 3, 10)
private val TOMORROW = TODAY.plusDays(1)

// "now" in most tests
private val NINE_AM = TODAY.atTime(9, 0)

private val OK = Triple(SaveValidationStatus.OK, "", 0)

private fun pastReminder(amount: String, unitResId: Int) =
	Triple(SaveValidationStatus.REMINDER_IN_THE_PAST, amount, unitResId)

/** A timed event at [time] on [date], or an all-day event when [time] is null. */
private fun event(date: LocalDate, time: LocalTime?, vararg reminders: Int) = Event(
	title = "Test",
	startDate = date,
	startTime = time,
	reminders = reminders.toList(),
)


class FormValidatorTest {
	@Test
	fun futureEventWithoutRemindersIsValid() {
		assertEquals(OK, validateEvent(event(TODAY, LocalTime.of(10, 0)), now = NINE_AM))
	}


	@Test
	fun reminderInTheFutureIsValid() {
		assertEquals(OK, validateEvent(event(TODAY, LocalTime.of(10, 0), 30), now = NINE_AM))
	}


	@Test
	fun reminderExactlyNowIsValid() {
		// 10:00 - 60 minutes = 09:00, which is not in the past yet
		assertEquals(OK, validateEvent(event(TODAY, LocalTime.of(10, 0), 60), now = NINE_AM))
	}


	@Test
	fun reminderOneSecondAgoIsInThePast() {
		assertEquals(
			pastReminder("1", R.string.reminder_option_hour_before),
			validateEvent(event(TODAY, LocalTime.of(10, 0), 60), now = NINE_AM.plusSeconds(1))
		)
	}


	@Test
	fun errorShowsReminderInLargestExactUnit() {
		// for an event at 10:00 today, at 09:01, all these reminders are in the past
		fun check(minutes: Int) = validateEvent(event(TODAY, LocalTime.of(10, 0), minutes), now = NINE_AM.plusMinutes(1))

		assertEquals(pastReminder("90", R.string.reminder_option_minutes_before), check(90))
		assertEquals(pastReminder("1", R.string.reminder_option_hour_before), check(60))
		assertEquals(pastReminder("2", R.string.reminder_option_hours_before), check(120))
		assertEquals(pastReminder("1", R.string.reminder_option_day_before), check(1440))
		assertEquals(pastReminder("2", R.string.reminder_option_days_before), check(2 * 1440))
		assertEquals(pastReminder("25", R.string.reminder_option_hours_before), check(25 * 60))
	}


	@Test
	fun errorShowsSingularMinute() {
		// at 08:59:30, a reminder 1 minute before 09:00 (08:59) has just passed
		assertEquals(
			pastReminder("1", R.string.reminder_option_minute_before),
			validateEvent(event(TODAY, LocalTime.of(9, 0), 1), now = TODAY.atTime(8, 59, 30))
		)
	}


	@Test
	fun allDayEventStartsAtMidnight() {
		// tomorrow 00:00 - 15 hours = today 09:00: not in the past yet
		assertEquals(OK, validateEvent(event(TOMORROW, null, 15 * 60), now = NINE_AM))
		// - 16 hours = today 08:00: in the past
		assertEquals(
			pastReminder("16", R.string.reminder_option_hours_before),
			validateEvent(event(TOMORROW, null, 16 * 60), now = NINE_AM)
		)
	}


	@Test
	fun eventThatAlreadyStartedIsNotChecked() {
		// started at 08:00, so its reminders can not be met anymore, but that is not an error
		assertEquals(OK, validateEvent(event(TODAY, LocalTime.of(8, 0), 60), now = NINE_AM))
		// all-day events start at 00:00, so one for today has always started
		assertEquals(OK, validateEvent(event(TODAY, null, 60), now = NINE_AM))
	}


	@Test
	fun eventStartingNowIsChecked() {
		// "at time of event" is fine
		assertEquals(OK, validateEvent(event(TODAY, LocalTime.of(9, 0), 0), now = NINE_AM))
		// anything earlier is in the past
		assertEquals(
			pastReminder("5", R.string.reminder_option_minutes_before),
			validateEvent(event(TODAY, LocalTime.of(9, 0), 5), now = NINE_AM)
		)
	}


	@Test
	fun recurringEventIsCheckedByItsFirstOccurrence() {
		val weekly = event(TODAY, LocalTime.of(10, 0), 120).copy(freq = EventRecurrence.Freq.WEEKLY)

		// the first occurrence is in an hour, so a reminder 2 hours before it is in the past
		assertEquals(pastReminder("2", R.string.reminder_option_hours_before), validateEvent(weekly, now = NINE_AM))

		// the first occurrence was yesterday: the next ones are fine
		val started = weekly.copy(startDate = TODAY.minusDays(1), endDate = TODAY.minusDays(1))
		assertEquals(OK, validateEvent(started, now = NINE_AM))
	}


	@Test
	fun firstReminderInThePastIsReported() {
		// at 09:00, for 10:00: 5 minutes is fine, and both 120 and 60 minutes are in the past.
		// The error names the first one in the list, not the earliest or the latest.
		assertEquals(
			pastReminder("2", R.string.reminder_option_hours_before),
			validateEvent(event(TODAY, LocalTime.of(10, 0), 5, 120, 60), now = NINE_AM)
		)
	}
}
