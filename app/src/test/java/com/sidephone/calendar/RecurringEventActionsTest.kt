package com.sidephone.calendar

import com.sidephone.calendar.core.events.EventOccurrence
import com.sidephone.calendar.core.events.EventRecurrence
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.db.EventOverride
import com.sidephone.calendar.ui.screens.event.form.util.occurrenceDraft
import com.sidephone.calendar.ui.screens.event.form.util.overrideFromDraft
import com.sidephone.calendar.ui.screens.event.form.util.repeatChanged
import com.sidephone.calendar.ui.screens.event.form.util.seriesFromDraft
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RecurringEventActionsTest {

	// Weekly on Mondays, 10:00 - 11:00, starting Mon 5 Oct 2026
	private val base = Event(
		id = 7,
		title = "Standup",
		description = "Daily sync",
		address = "Room 1",
		startDate = LocalDate.of(2026, 10, 5),
		startTime = LocalTime.of(10, 0),
		endTime = LocalTime.of(11, 0),
		freq = EventRecurrence.Freq.WEEKLY,
		reminders = listOf(15),
	)

	private val third = LocalDate.of(2026, 10, 19)

	/** The occurrence of [event] starting on [day], as the calendar would show it. */
	private fun occurrenceOn(
		day: LocalDate,
		event: Event = base,
		overrides: List<EventOverride> = emptyList()
	): EventOccurrence = EventRecurrence.expand(listOf(event), overrides, day, day).single()

	// ---- occurrenceDraft ----

	@Test
	fun `draft shows the dates of the opened occurrence, not the first one`() {
		val draft = occurrenceDraft(base, occurrenceOn(third))
		assertEquals(third, draft.startDate)
		assertEquals(third, draft.endDate)
	}

	@Test
	fun `draft keeps the identity and the recurrence of the event`() {
		val draft = occurrenceDraft(base, occurrenceOn(third))
		assertEquals(base.id, draft.id)
		assertEquals(base.freq, draft.freq)
		assertEquals(base.interval, draft.interval)
		assertEquals(base.weekStart, draft.weekStart)
	}

	@Test
	fun `draft shows the overridden values of the occurrence`() {
		val override = EventOverride(
			eventId = base.id,
			originalDate = third,
			title = "Retro",
			description = "Monthly retro",
			address = "Room 2",
			startTime = LocalTime.of(14, 0),
			endTime = LocalTime.of(15, 30),
			reminders = listOf(5, 60),
		)
		val draft = occurrenceDraft(base, occurrenceOn(third, overrides = listOf(override)))

		assertEquals("Retro", draft.title)
		assertEquals("Monthly retro", draft.description)
		assertEquals("Room 2", draft.address)
		assertEquals(LocalTime.of(14, 0), draft.startTime)
		assertEquals(LocalTime.of(15, 30), draft.endTime)
		assertEquals(listOf(5, 60), draft.reminders)
	}

	@Test
	fun `draft of a moved occurrence shows the moved dates`() {
		val override = EventOverride(
			eventId = base.id,
			originalDate = third,
			movedStartDate = third.plusDays(1),
			movedEndDate = third.plusDays(2),
		)
		val draft = occurrenceDraft(base, occurrenceOn(third.plusDays(1), overrides = listOf(override)))
		assertEquals(third.plusDays(1), draft.startDate)
		assertEquals(third.plusDays(2), draft.endDate)
	}

	@Test
	fun `draft of an occurrence turned into all-day has no times`() {
		val override = EventOverride(eventId = base.id, originalDate = third, allDay = true)
		val draft = occurrenceDraft(base, occurrenceOn(third, overrides = listOf(override)))
		assertNull(draft.startTime)
		assertNull(draft.endTime)
	}

	// ---- seriesFromDraft ----

	@Test
	fun `save all copies every field except the dates`() {
		val draft = occurrenceDraft(base, occurrenceOn(third)).copy(
			title = "Sync",
			description = "Weekly sync",
			address = null,
			startTime = LocalTime.of(9, 0),
			endTime = LocalTime.of(9, 30),
			interval = 2,
			reminders = listOf(30),
		)
		val series = seriesFromDraft(base, draft)

		assertEquals(base.id, series.id)
		assertEquals("Sync", series.title)
		assertEquals("Weekly sync", series.description)
		assertNull(series.address)
		assertEquals(LocalTime.of(9, 0), series.startTime)
		assertEquals(LocalTime.of(9, 30), series.endTime)
		assertEquals(2, series.interval)
		assertEquals(listOf(30), series.reminders)
	}

	@Test
	fun `save all never changes the start date`() {
		val draft = occurrenceDraft(base, occurrenceOn(third))
		assertEquals(base.startDate, seriesFromDraft(base, draft).startDate)
	}

	@Test
	fun `save all without date changes keeps the end date`() {
		val draft = occurrenceDraft(base, occurrenceOn(third))
		assertEquals(base.endDate, seriesFromDraft(base, draft).endDate)
	}

	@Test
	fun `save all applies the length of the occurrence to the first one`() {
		val draft = occurrenceDraft(base, occurrenceOn(third)).copy(endDate = third.plusDays(2))
		val series = seriesFromDraft(base, draft)
		assertEquals(base.startDate, series.startDate)
		assertEquals(base.startDate.plusDays(2), series.endDate)
	}

	@Test
	fun `save all shortens a multi-day series`() {
		val long = base.copy(endDate = base.startDate.plusDays(3))
		val draft = occurrenceDraft(long, occurrenceOn(third, long)).copy(endDate = third.plusDays(1))
		assertEquals(long.startDate.plusDays(1), seriesFromDraft(long, draft).endDate)
	}

	// ---- overrideFromDraft ----

	@Test
	fun `unchanged draft gives an empty override`() {
		val occurrence = occurrenceOn(third)
		val override = overrideFromDraft(base, occurrence, occurrenceDraft(base, occurrence))
		assertEquals(EventOverride(eventId = base.id, originalDate = third), override)
	}

	@Test
	fun `override contains only the changed fields`() {
		val occurrence = occurrenceOn(third)
		val draft = occurrenceDraft(base, occurrence).copy(title = "Retro", startTime = LocalTime.of(10, 30))
		val override = overrideFromDraft(base, occurrence, draft)

		assertEquals("Retro", override.title)
		assertEquals(LocalTime.of(10, 30), override.startTime)
		assertNull(override.description)
		assertNull(override.address)
		assertNull(override.allDay)
		assertNull(override.endTime)
		assertNull(override.reminders)
		assertNull(override.movedStartDate)
		assertNull(override.movedEndDate)
	}

	@Test
	fun `override is identified by the original date of the occurrence`() {
		val moved = EventOverride(
			eventId = base.id,
			originalDate = third,
			movedStartDate = third.plusDays(1),
			movedEndDate = third.plusDays(1),
		)
		val occurrence = occurrenceOn(third.plusDays(1), overrides = listOf(moved))
		val override = overrideFromDraft(base, occurrence, occurrenceDraft(base, occurrence))
		assertEquals(base.id, override.eventId)
		assertEquals(third, override.originalDate)
	}

	@Test
	fun `reverting a field to the value of the series clears it from the override`() {
		val existing = EventOverride(eventId = base.id, originalDate = third, title = "Retro")
		val occurrence = occurrenceOn(third, overrides = listOf(existing))
		val draft = occurrenceDraft(base, occurrence).copy(title = base.title)
		assertNull(overrideFromDraft(base, occurrence, draft).title)
	}

	@Test
	fun `switching to all-day sets allDay and keeps the times of the series`() {
		val occurrence = occurrenceOn(third)
		val draft = occurrenceDraft(base, occurrence).copy(startTime = null, endTime = null)
		val override = overrideFromDraft(base, occurrence, draft)
		assertEquals(true, override.allDay)
	}

	@Test
	fun `switching an all-day series to timed sets allDay to false and the times`() {
		val allDay = base.copy(startTime = null, endTime = null)
		val occurrence = occurrenceOn(third, allDay)
		val draft = occurrenceDraft(allDay, occurrence).copy(startTime = LocalTime.of(8, 0), endTime = LocalTime.of(9, 0))
		val override = overrideFromDraft(allDay, occurrence, draft)
		assertEquals(false, override.allDay)
		assertEquals(LocalTime.of(8, 0), override.startTime)
		assertEquals(LocalTime.of(9, 0), override.endTime)
	}

	@Test
	fun `changing the reminders overrides them, also to none`() {
		val occurrence = occurrenceOn(third)
		val none = overrideFromDraft(base, occurrence, occurrenceDraft(base, occurrence).copy(reminders = emptyList()))
		assertEquals(emptyList(), none.reminders)
	}

	@Test
	fun `a longer occurrence is moved, keeping its start date`() {
		val occurrence = occurrenceOn(third)
		val draft = occurrenceDraft(base, occurrence).copy(endDate = third.plusDays(2))
		val override = overrideFromDraft(base, occurrence, draft)
		assertEquals(third, override.movedStartDate)
		assertEquals(third.plusDays(2), override.movedEndDate)
	}

	@Test
	fun `restoring the length of the series removes the move`() {
		val existing = EventOverride(eventId = base.id, originalDate = third, movedStartDate = third, movedEndDate = third.plusDays(2))
		val occurrence = occurrenceOn(third, overrides = listOf(existing))
		val draft = occurrenceDraft(base, occurrence).copy(endDate = third)
		val override = overrideFromDraft(base, occurrence, draft)
		assertNull(override.movedStartDate)
		assertNull(override.movedEndDate)
	}

	@Test
	fun `an occurrence moved to another day stays there`() {
		val existing = EventOverride(eventId = base.id, originalDate = third, movedStartDate = third.plusDays(1), movedEndDate = third.plusDays(1))
		val occurrence = occurrenceOn(third.plusDays(1), overrides = listOf(existing))
		val override = overrideFromDraft(base, occurrence, occurrenceDraft(base, occurrence).copy(title = "Moved"))
		assertEquals(third.plusDays(1), override.movedStartDate)
		assertEquals(third.plusDays(1), override.movedEndDate)
	}

	@Test
	fun `the start date never changes, even if the draft has another one`() {
		val occurrence = occurrenceOn(third)
		val draft = occurrenceDraft(base, occurrence).copy(startDate = third.plusDays(1), endDate = third.plusDays(1))
		val override = overrideFromDraft(base, occurrence, draft)
		assertNull(override.movedStartDate) // same length, same start: not moved
		assertNull(override.movedEndDate)
	}

	@Test
	fun `the saved override shows the occurrence as it was edited`() {
		val occurrence = occurrenceOn(third)
		val draft = occurrenceDraft(base, occurrence).copy(
			title = "Retro",
			address = "Room 2",
			startTime = LocalTime.of(14, 0),
			endTime = LocalTime.of(15, 0),
			endDate = third.plusDays(1),
			reminders = listOf(5),
		)
		val override = overrideFromDraft(base, occurrence, draft)
		val shown = occurrenceOn(third, overrides = listOf(override))

		assertEquals(draft, occurrenceDraft(base, shown))
	}

	@Test
	fun `other occurrences are not affected by the override`() {
		val occurrence = occurrenceOn(third)
		val draft = occurrenceDraft(base, occurrence).copy(title = "Retro")
		val override = overrideFromDraft(base, occurrence, draft)
		assertEquals(base.title, occurrenceOn(third.plusWeeks(1), overrides = listOf(override)).title)
	}

	// ---- repeatChanged ----

	private fun draftOfThird() = occurrenceDraft(base, occurrenceOn(third))

	@Test
	fun `repeat is unchanged when only other fields change`() {
		val draft = draftOfThird().copy(
			title = "Retro",
			startTime = LocalTime.of(9, 0),
			endTime = LocalTime.of(9, 30),
			endDate = third.plusDays(1),
			reminders = emptyList(),
		)
		assertFalse(repeatChanged(base, draft))
	}

	@Test
	fun `repeat is unchanged for the opened occurrence, although its dates differ`() {
		assertFalse(repeatChanged(base, draftOfThird()))
	}

	@Test
	fun `changing the frequency is a repeat change`() {
		assertTrue(repeatChanged(base, draftOfThird().copy(freq = EventRecurrence.Freq.DAILY)))
		assertTrue(repeatChanged(base, draftOfThird().copy(freq = EventRecurrence.Freq.NONE)))
	}

	@Test
	fun `changing the interval is a repeat change`() {
		assertTrue(repeatChanged(base, draftOfThird().copy(interval = 2)))
	}

	@Test
	fun `changing the weekdays is a repeat change`() {
		val mask = Event.dayBit(DayOfWeek.MONDAY) or Event.dayBit(DayOfWeek.WEDNESDAY)
		assertTrue(repeatChanged(base, draftOfThird().copy(weekdays = mask)))
	}

	@Test
	fun `selecting only the weekday of the first occurrence is not a repeat change`() {
		// base.weekdays == 0 means "the weekday of startDate", which is a Monday
		val draft = draftOfThird().copy(weekdays = Event.dayBit(DayOfWeek.MONDAY))
		assertFalse(repeatChanged(base, draft))
	}

	@Test
	fun `toggling a weekday on and off again is not a repeat change`() {
		val monWed = base.copy(weekdays = Event.dayBit(DayOfWeek.MONDAY) or Event.dayBit(DayOfWeek.WEDNESDAY))
		val draft = occurrenceDraft(monWed, occurrenceOn(third, monWed))
		val on = draft.copy(weekdays = draft.weekdays or Event.dayBit(DayOfWeek.FRIDAY))
		val off = on.copy(weekdays = on.weekdays and Event.dayBit(DayOfWeek.FRIDAY).inv())
		assertTrue(repeatChanged(monWed, on))
		assertFalse(repeatChanged(monWed, off))
	}

	@Test
	fun `changing the monthly week is a repeat change`() {
		val monthly = base.copy(freq = EventRecurrence.Freq.MONTHLY)
		assertTrue(repeatChanged(monthly, monthly.copy(monthWeek = 1)))
	}

	@Test
	fun `changing the repeat end is a repeat change`() {
		assertTrue(repeatChanged(base, draftOfThird().copy(untilDate = LocalDate.of(2026, 12, 31))))
		assertTrue(repeatChanged(base, draftOfThird().copy(maxOccurrences = 5)))
	}
}
