package com.sidephone.calendar

import com.sidephone.calendar.core.events.EventRecurrence
import com.sidephone.calendar.core.events.EventRecurrence.Freq
import com.sidephone.calendar.core.events.EventReminder
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.db.EventOverride
import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private val DAY = LocalDate.of(2026, 3, 10)
private val MIDNIGHT = DAY.atStartOfDay()

/** The reminders of [events] in March 2026, as EventStore builds them. */
private fun reminders(vararg events: Event, overrides: List<EventOverride> = emptyList()) =
	EventReminder.of(EventRecurrence.expand(events.toList(), overrides, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31)))


class EventReminderTest {
	@Test
	fun allDayEventStartsAtMidnight() {
		val reminder = reminders(Event(id = 1, title = "Birthday", startDate = DAY, reminders = listOf(0))).single()

		assertTrue(reminder.allDay)
		assertEquals(MIDNIGHT, reminder.start)
		assertEquals(MIDNIGHT, reminder.triggerAt)
	}


	@Test
	fun allDayReminderCountsBackFromMidnight() {
		// 4 hours before: 20:00 on the evening before
		val reminder = reminders(Event(id = 1, title = "Birthday", startDate = DAY, reminders = listOf(4 * 60))).single()
		assertEquals(DAY.minusDays(1).atTime(20, 0), reminder.triggerAt)
	}


	@Test
	fun timedEventStartsAtItsTime() {
		val reminder = reminders(Event(id = 1, title = "Lunch", startDate = DAY, startTime = LocalTime.of(12, 0), reminders = listOf(15))).single()

		assertEquals(false, reminder.allDay)
		assertEquals(DAY.atTime(12, 0), reminder.start)
		assertEquals(DAY.atTime(11, 45), reminder.triggerAt)
	}


	@Test
	fun multiDayAllDayEventRemindsOnceAtMidnightOfItsFirstDay() {
		val trip = Event(id = 1, title = "Trip", startDate = DAY, endDate = DAY.plusDays(3), reminders = listOf(60))
		val reminder = reminders(trip).single()

		assertEquals(MIDNIGHT, reminder.start)
		assertEquals(DAY.minusDays(1).atTime(23, 0), reminder.triggerAt)
	}


	@Test
	fun everyOccurrenceOfARecurringAllDayEventStartsAtMidnight() {
		val weekly = Event(id = 1, title = "Market", startDate = DAY, freq = Freq.WEEKLY, reminders = listOf(0))
		val starts = reminders(weekly).map { it.start }

		assertEquals(listOf(DAY, DAY.plusDays(7), DAY.plusDays(14), DAY.plusDays(21)).map { it.atStartOfDay() }, starts)
	}


	@Test
	fun occurrenceMadeAllDayByOverrideStartsAtMidnight() {
		val weekly = Event(
			id = 1, title = "Gym", startDate = DAY, freq = Freq.WEEKLY,
			startTime = LocalTime.of(18, 0), endTime = LocalTime.of(19, 0), reminders = listOf(30),
		)
		val allDay = EventOverride(eventId = 1, originalDate = DAY, allDay = true)
		val (first, second) = reminders(weekly, overrides = listOf(allDay))

		assertTrue(first.allDay)
		assertEquals(MIDNIGHT, first.start)
		// the other occurrences keep their time
		assertEquals(DAY.plusDays(7).atTime(18, 0), second.start)
	}


	@Test
	fun movedAllDayOccurrenceStartsAtMidnightOfItsNewDay() {
		val weekly = Event(id = 1, title = "Market", startDate = DAY, freq = Freq.WEEKLY, reminders = listOf(0))
		val moved = EventOverride(eventId = 1, originalDate = DAY, movedStartDate = DAY.plusDays(2), movedEndDate = DAY.plusDays(2))

		assertEquals(DAY.plusDays(2).atStartOfDay(), reminders(weekly, overrides = listOf(moved)).first().start)
	}


	/** "allDay = false" needs a start time, in the override or in the event; without one, it stays all-day. */
	@Test
	fun overrideWithoutStartTimeKeepsAllDayEventAtMidnight() {
		val event = Event(id = 1, title = "Birthday", startDate = DAY, reminders = listOf(0))
		val timed = EventOverride(eventId = 1, originalDate = DAY, allDay = false)
		val reminder = reminders(event, overrides = listOf(timed)).single()

		assertTrue(reminder.allDay)
		assertEquals(MIDNIGHT, reminder.start)
	}
}
