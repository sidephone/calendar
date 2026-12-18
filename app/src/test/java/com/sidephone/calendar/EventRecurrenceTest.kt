package com.sidephone.calendar

import com.sidephone.calendar.core.events.EventRecurrence
import com.sidephone.calendar.core.events.EventRecurrence.Freq
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.db.EventOverride
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.MonthlyRepeatUnit
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

private fun date(year: Int, month: Int, day: Int): LocalDate = LocalDate.of(year, month, day)

private fun dates(vararg ymd: Triple<Int, Int, Int>) = ymd.map { (y, m, d) -> date(y, m, d) }

private fun mask(vararg days: DayOfWeek) = days.fold(0) { acc, day -> acc or Event.dayBit(day) }

private fun Event.firstDates(n: Int) = EventRecurrence.dates(this).take(n).toList()


class EventRecurrenceTest {
	// ---------------------------------------------------------------- dates()

	@Test
	fun nonRecurringEventHasOneDate() {
		val event = Event(title = "", startDate = date(2026, 3, 10))
		assertEquals(listOf(date(2026, 3, 10)), EventRecurrence.dates(event).toList())
	}


	@Test
	fun dailyEveryThreeDays() {
		val event = Event(title = "", startDate = date(2026, 3, 10), freq = Freq.DAILY, interval = 3)
		assertEquals(dates(Triple(2026, 3, 10), Triple(2026, 3, 13), Triple(2026, 3, 16), Triple(2026, 3, 19)), event.firstDates(4))
	}


	@Test
	fun untilDateIsTheLastAllowedStart() {
		val event = Event(title = "", startDate = date(2026, 3, 10), freq = Freq.DAILY, untilDate = date(2026, 3, 12))
		assertEquals(dates(Triple(2026, 3, 10), Triple(2026, 3, 11), Triple(2026, 3, 12)), EventRecurrence.dates(event).toList())
	}


	@Test
	fun weeklyWithoutDaysRepeatsOnTheStartWeekday() {
		// Tuesday
		val event = Event(title = "", startDate = date(2026, 3, 10), freq = Freq.WEEKLY)
		assertEquals(dates(Triple(2026, 3, 10), Triple(2026, 3, 17), Triple(2026, 3, 24)), event.firstDates(3))
	}


	@Test
	fun weeklyOnSeveralDays() {
		// starts on Wednesday 4 March: Mon, Wed, Fri
		val event = Event(
			title = "",
			startDate = date(2026, 3, 4),
			freq = Freq.WEEKLY,
			weekdays = mask(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
		)
		assertEquals(
			dates(Triple(2026, 3, 4), Triple(2026, 3, 6), Triple(2026, 3, 9), Triple(2026, 3, 11), Triple(2026, 3, 13)),
			event.firstDates(5)
		)
	}


	@Test
	fun maxOccurrencesCountsDaysNotWeeks() {
		val event = Event(
			title = "",
			startDate = date(2026, 3, 4),
			freq = Freq.WEEKLY,
			weekdays = mask(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
			maxOccurrences = 4,
		)
		assertEquals(
			dates(Triple(2026, 3, 4), Triple(2026, 3, 6), Triple(2026, 3, 9), Triple(2026, 3, 11)),
			EventRecurrence.dates(event).toList()
		)
	}


	/** Every 2 weeks on Mon + Sun, starting on Sunday 15 March. */
	private val everyOtherWeekOnMondayAndSunday = Event(
		title = "",
		startDate = date(2026, 3, 15),
		freq = Freq.WEEKLY,
		interval = 2,
		weekdays = mask(DayOfWeek.MONDAY, DayOfWeek.SUNDAY),
	)


	@Test
	fun everyOtherWeekWithWeeksStartingOnMonday() {
		// The week of the start is Mon 9 - Sun 15 March, so the next week with occurrences is 23-29 March.
		val event = everyOtherWeekOnMondayAndSunday.copy(weekStart = DayOfWeek.MONDAY)
		assertEquals(
			dates(Triple(2026, 3, 15), Triple(2026, 3, 23), Triple(2026, 3, 29), Triple(2026, 4, 6)),
			event.firstDates(4)
		)
	}


	@Test
	fun everyOtherWeekWithWeeksStartingOnSunday() {
		// The week of the start is Sun 15 - Sat 21 March, so Monday 16 is in the same week.
		val event = everyOtherWeekOnMondayAndSunday.copy(weekStart = DayOfWeek.SUNDAY)
		assertEquals(
			dates(Triple(2026, 3, 15), Triple(2026, 3, 16), Triple(2026, 3, 29), Triple(2026, 3, 30)),
			event.firstDates(4)
		)
	}


	@Test
	fun weekStartDoesNotMatterForEveryWeek() {
		val weekly = everyOtherWeekOnMondayAndSunday.copy(interval = 1)
		val expected = weekly.firstDates(10)

		for (weekStart in DayOfWeek.entries) {
			assertEquals(expected, weekly.copy(weekStart = weekStart).firstDates(10), "week start $weekStart")
		}
	}


	/** A stored event repeats on the same dates whatever the locale of the device is, now or later. */
	@Test
	fun datesDoNotDependOnTheDeviceLocale() {
		val events = (0 until 200).map { Random(it).event() }
		val original = Locale.getDefault()

		try {
			Locale.setDefault(Locale.GERMANY) // weeks start on Monday
			val monday = events.map { it.firstDates(20) }

			for (locale in listOf(Locale.US, Locale.forLanguageTag("ar-EG"))) { // Sunday, Saturday
				Locale.setDefault(locale)
				assertEquals(monday, events.map { it.firstDates(20) }, "locale $locale")
			}
		} finally {
			Locale.setDefault(original)
		}
	}


	@Test
	fun monthlyOnThe31stSkipsShorterMonths() {
		val event = Event(title = "", startDate = date(2026, 1, 31), freq = Freq.MONTHLY, monthWeek = 0)
		assertEquals(
			dates(Triple(2026, 1, 31), Triple(2026, 3, 31), Triple(2026, 5, 31), Triple(2026, 7, 31)),
			event.firstDates(4)
		)
	}


	@Test
	fun monthlyEveryTwoMonths() {
		val event = Event(title = "", startDate = date(2026, 1, 16), freq = Freq.MONTHLY, interval = 2, monthWeek = 0)
		assertEquals(dates(Triple(2026, 1, 16), Triple(2026, 3, 16), Triple(2026, 5, 16)), event.firstDates(3))
	}


	@Test
	fun monthlyOnTheThirdFriday() {
		val event = Event(title = "", startDate = date(2026, 1, 16), freq = Freq.MONTHLY, monthWeek = 3)
		assertEquals(dates(Triple(2026, 1, 16), Triple(2026, 2, 20), Triple(2026, 3, 20)), event.firstDates(3))
	}


	@Test
	fun monthlyOnTheLastFriday() {
		val event = Event(title = "", startDate = date(2026, 1, 30), freq = Freq.MONTHLY, monthWeek = -1)
		assertEquals(dates(Triple(2026, 1, 30), Triple(2026, 2, 27), Triple(2026, 3, 27)), event.firstDates(3))
	}


	@Test
	fun yearlyOnFebruary29OnlyInLeapYears() {
		val event = Event(title = "", startDate = date(2024, 2, 29), freq = Freq.YEARLY)
		assertEquals(dates(Triple(2024, 2, 29), Triple(2028, 2, 29), Triple(2032, 2, 29)), event.firstDates(3))

		// skipped years do not count as occurrences
		assertEquals(dates(Triple(2024, 2, 29), Triple(2028, 2, 29)), EventRecurrence.dates(event.copy(maxOccurrences = 2)).toList())
	}


	@Test
	fun yearlyEveryTwoYears() {
		val event = Event(title = "", startDate = date(2026, 3, 10), freq = Freq.YEARLY, interval = 2)
		assertEquals(dates(Triple(2026, 3, 10), Triple(2028, 3, 10), Triple(2030, 3, 10)), event.firstDates(3))
	}


	/**
	 * Independent definition of the rule: whether an occurrence of [e] starts on [d], ignoring the
	 * until date and the count.
	 */
	private fun matches(e: Event, d: LocalDate): Boolean {
		val start = e.startDate
		if (d.isBefore(start)) return false

		return when (e.freq) {
			Freq.NONE -> d == start
			Freq.DAILY -> ChronoUnit.DAYS.between(start, d) % e.interval == 0L
			Freq.WEEKLY -> {
				val mask = if (e.weekdays == 0) Event.dayBit(start.dayOfWeek) else e.weekdays
				val weekOf = TemporalAdjusters.previousOrSame(e.weekStart)
				val weeks = ChronoUnit.WEEKS.between(start.with(weekOf), d.with(weekOf))
				mask and Event.dayBit(d.dayOfWeek) != 0 && weeks % e.interval == 0L
			}
			Freq.MONTHLY -> {
				val months = ChronoUnit.MONTHS.between(YearMonth.from(start), YearMonth.from(d))
				months % e.interval == 0L && when (e.monthWeek) {
					0 -> d.dayOfMonth == start.dayOfMonth
					-1 -> d.dayOfWeek == start.dayOfWeek && d.plusDays(7).month != d.month
					else -> d.dayOfWeek == start.dayOfWeek && (d.dayOfMonth - 1) / 7 + 1 == e.monthWeek
				}
			}
			Freq.YEARLY ->
				d.month == start.month && d.dayOfMonth == start.dayOfMonth && (d.year - start.year) % e.interval == 0
		}
	}


	/** A random event, as the database may hold it: valid for Event, but not always as tidy as the form makes it. */
	private fun Random.event(): Event {
		val start = date(2000, 1, 1).plusDays(nextLong(ChronoUnit.DAYS.between(date(2000, 1, 1), date(Settings.YEAR_MAX, 12, 31))))
		return Event(
			title = "",
			startDate = start,
			endDate = start.plusDays(nextLong(0, 3)),
			freq = Freq.entries.random(this),
			interval = if (nextInt(4) == 0) 1 else nextInt(1, 5),
			weekdays = nextInt(0, 128),
			monthWeek = nextInt(-1, 5),
			weekStart = DayOfWeek.entries.random(this),
			untilDate = if (nextBoolean()) null else start.plusDays(nextLong(0, 2000)),
			maxOccurrences = if (nextBoolean()) null else nextInt(1, 30),
		)
	}


	/**
	 * For random events, the dates are exactly the days that match the rule, from the start date up to
	 * the until date or the count, with none missing.
	 */
	@Test
	fun datesAreExactlyTheDaysMatchingTheRule() {
		val limit = 20

		for (seed in 0 until 500) {
			val e = Random(seed).event()
			val generated = e.firstDates(limit)

			fun report(problem: String): Nothing = fail("Seed $seed: $problem\nEvent: $e\nDates: $generated")

			if (generated.zipWithNext().any { (a, b) -> !a.isBefore(b) }) report("not strictly ascending")
			e.untilDate?.let { until -> if (generated.any { it.isAfter(until) }) report("after the until date") }
			e.maxOccurrences?.let { max -> if (generated.size > max) report("more than $max dates") }

			// walk every day up to the last date (or the until date, when there are no dates at all)
			val last = generated.lastOrNull() ?: e.untilDate ?: continue
			val expected = generateSequence(e.startDate) { it.plusDays(1) }
				.takeWhile { !it.isAfter(last) }
				.filter { matches(e, it) }
				.take(minOf(limit, e.maxOccurrences ?: limit))
				.toList()

			if (generated != expected) report("expected $expected")
		}
	}


	/** Events as the form makes them start with an occurrence on their start date. */
	@Test
	fun firstDateIsTheStartDateForTidyEvents() {
		for (seed in 0 until 500) {
			val raw = Random(seed).event()
			val e = raw.copy(
				// the form moves the start to a selected weekday, and keeps monthWeek fitting the start
				weekdays = if (raw.weekdays and Event.dayBit(raw.startDate.dayOfWeek) == 0) 0 else raw.weekdays,
				monthWeek = MonthlyRepeatUnit.monthWeekFor(raw.startDate, raw.monthWeek),
			)
			assertEquals(e.startDate, EventRecurrence.dates(e).first(), "Seed $seed: $e")
		}
	}


	// ---------------------------------------------------------------- expand()

	private val from = date(2026, 3, 9)  // Monday
	private val to = date(2026, 3, 22)   // Sunday, two weeks later

	private fun expand(events: List<Event>, overrides: List<EventOverride> = emptyList()) =
		EventRecurrence.expand(events, overrides, from, to)


	@Test
	fun singleEventInRange() {
		val event = Event(id = 1, title = "Lunch", startDate = date(2026, 3, 10), startTime = LocalTime.of(12, 0), endTime = LocalTime.of(13, 0))
		val occurrences = expand(listOf(event))

		assertEquals(1, occurrences.size)
		with(occurrences[0]) {
			assertEquals(date(2026, 3, 10), this.date)
			assertEquals(date(2026, 3, 10), originalDate)
			assertEquals(0, dayIndex)
			assertEquals(1, dayCount)
			assertEquals(LocalTime.of(12, 0), startTime)
			assertEquals(false, recurring)
		}
	}


	@Test
	fun eventOutsideRangeIsLeftOut() {
		assertEquals(emptyList(), expand(listOf(Event(id = 1, title = "", startDate = date(2026, 3, 8)))))
		assertEquals(emptyList(), expand(listOf(Event(id = 1, title = "", startDate = date(2026, 3, 23)))))
	}


	@Test
	fun multiDayEventStartingBeforeRangeShowsItsLastDays() {
		val event = Event(id = 1, title = "Trip", startDate = date(2026, 3, 7), endDate = date(2026, 3, 10))
		val occurrences = expand(listOf(event))

		assertEquals(listOf(date(2026, 3, 9), date(2026, 3, 10)), occurrences.map { it.date })
		assertEquals(listOf(2, 3), occurrences.map { it.dayIndex })
		assertTrue(occurrences.all { it.dayCount == 4 && it.startDate == date(2026, 3, 7) && it.endDate == date(2026, 3, 10) })
	}


	@Test
	fun recurringEventHasOneOccurrencePerRepetition() {
		val event = Event(id = 1, title = "Gym", startDate = date(2026, 3, 2), freq = Freq.WEEKLY)
		val occurrences = expand(listOf(event))

		assertEquals(listOf(date(2026, 3, 9), date(2026, 3, 16)), occurrences.map { it.date })
		assertEquals(listOf(date(2026, 3, 9), date(2026, 3, 16)), occurrences.map { it.originalDate })
		assertTrue(occurrences.all { it.recurring })
	}


	@Test
	fun cancelledOccurrenceIsLeftOut() {
		val event = Event(id = 1, title = "Gym", startDate = date(2026, 3, 2), freq = Freq.WEEKLY)
		val cancelled = EventOverride(eventId = 1, originalDate = date(2026, 3, 9), cancelled = true)

		assertEquals(listOf(date(2026, 3, 16)), expand(listOf(event), listOf(cancelled)).map { it.date })
	}


	@Test
	fun movedOccurrenceIsShownOnItsNewDate() {
		val event = Event(id = 1, title = "Gym", startDate = date(2026, 3, 2), freq = Freq.WEEKLY)
		val moved = EventOverride(eventId = 1, originalDate = date(2026, 3, 9), movedStartDate = date(2026, 3, 11), movedEndDate = date(2026, 3, 11))
		val occurrences = expand(listOf(event), listOf(moved))

		assertEquals(listOf(date(2026, 3, 11), date(2026, 3, 16)), occurrences.map { it.date })
		assertEquals(date(2026, 3, 9), occurrences[0].originalDate)
	}


	@Test
	fun occurrenceMovedOutOfRangeIsLeftOut() {
		val event = Event(id = 1, title = "Gym", startDate = date(2026, 3, 2), freq = Freq.WEEKLY)
		val moved = EventOverride(eventId = 1, originalDate = date(2026, 3, 16), movedStartDate = date(2026, 3, 25), movedEndDate = date(2026, 3, 25))

		assertEquals(listOf(date(2026, 3, 9)), expand(listOf(event), listOf(moved)).map { it.date })
	}


	@Test
	fun occurrenceMovedIntoRangeIsShown() {
		val event = Event(id = 1, title = "Gym", startDate = date(2026, 3, 2), freq = Freq.WEEKLY)
		// the occurrence of 23 March, just after the range, moved to 20 March
		val moved = EventOverride(eventId = 1, originalDate = date(2026, 3, 23), movedStartDate = date(2026, 3, 20), movedEndDate = date(2026, 3, 20))
		val occurrences = expand(listOf(event), listOf(moved))

		assertEquals(listOf(date(2026, 3, 9), date(2026, 3, 16), date(2026, 3, 20)), occurrences.map { it.date })
		assertEquals(date(2026, 3, 23), occurrences[2].originalDate)
	}


	@Test
	fun overrideChangesOneOccurrence() {
		val event = Event(
			id = 1, title = "Gym", startDate = date(2026, 3, 2), freq = Freq.WEEKLY,
			startTime = LocalTime.of(18, 0), endTime = LocalTime.of(19, 0), reminders = listOf(15),
		)
		val changed = EventOverride(eventId = 1, originalDate = date(2026, 3, 9), title = "Pool", startTime = LocalTime.of(7, 0), reminders = emptyList())
		val (first, second) = expand(listOf(event), listOf(changed))

		assertEquals("Pool", first.title)
		assertEquals(LocalTime.of(7, 0), first.startTime)
		assertEquals(LocalTime.of(19, 0), first.endTime)  // not overridden
		assertEquals(emptyList(), first.reminders)         // empty list = no reminders

		assertEquals("Gym", second.title)
		assertEquals(LocalTime.of(18, 0), second.startTime)
		assertEquals(listOf(15), second.reminders)
	}


	@Test
	fun overrideCanMakeOccurrenceAllDay() {
		val event = Event(id = 1, title = "Gym", startDate = date(2026, 3, 9), startTime = LocalTime.of(18, 0), endTime = LocalTime.of(19, 0))
		val allDay = EventOverride(eventId = 1, originalDate = date(2026, 3, 9), allDay = true)
		val occurrence = expand(listOf(event), listOf(allDay)).single()

		assertTrue(occurrence.allDay)
		assertEquals(null, occurrence.endTime)
	}


	@Test
	fun occurrencesOfADayAreSorted() {
		val day = date(2026, 3, 10)
		val events = listOf(
			Event(id = 1, title = "B late", startDate = day, startTime = LocalTime.of(15, 0)),
			Event(id = 2, title = "A early", startDate = day, startTime = LocalTime.of(9, 0)),
			Event(id = 3, title = "Z all day", startDate = day),
			Event(id = 4, title = "Night shift", startDate = day.minusDays(1), endDate = day, startTime = LocalTime.of(22, 0), endTime = LocalTime.of(6, 0)),
			Event(id = 5, title = "A all day", startDate = day),
		)
		val titles = expand(events).filter { it.date == day }.map { it.title }

		// all-day and continuing events first, then by start time, then by title
		assertEquals(listOf("A all day", "Z all day", "Night shift", "A early", "B late"), titles)
	}
}
