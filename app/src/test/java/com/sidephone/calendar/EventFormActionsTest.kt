package com.sidephone.calendar

import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.MonthlyRepeatUnit
import com.sidephone.calendar.ui.screens.event.form.components.reminder.ReminderUnit
import com.sidephone.calendar.ui.screens.event.form.util.addReminder
import com.sidephone.calendar.ui.screens.event.form.util.applyAllDay
import com.sidephone.calendar.ui.screens.event.form.util.applyEndDate
import com.sidephone.calendar.ui.screens.event.form.util.applyEndTime
import com.sidephone.calendar.ui.screens.event.form.util.applyReminder
import com.sidephone.calendar.ui.screens.event.form.util.applyStartTime
import com.sidephone.calendar.ui.screens.event.form.util.applyWeeklyRepeatDay
import com.sidephone.calendar.ui.screens.event.form.util.reminderMaxAmount
import com.sidephone.calendar.ui.screens.event.form.util.reminderMinutes
import com.sidephone.calendar.ui.screens.event.form.util.reminderMinutesForUnit
import com.sidephone.calendar.ui.screens.event.form.util.removeReminder
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.fail

private const val SESSIONS = 2000
private const val ACTIONS_PER_SESSION = 60

private val FIRST_START_DATE = LocalDate.of(2000, 1, 1)
private val LAST_START_DATE = LocalDate.of(Settings.YEAR_MAX, 12, 31)


/**
 * Mirrors the state EventForm keeps: the event draft, plus the all-day switch and the times shown in
 * the time fields, which survive while the event is all-day, and the unit each reminder field shows.
 */
private class FormSimulator(startDate: LocalDate) {
	var event = Event(title = "", startDate = startDate, monthWeek = MonthlyRepeatUnit.monthWeekFor(startDate, 0))
	var isAllDay = true
	var start: LocalTime = LocalTime.of(9, 0)
	var end: LocalTime = LocalTime.of(10, 0)
	val reminderUnits = mutableListOf<ReminderUnit>()

	fun setStartTime(hour: Int, minute: Int) = syncTimes(applyStartTime(event, end, hour, minute))

	fun setEndTime(hour: Int, minute: Int) = syncTimes(applyEndTime(event, start, hour, minute))

	fun toggleAllDay() {
		syncTimes(applyAllDay(event, !isAllDay, start, end))
		isAllDay = !isAllDay
	}

	fun setEndDate(day: Int, month: Int, year: Int) {
		event = applyEndDate(event, day, month, year).first
	}

	fun toggleWeeklyRepeatDay(day: DayOfWeek, on: Boolean) {
		applyWeeklyRepeatDay(event, day, on)?.let { event = it }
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

		actions += { "all day = ${!isAllDay}" to { toggleAllDay() } }

		actions += {
			val (d, m, y) = Triple(rnd.rawDay(), rnd.rawMonth(), rnd.rawYear(event.startDate.year))
			"end date = $d/$m/$y" to { setEndDate(d, m, y) }
		}

		actions += {
			val day = DayOfWeek.of(rnd.nextInt(1, 8))
			val on = rnd.nextBoolean()
			"weekly repeat $day = $on" to { toggleWeeklyRepeatDay(day, on) }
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


	/** Random input must never break any of the require() rules in Event. */
	@Test
	fun randomInputAlwaysProducesValidEvent() {
		val dateRange = LAST_START_DATE.toEpochDay() - FIRST_START_DATE.toEpochDay()

		for (seed in 0 until SESSIONS) {
			val rnd = Random(seed)
			val startDate = FIRST_START_DATE.plusDays(rnd.nextLong(dateRange + 1))
			val form = FormSimulator(startDate)
			val log = mutableListOf("new event on $startDate")

			repeat(ACTIONS_PER_SESSION) {
				val (description, action) = form.randomAction(rnd)
				log += description
				try {
					action()
				} catch (e: IllegalArgumentException) {
					fail(
						"Seed $seed: ${e.message}\n" +
						"Last valid event: ${form.event}\n" +
						"Actions (the last one failed):\n  ${log.joinToString("\n  ")}",
						e
					)
				}
			}
		}
	}


	@Test
	fun turningOffAllDayAfterShorteningOvernightEventPushesEndTime() {
		val form = FormSimulator(LocalDate.of(2026, 3, 10))
		form.toggleAllDay() // 09:00 - 10:00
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
}
