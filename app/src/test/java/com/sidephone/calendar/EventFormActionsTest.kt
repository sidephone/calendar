package com.sidephone.calendar

import com.sidephone.calendar.core.events.EventRecurrence
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.MonthlyRepeatUnit
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.RepeatUnit
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.end.RepeatEndUnit
import com.sidephone.calendar.ui.screens.event.form.components.reminder.ReminderUnit
import com.sidephone.calendar.ui.screens.event.form.util.addReminder
import com.sidephone.calendar.ui.screens.event.form.util.applyAllDay
import com.sidephone.calendar.ui.screens.event.form.util.applyDefaultTimes
import com.sidephone.calendar.ui.screens.event.form.util.applyEndDate
import com.sidephone.calendar.ui.screens.event.form.util.applyEndTime
import com.sidephone.calendar.ui.screens.event.form.util.applyMonthlyRepeatDay
import com.sidephone.calendar.ui.screens.event.form.util.applyReminder
import com.sidephone.calendar.ui.screens.event.form.util.applyRepeatCount
import com.sidephone.calendar.ui.screens.event.form.util.applyRepeatEnd
import com.sidephone.calendar.ui.screens.event.form.util.applyRepeatEndDate
import com.sidephone.calendar.ui.screens.event.form.util.applyRepeatInterval
import com.sidephone.calendar.ui.screens.event.form.util.applyRepeatUnit
import com.sidephone.calendar.ui.screens.event.form.util.applyStartTime
import com.sidephone.calendar.ui.screens.event.form.util.applyWeeklyRepeatDay
import com.sidephone.calendar.ui.screens.event.form.util.canSave
import com.sidephone.calendar.ui.screens.event.form.util.defaultTimes
import com.sidephone.calendar.ui.screens.event.form.util.reminderMaxAmount
import com.sidephone.calendar.ui.screens.event.form.util.reminderMinutes
import com.sidephone.calendar.ui.screens.event.form.util.reminderMinutesForUnit
import com.sidephone.calendar.ui.screens.event.form.util.removeReminder
import com.sidephone.calendar.ui.screens.event.form.util.repairMonthWeek
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.fail

private const val SESSIONS = 2000
private const val ACTIONS_PER_SESSION = 60

private val FIRST_START_DATE = LocalDate.of(2000, 1, 1)
private val LAST_START_DATE = LocalDate.of(Settings.YEAR_MAX, 12, 31)

// "today" in the tests of the default times
private val DAY = LocalDate.of(2026, 3, 10)

private fun defaultTimesToday(now: LocalTime) = defaultTimes(DAY, DAY.atTime(now))

// titles a user may type: blank ones (spaces, tab, no-break space) and real ones
private val TITLES = listOf("", " ", "   ", "\t", "\u00A0", "Lunch", " Lunch ", "Ден на мама")


/**
 * Mirrors the state EventForm keeps: the event draft, plus the all-day switch and the times shown in
 * the time fields, which survive while the event is all-day, and the unit each reminder field shows.
 */
private class FormSimulator(
	startDate: LocalDate,
	monthWeek: Int = MonthlyRepeatUnit.monthWeekFor(startDate, 0),
	/** The current date and time, for the default times. By default, the event is for today. */
	val now: LocalDateTime = startDate.atTime(8, 10),
) {
	var event = Event(title = "", startDate = startDate, monthWeek = monthWeek)
	var isAllDay = true
	var useDefaultTimes = true
	var start: LocalTime = defaultTimes(startDate, now).first
	var end: LocalTime = defaultTimes(startDate, now).second
	val reminderUnits = mutableListOf<ReminderUnit>()
	var endDateTooFarInFuture = false

	fun setStartTime(hour: Int, minute: Int) {
		useDefaultTimes = false
		syncTimes(applyStartTime(event, end, hour, minute))
	}

	fun setEndTime(hour: Int, minute: Int) {
		useDefaultTimes = false
		syncTimes(applyEndTime(event, start, hour, minute))
	}

	fun toggleAllDay() {
		syncTimes(applyAllDay(event, !isAllDay, start, end, defaultTimesAt = if (useDefaultTimes) now else null))
		isAllDay = !isAllDay
	}

	fun setTitle(title: String) {
		event = event.copy(title = title)
	}

	fun setEndDate(day: Int, month: Int, year: Int) {
		val (updated, tooFar) = applyEndDate(event, day, month, year)
		event = updated
		endDateTooFarInFuture = tooFar
	}

	/** Whether the save button is enabled. */
	fun canSave() = canSave(event, endDateTooFarInFuture)

	fun toggleWeeklyRepeatDay(day: DayOfWeek, on: Boolean) {
		applyWeeklyRepeatDay(event, day, on)?.let { event = it }
	}

	fun selectRepeatUnit(unit: RepeatUnit) {
		event = applyRepeatUnit(event, unit)
	}

	fun setRepeatInterval(interval: Int) {
		event = applyRepeatInterval(event, interval)
	}

	fun selectRepeatEnd(endType: RepeatEndUnit) {
		event = applyRepeatEnd(event, endType)
	}

	fun setRepeatEndDate(day: Int, month: Int, year: Int) {
		event = applyRepeatEndDate(event, day, month, year)
	}

	fun setRepeatCount(count: Int) {
		event = applyRepeatCount(event, count)
	}

	/** The monthWeek values of the monthly options the form offers for the start date. */
	fun monthlyOptions(): List<Int> = MonthlyRepeatUnit.forDate(event.startDate, Locale.ROOT).map { it.monthWeek }

	fun selectMonthlyRepeatDay(monthWeek: Int) {
		event = applyMonthlyRepeatDay(event, monthWeek)
	}

	/**
	 * What drawing the form does after a change. For monthly events, FormDropDownMonthlyRepeatDays
	 * repairs monthWeek if it no longer fits the start date, and then looks up the option to show,
	 * which throws if there is none.
	 */
	fun recompose() {
		if (event.freq != EventRecurrence.Freq.MONTHLY) return

		event = repairMonthWeek(event)
		val options = monthlyOptions()
		if (event.monthWeek !in options) {
			throw NoSuchElementException("no monthly option for monthWeek ${event.monthWeek} on ${event.startDate}, options: $options")
		}
	}

	fun pressAddReminder() = syncReminders(addReminder(event))

	fun deleteReminder(index: Int) = syncReminders(removeReminder(event, index))

	fun typeReminderAmount(index: Int, amount: Int) = commitReminder(index, reminderMinutes(amount, reminderUnits[index]))

	fun selectReminderUnit(index: Int, unit: ReminderUnit) {
		val value = reminderMinutesForUnit(event.reminders[index], reminderUnits[index], unit)
		reminderUnits[index] = unit
		commitReminder(index, value)
	}

	private fun commitReminder(index: Int, minutes: Int) {
		if (minutes == 0) reminderUnits[index] = ReminderUnit.AT_EVENT
		syncReminders(applyReminder(event, index, minutes))
	}

	/**
	 * FormReminderField keeps its unit in remember(minutes), and Compose matches the fields by
	 * position: a field whose minutes changed derives its unit again, the others keep theirs.
	 */
	private fun syncReminders(updated: Event) {
		val old = event.reminders
		event = updated
		val units = updated.reminders.mapIndexed { i, minutes ->
			if (i < old.size && old[i] == minutes) reminderUnits[i] else ReminderUnit.from(minutes)
		}
		reminderUnits.clear()
		reminderUnits.addAll(units)
	}

	private fun syncTimes(updated: Event) {
		event = updated
		updated.startTime?.let { start = it }
		updated.endTime?.let { end = it }
	}
}


class EventFormActionsTest {
	/** Raw date input, including values the user may have only half-typed or mistyped. */
	private fun Random.rawDay() = if (nextInt(10) == 0) nextInt(0, 100) else nextInt(1, 32)
	private fun Random.rawMonth() = if (nextInt(10) == 0) nextInt(0, 100) else nextInt(1, 13)
	private fun Random.rawYear(around: Int) = when (nextInt(10)) {
		0 -> nextInt(0, 10000)
		1 -> nextInt(0, 100)
		else -> around + nextInt(-1, 2)
	}


	/** A raw number for the repeat fields: usually in range, sometimes 0 or more than the field takes. */
	private fun Random.rawRepeatNumber() = when (nextInt(3)) {
		0 -> nextInt(0, 10)
		1 -> nextInt(0, Settings.REPEAT_MAX + 1)
		else -> nextInt(0, 100_000)
	}


	/**
	 * A raw reminder amount. The digit field already limits it to the unit's maximum and number of
	 * digits, but larger values are sent too, to make sure the form does not rely on that.
	 */
	private fun Random.rawReminderAmount(unit: ReminderUnit) = when (nextInt(3)) {
		0 -> nextInt(0, 100)
		1 -> nextInt(0, reminderMaxAmount(unit) + 1)
		else -> nextInt(0, 100_000)
	}


	/**
	 * Picks one random user action, among those the form offers in its current state: its description,
	 * for the failure report, and the action itself.
	 */
	private fun FormSimulator.randomAction(rnd: Random): Pair<String, () -> Unit> {
		val actions = mutableListOf<() -> Pair<String, () -> Unit>>()

		// the time fields are only shown for timed events
		if (!isAllDay) {
			actions += {
				val (h, m) = rnd.nextInt(24) to rnd.nextInt(60)
				"start time = $h:$m" to { setStartTime(h, m) }
			}
			actions += {
				val (h, m) = rnd.nextInt(24) to rnd.nextInt(60)
				"end time = $h:$m" to { setEndTime(h, m) }
			}
		}

		actions += {
			val title = TITLES.random(rnd)
			"title = \"$title\"" to { setTitle(title) }
		}

		actions += { "all day = ${!isAllDay}" to { toggleAllDay() } }

		actions += {
			val (d, m, y) = Triple(rnd.rawDay(), rnd.rawMonth(), rnd.rawYear(event.startDate.year))
			"end date = $d/$m/$y" to { setEndDate(d, m, y) }
		}

		actions += {
			val unit = RepeatUnit.entries.random(rnd)
			"repeat unit = $unit" to { selectRepeatUnit(unit) }
		}

		// the rest of the repeat section is only shown for repeating events
		if (event.freq != EventRecurrence.Freq.NONE) {
			actions += {
				val interval = rnd.rawRepeatNumber()
				"repeat every $interval" to { setRepeatInterval(interval) }
			}
			actions += {
				val endType = RepeatEndUnit.entries.random(rnd)
				"repeat end = $endType" to { selectRepeatEnd(endType) }
			}

			when (RepeatEndUnit.from(event)) {
				RepeatEndUnit.ON_DATE -> actions += {
					val (d, m, y) = Triple(rnd.rawDay(), rnd.rawMonth(), rnd.rawYear(event.endDate.year))
					"repeat until $d/$m/$y" to { setRepeatEndDate(d, m, y) }
				}
				RepeatEndUnit.AFTER_N -> actions += {
					val count = rnd.rawRepeatNumber()
					"repeat $count times" to { setRepeatCount(count) }
				}
				RepeatEndUnit.NEVER -> {}
			}
		}

		if (event.freq == EventRecurrence.Freq.MONTHLY) {
			actions += {
				val monthWeek = monthlyOptions().random(rnd)
				"monthly repeat = $monthWeek" to { selectMonthlyRepeatDay(monthWeek) }
			}
		}

		if (event.freq == EventRecurrence.Freq.WEEKLY) {
			actions += {
				val day = DayOfWeek.of(rnd.nextInt(1, 8))
				val on = rnd.nextBoolean()
				"weekly repeat $day = $on" to { toggleWeeklyRepeatDay(day, on) }
			}
		}

		actions += { "add reminder" to { pressAddReminder() } }

		if (event.reminders.isNotEmpty()) {
			actions += {
				val i = rnd.nextInt(event.reminders.size)
				"delete reminder #$i" to { deleteReminder(i) }
			}
			actions += {
				val i = rnd.nextInt(event.reminders.size)
				val unit = ReminderUnit.entries.random(rnd)
				"reminder #$i unit = $unit" to { selectReminderUnit(i, unit) }
			}
		}

		// the amount field is hidden for "at event"
		val withAmount = reminderUnits.indices.filter { reminderUnits[it] != ReminderUnit.AT_EVENT }
		if (withAmount.isNotEmpty()) {
			actions += {
				val i = withAmount.random(rnd)
				val amount = rnd.rawReminderAmount(reminderUnits[i])
				"reminder #$i amount = $amount ${reminderUnits[i]}" to { typeReminderAmount(i, amount) }
			}
		}

		return actions.random(rnd)()
	}


	/**
	 * Random input must never break any of the require() rules in Event, or crash the form. All-day
	 * events never get times (so they start at 00:00), and the save button is enabled exactly when the
	 * event can be saved.
	 */
	@Test
	fun randomInputAlwaysProducesValidEvent() {
		val dateRange = LAST_START_DATE.toEpochDay() - FIRST_START_DATE.toEpochDay()

		for (seed in 0 until SESSIONS) {
			val rnd = Random(seed)
			val startDate = FIRST_START_DATE.plusDays(rnd.nextLong(dateRange + 1))
			// half of the sessions edit a stored event, whose monthWeek may not fit its start date
			val monthWeek = if (rnd.nextBoolean()) MonthlyRepeatUnit.monthWeekFor(startDate, 0) else rnd.nextInt(-1, 5)
			// Half of the sessions create an event for today, the rest for another day. A quarter happen
			// close to midnight, where today's default times end on the next day.
			val nowDate = if (rnd.nextBoolean()) startDate else startDate.plusDays(rnd.nextLong(-400, 400))
			val nowTime = if (rnd.nextInt(4) == 0) LocalTime.of(23, rnd.nextInt(60), rnd.nextInt(60))
				else LocalTime.ofSecondOfDay(rnd.nextLong(24 * 60 * 60))
			val now = nowDate.atTime(nowTime)
			val form = FormSimulator(startDate, monthWeek, now)
			val log = mutableListOf("event on $startDate, monthWeek = $monthWeek, now = $now")

			repeat(ACTIONS_PER_SESSION) {
				val (description, action) = form.randomAction(rnd)
				log += description

				fun report(problem: String, cause: Throwable? = null): Nothing = fail(
					"Seed $seed: $problem\n" +
					"Event: ${form.event}\n" +
					"Actions (the last one failed):\n  ${log.joinToString("\n  ")}",
					cause
				)

				try {
					action()
					form.recompose()
				} catch (e: RuntimeException) {
					report("the form crashed: $e", e)
				}

				// all-day events have no times, so they start at 00:00, whatever the default times are
				val event = form.event
				if (form.isAllDay != (event.startTime == null) || form.isAllDay != (event.endTime == null)) {
					report("all day = ${form.isAllDay}, but the event has times ${event.startTime} - ${event.endTime}")
				}
				if (form.isAllDay && event.start != event.startDate.atStartOfDay()) {
					report("all-day event starts at ${event.start}")
				}

				// the save button must follow the event, even though the form keeps the end date error apart
				val expected = event.title.isNotBlank() && !event.endDate.isAfter(event.startDate.plusDays(Settings.EVENT_DAYS_MAX))
				if (form.canSave() != expected) {
					report("save button enabled = ${form.canSave()}, expected $expected")
				}
			}
		}
	}


	@Test
	fun turningOffAllDayAfterShorteningOvernightEventPushesEndTime() {
		val form = FormSimulator(LocalDate.of(2026, 3, 10))
		form.toggleAllDay()
		form.setStartTime(9, 0) // 09:00 - 10:00, the default end
		form.setEndDate(11, 3, 2026)
		form.setEndTime(8, 0) // overnight, until 08:00 on the next day
		form.toggleAllDay()
		form.setEndDate(10, 3, 2026) // one day again
		form.toggleAllDay()

		assertEquals(LocalTime.of(9, 0), form.event.startTime)
		assertEquals(LocalTime.of(10, 0), form.event.endTime)
		assertEquals(LocalTime.of(10, 0), form.end) // and the end time field shows it
	}


	@Test
	fun reminderUnitChangeNeverLeavesZeroAmount() {
		assertEquals(60, reminderMinutesForUnit(0, ReminderUnit.AT_EVENT, ReminderUnit.HOURS))
		assertEquals(0, reminderMinutesForUnit(120, ReminderUnit.HOURS, ReminderUnit.AT_EVENT))
	}


	@Test
	fun reminderUnitChangeKeepsAmountWithinLimit() {
		// 2 hours -> 2 days
		assertEquals(2 * 24 * 60, reminderMinutesForUnit(120, ReminderUnit.HOURS, ReminderUnit.DAYS))
		// 45 minutes -> 45 days is too much, so the maximum
		assertEquals(Settings.REMINDER_MAX_MINUTES, reminderMinutesForUnit(45, ReminderUnit.MINUTES, ReminderUnit.DAYS))
	}


	@Test
	fun reminderAmountIsClampedToLimit() {
		assertEquals(Settings.REMINDER_MAX_MINUTES, reminderMinutes(99, ReminderUnit.DAYS))
		assertEquals(Settings.REMINDER_MAX_MINUTES, reminderMinutes(99_999, ReminderUnit.MINUTES))
		assertEquals(0, reminderMinutes(0, ReminderUnit.MINUTES))
	}


	@Test
	fun repeatIntervalIsAtLeastOne() {
		val event = Event(title = "", startDate = LocalDate.of(2026, 3, 10), freq = EventRecurrence.Freq.DAILY, interval = 3)
		assertEquals(1, applyRepeatInterval(event, 0).interval)
		assertEquals(5, applyRepeatInterval(event, 5).interval)
	}


	@Test
	fun repeatCountIsKeptInRange() {
		val event = Event(title = "", startDate = LocalDate.of(2026, 3, 10), freq = EventRecurrence.Freq.DAILY)
		assertEquals(1, applyRepeatCount(event, 0).maxOccurrences)
		assertEquals(Settings.REPEAT_MAX, applyRepeatCount(event, 99_999).maxOccurrences)
		assertEquals(null, applyRepeatCount(event.copy(untilDate = LocalDate.of(2026, 4, 1)), 5).untilDate)
	}


	@Test
	fun repeatEndAfterNStartsAtOne() {
		val event = Event(title = "", startDate = LocalDate.of(2026, 3, 10), freq = EventRecurrence.Freq.DAILY)
		assertEquals(1, applyRepeatEnd(event, RepeatEndUnit.AFTER_N).maxOccurrences)
		assertEquals(7, applyRepeatEnd(event.copy(maxOccurrences = 7), RepeatEndUnit.AFTER_N).maxOccurrences)
		assertEquals(null, applyRepeatEnd(event.copy(maxOccurrences = 7), RepeatEndUnit.NEVER).maxOccurrences)
	}


	@Test
	fun doesNotRepeatResetsIntervalAndRepeatEnd() {
		val event = Event(
			title = "",
			startDate = LocalDate.of(2026, 3, 10),
			freq = EventRecurrence.Freq.WEEKLY,
			interval = 3,
			maxOccurrences = 5,
		)
		val updated = applyRepeatUnit(event, RepeatUnit.NONE)

		assertEquals(EventRecurrence.Freq.NONE, updated.freq)
		assertEquals(1, updated.interval)
		assertEquals(null, updated.maxOccurrences)
		assertEquals(null, updated.untilDate)
	}


	@Test
	fun monthlyRepeatRuleIsRepairedToFitStartDate() {
		// Monday 2 March 2026 is the first Monday of the month, and not in its last week
		val event = Event(title = "", startDate = LocalDate.of(2026, 3, 2), freq = EventRecurrence.Freq.MONTHLY)

		assertEquals(0, repairMonthWeek(event.copy(monthWeek = 0)).monthWeek) // by date stays by date
		assertEquals(1, repairMonthWeek(event.copy(monthWeek = 3)).monthWeek) // third -> first Monday
		assertEquals(1, repairMonthWeek(event.copy(monthWeek = -1)).monthWeek) // not the last Monday any more

		// Tuesday 31 March 2026 is the last Tuesday, and its 5th, which is never offered
		val last = event.copy(startDate = LocalDate.of(2026, 3, 31), endDate = LocalDate.of(2026, 3, 31))
		assertEquals(-1, repairMonthWeek(last.copy(monthWeek = -1)).monthWeek)
		assertEquals(-1, repairMonthWeek(last.copy(monthWeek = 2)).monthWeek)
	}


	/** The monthly dropdown crashes if the repaired monthWeek is not one of its options. */
	@Test
	fun repairedMonthlyRepeatRuleIsAlwaysAnOption() {
		var date = LocalDate.of(2026, 1, 1)
		while (date.year < 2030) {
			val options = MonthlyRepeatUnit.forDate(date, Locale.ROOT).map { it.monthWeek }
			for (monthWeek in -1..4) {
				val repaired = MonthlyRepeatUnit.monthWeekFor(date, monthWeek)
				if (repaired !in options) fail("$date: monthWeek $monthWeek -> $repaired, options: $options")
			}
			date = date.plusDays(1)
		}
	}


	@Test
	fun eventWithoutTitleCanNotBeSaved() {
		val event = Event(title = "", startDate = LocalDate.of(2026, 3, 10))

		for (blank in listOf("", " ", "   ", "\t", "\n", "\u00A0")) {
			assertFalse(canSave(event.copy(title = blank), endDateTooFarInFuture = false), "title \"$blank\"")
		}
		assertTrue(canSave(event.copy(title = "Lunch"), endDateTooFarInFuture = false))
		assertTrue(canSave(event.copy(title = " Lunch "), endDateTooFarInFuture = false))
	}


	@Test
	fun eventEndingTooFarInFutureCanNotBeSaved() {
		val event = Event(title = "Holiday", startDate = LocalDate.of(2026, 3, 10))
		assertFalse(canSave(event, endDateTooFarInFuture = true))
	}


	@Test
	fun defaultStartTodayIsTheFirstRoundHourOrHalfPastAtLeast35MinutesAhead() {
		fun start(h: Int, m: Int, sec: Int = 0) = defaultTimesToday(LocalTime.of(h, m, sec)).first

		assertEquals(LocalTime.of(1, 0), start(0, 0))
		assertEquals(LocalTime.of(11, 0), start(10, 0))
		assertEquals(LocalTime.of(11, 0), start(10, 25)) // exactly 35 minutes
		assertEquals(LocalTime.of(11, 0), start(10, 25, 59)) // seconds do not count
		assertEquals(LocalTime.of(11, 30), start(10, 26))
		assertEquals(LocalTime.of(11, 30), start(10, 30))
		assertEquals(LocalTime.of(11, 30), start(10, 55))
		assertEquals(LocalTime.of(12, 0), start(10, 59)) // 11:00 and 11:30 are too close
		assertEquals(LocalTime.of(23, 30), start(22, 55))
	}


	@Test
	fun defaultStartTodayNeverReachesMidnight() {
		// from 22:56, the first time 35 minutes ahead would be 00:00, so it is 23:59, as from 23:30 on
		for (now in listOf(LocalTime.of(22, 56), LocalTime.of(23, 0), LocalTime.of(23, 29), LocalTime.of(23, 30), LocalTime.of(23, 45), LocalTime.of(23, 59, 59))) {
			assertEquals(LocalTime.of(23, 59) to LocalTime.of(0, 59), defaultTimesToday(now), "now = $now")
		}
	}


	/**
	 * At every minute of the day, today's default times follow the settings: the start is never in the
	 * past (at 23:59 it is now), and is a step at least the minimum ahead, unless it is the latest start.
	 */
	@Test
	fun defaultStartTodayIsNeverInThePast() {
		for (minute in 0 until 24 * 60) {
			val now = LocalTime.MIN.plusMinutes(minute.toLong())
			val (start, end) = defaultTimesToday(now)

			assertFalse(start.isBefore(now), "now = $now, start = $start")
			val latest = start == Settings.EVENT_DEFAULT_START_LATEST
			assertTrue(latest || minute + Settings.EVENT_DEFAULT_START_MIN_AHEAD <= start.hour * 60 + start.minute, "now = $now, start = $start")
			assertTrue(latest || (start.hour * 60 + start.minute) % Settings.EVENT_DEFAULT_START_STEP == 0, "now = $now, start = $start")
			assertEquals(start.plusMinutes(Settings.EVENT_DEFAULT_DURATION), end)
		}
	}


	@Test
	fun defaultEndIsOneHourLater() {
		assertEquals(LocalTime.of(11, 0) to LocalTime.of(12, 0), defaultTimesToday(LocalTime.of(10, 10)))
	}


	/** Only today's default times depend on the current time. Any other day: 09:00 - 10:00. */
	@Test
	fun defaultTimesOnOtherDaysAre9To10() {
		val nineToTen = LocalTime.of(9, 0) to LocalTime.of(10, 0)

		for (time in listOf(LocalTime.of(0, 0), LocalTime.of(10, 59), LocalTime.of(23, 45))) {
			assertEquals(nineToTen, defaultTimes(DAY.plusDays(1), DAY.atTime(time)), "tomorrow, now = $time")
			assertEquals(nineToTen, defaultTimes(DAY.plusDays(400), DAY.atTime(time)), "next year, now = $time")
			assertEquals(nineToTen, defaultTimes(DAY.minusDays(1), DAY.atTime(time)), "yesterday, now = $time")
		}
	}


	@Test
	fun defaultTimesTodayPastMidnightEndOnTheNextDay() {
		val event = Event(title = "", startDate = DAY)

		// 22:45 -> 23:30 - 00:30
		with(applyDefaultTimes(event, DAY.atTime(22, 45))) {
			assertEquals(LocalTime.of(23, 30), startTime)
			assertEquals(LocalTime.of(0, 30), endTime)
			assertEquals(DAY.plusDays(1), endDate)
		}

		// 23:40 -> 23:59 - 00:59
		with(applyDefaultTimes(event, DAY.atTime(23, 40))) {
			assertEquals(LocalTime.of(23, 59), startTime)
			assertEquals(LocalTime.of(0, 59), endTime)
			assertEquals(DAY.plusDays(1), endDate)
		}

		// up to 21:55 (22:30 - 23:30), the event stays on one day
		assertEquals(DAY, applyDefaultTimes(event, DAY.atTime(21, 55)).endDate)
		assertEquals(DAY.plusDays(1), applyDefaultTimes(event, DAY.atTime(21, 56)).endDate)
	}


	@Test
	fun lateAtNightEventForTomorrowGets9To10OnOneDay() {
		val tomorrow = Event(title = "", startDate = DAY.plusDays(1))
		with(applyDefaultTimes(tomorrow, DAY.atTime(23, 40))) {
			assertEquals(LocalTime.of(9, 0), startTime)
			assertEquals(LocalTime.of(10, 0), endTime)
			assertEquals(DAY.plusDays(1), endDate)
		}
	}


	@Test
	fun defaultTimesKeepALaterEndDate() {
		val event = Event(title = "", startDate = DAY, endDate = DAY.plusDays(3))
		assertEquals(DAY.plusDays(3), applyDefaultTimes(event, DAY.atTime(23, 40)).endDate)
		assertEquals(DAY.plusDays(3), applyDefaultTimes(event, DAY.atTime(10, 0)).endDate)
	}


	@Test
	fun turningOffAllDayOnAnotherDayGives9To10() {
		val form = FormSimulator(DAY.plusDays(5), now = DAY.atTime(14, 5))
		form.toggleAllDay()

		assertEquals(LocalTime.of(9, 0), form.event.startTime)
		assertEquals(LocalTime.of(10, 0), form.event.endTime)
	}


	@Test
	fun turningOffAllDayGivesDefaultTimesUntilTheUserSetsATime() {
		val form = FormSimulator(DAY, now = DAY.atTime(14, 5))

		form.toggleAllDay()
		assertEquals(LocalTime.of(15, 0), form.event.startTime)
		assertEquals(LocalTime.of(16, 0), form.event.endTime)

		// the user sets a time: from now on, switching all-day off brings back the user's times
		form.setEndTime(17, 0)
		form.toggleAllDay()
		form.toggleAllDay()
		assertEquals(LocalTime.of(15, 0), form.event.startTime)
		assertEquals(LocalTime.of(17, 0), form.event.endTime)
	}
}
