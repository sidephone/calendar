package com.sidephone.calendar

import com.sidephone.calendar.db.EventOverride
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private val ORIGINAL = LocalDate.of(2026, 3, 10)


class EventOverrideTest {
	private fun override(
		movedStartDate: LocalDate? = null,
		movedEndDate: LocalDate? = null,
		reminders: List<Int>? = null,
		cancelled: Boolean = false,
	) = EventOverride(
		eventId = 1,
		originalDate = ORIGINAL,
		cancelled = cancelled,
		movedStartDate = movedStartDate,
		movedEndDate = movedEndDate,
		reminders = reminders,
	)

	private fun assertRejected(message: String, create: () -> EventOverride) {
		assertEquals(message, assertFailsWith<IllegalArgumentException> { create() }.message)
	}


	@Test
	fun overrideWithoutChangesIsValid() {
		override()
	}


	/** What EventStore.deleteOccurrence stores. */
	@Test
	fun cancelledOverrideIsValid() {
		override(cancelled = true)
	}


	// ---------------------------------------------------------------- moving

	@Test
	fun movedOccurrenceIsValid() {
		override(movedStartDate = ORIGINAL.plusDays(2), movedEndDate = ORIGINAL.plusDays(4))
	}


	@Test
	fun occurrenceMovedToOneDayIsValid() {
		override(movedStartDate = ORIGINAL.plusDays(2), movedEndDate = ORIGINAL.plusDays(2))
	}


	@Test
	fun occurrenceCanBeMovedBeforeItsOriginalDate() {
		override(movedStartDate = ORIGINAL.minusDays(30), movedEndDate = ORIGINAL.minusDays(29))
	}


	@Test
	fun movedStartWithoutEndIsRejected() {
		assertRejected("movedStartDate and movedEndDate must be set together") {
			override(movedStartDate = ORIGINAL.plusDays(2))
		}
	}


	@Test
	fun movedEndWithoutStartIsRejected() {
		assertRejected("movedStartDate and movedEndDate must be set together") {
			override(movedEndDate = ORIGINAL.plusDays(2))
		}
	}


	@Test
	fun movedEndBeforeMovedStartIsRejected() {
		assertRejected("movedEndDate before movedStartDate") {
			override(movedStartDate = ORIGINAL.plusDays(2), movedEndDate = ORIGINAL.plusDays(1))
		}
	}


	// ---------------------------------------------------------------- reminders

	@Test
	fun remindersAreInheritedOrEmptyOrInRange() {
		override(reminders = null)        // the event's reminders
		override(reminders = emptyList()) // none for this occurrence
		override(reminders = listOf(0, 15, Settings.REMINDER_MAX_MINUTES))
	}


	@Test
	fun negativeReminderIsRejected() {
		assertRejected("reminder out of range") { override(reminders = listOf(15, -1)) }
	}


	@Test
	fun reminderAboveLimitIsRejected() {
		assertRejected("reminder out of range") { override(reminders = listOf(Settings.REMINDER_MAX_MINUTES + 1)) }
	}
}
