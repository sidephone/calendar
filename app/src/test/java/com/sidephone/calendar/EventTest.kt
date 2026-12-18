package com.sidephone.calendar

import com.sidephone.calendar.core.events.EventRecurrence
import com.sidephone.calendar.db.Event
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals


class EventTest {
	@Test
	fun createdEventGetsTheWeekStartOfTheLocale() {
		val date = LocalDate.of(2026, 3, 10)
		assertEquals(DayOfWeek.MONDAY, Event.create(date, Locale.GERMANY).weekStart)
		assertEquals(DayOfWeek.SUNDAY, Event.create(date, Locale.US).weekStart)
		assertEquals(DayOfWeek.SATURDAY, Event.create(date, Locale.forLanguageTag("ar-EG")).weekStart)
	}


	@Test
	fun createdEventIsBlankOnTheSelectedDay() {
		// Tuesday 24 March 2026 is the 4th Tuesday of the month
		val event = Event.create(LocalDate.of(2026, 3, 24), Locale.GERMANY)

		assertEquals("", event.title)
		assertEquals(LocalDate.of(2026, 3, 24), event.startDate)
		assertEquals(LocalDate.of(2026, 3, 24), event.endDate)
		assertEquals(null, event.startTime)
		assertEquals(EventRecurrence.Freq.NONE, event.freq)
		assertEquals(0, event.monthWeek) // "on the 24th" until the user picks something else
	}


	@Test
	fun allDayEventStartsAtMidnight() {
		val event = Event(title = "", startDate = LocalDate.of(2026, 3, 10))
		assertEquals(LocalDate.of(2026, 3, 10).atStartOfDay(), event.start)
	}


	@Test
	fun timedEventStartsAtItsTime() {
		val event = Event(title = "", startDate = LocalDate.of(2026, 3, 10), startTime = LocalTime.of(23, 59))
		assertEquals(LocalDate.of(2026, 3, 10).atTime(23, 59), event.start)
	}
}
