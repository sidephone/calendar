package com.sidephone.calendar.ui.screens.event.form.util

import com.sidephone.calendar.Settings
import com.sidephone.calendar.db.Event
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.MonthlyRepeatUnit
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.RepeatUnit
import com.sidephone.calendar.ui.screens.event.form.components.more.repeat.end.RepeatEndUnit
import com.sidephone.calendar.ui.screens.event.form.components.reminder.ReminderUnit
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/*
 * What happens to the event when the user changes a form field. These functions are free of
 * Compose and Android, so they can be tested on the JVM. The form components only call them.
 */


/**
 * The start time field changed. [end] is the end time the form shows (the form's local state is the
 * source of truth, `event.endTime` may lag behind). On single-day events, the end is pushed forward
 * so it never comes before the start.
 */
fun applyStartTime(event: Event, end: LocalTime, hour: Int, minute: Int): Event {
	var start = LocalTime.of(hour, minute)
	var newEnd = end

	if (event.endDate == event.startDate && hour == 23) {
		if (minute == 59) {
			start = LocalTime.of(23, 58)
			newEnd = LocalTime.of(23, 59)
		} else if (newEnd.isBefore(start)) {
			newEnd = LocalTime.of(23, 59)
		}
	} else if (event.endDate == event.startDate && newEnd.isBefore(start)) {
		newEnd = start.plusHours(1)
	}

	return event.copy(startTime = start, endTime = newEnd)
}


/**
 * [start] is the start time the form shows. On single-day events, an end before the start is
 * pushed forward.
 */
fun applyEndTime(event: Event, start: LocalTime, hour: Int, minute: Int): Event {
	var newStart = start
	var end = LocalTime.of(hour, minute)

	if (event.startDate == event.endDate && newStart.hour == 23 && end.isBefore(newStart)) {
		if (newStart.minute == 59) {
			newStart = LocalTime.of(23, 58)
		}
		end = newStart.plusMinutes(1)
	} else if (event.startDate == event.endDate && end.isBefore(newStart)) {
		end = newStart.plusHours(1)
	}

	return event.copy(startTime = newStart, endTime = end)
}


/**
 * The default times of an event starting on [startDate], for [Settings.EVENT_DEFAULT_DURATION].
 *
 * Today ([now]'s date): from the first multiple of [Settings.EVENT_DEFAULT_START_STEP] (round hour
 * or half past) that is at least [Settings.EVENT_DEFAULT_START_MIN_AHEAD] minutes after the current
 * minute (seconds do not count). From [Settings.EVENT_DEFAULT_START_LATE_FROM] on, or when that would
 * be midnight or later, the start is [Settings.EVENT_DEFAULT_START_LATEST].
 *
 * Any other day, past or future: from [Settings.EVENT_DEFAULT_START_OTHER_DAY].
 *
 * When the end is past midnight, it comes before the start: the event ends on the next day.
 */
fun defaultTimes(startDate: LocalDate, now: LocalDateTime): Pair<LocalTime, LocalTime> {
	val start =
		if (startDate == now.toLocalDate()) defaultStartToday(now.toLocalTime())
		else Settings.EVENT_DEFAULT_START_OTHER_DAY

	return start to start.plusMinutes(Settings.EVENT_DEFAULT_DURATION)
}


private fun defaultStartToday(now: LocalTime): LocalTime {
	val step = Settings.EVENT_DEFAULT_START_STEP
	val earliest = now.hour * 60 + now.minute + Settings.EVENT_DEFAULT_START_MIN_AHEAD
	val roundedUp = (earliest + step - 1) / step * step

	return if (!now.isBefore(Settings.EVENT_DEFAULT_START_LATE_FROM) || roundedUp >= 24 * 60) Settings.EVENT_DEFAULT_START_LATEST
		else LocalTime.MIN.plusMinutes(roundedUp.toLong())
}


/**
 * Gives the event the default times for its start date at [now] (see [defaultTimes]). When the end
 * is past midnight, the event ends on the next day, unless it already ends later.
 */
fun applyDefaultTimes(event: Event, now: LocalDateTime): Event {
	val (start, end) = defaultTimes(event.startDate, now)
	val overnight = end.isBefore(start) && event.endDate == event.startDate

	return event.copy(
		startTime = start,
		endTime = end,
		endDate = if (overnight) event.startDate.plusDays(1) else event.endDate,
	)
}


/**
 * [start] and [end] are the times the form shows when all-day is off.
 *
 * When switching to a timed event: if the user has not set any times yet, the event gets the default
 * times for [defaultTimesAt], the current time. Otherwise, it gets the times the user set before.
 * The end date may have changed in the meantime, so the end time is corrected the same way as in
 * the end time field.
 */
fun applyAllDay(event: Event, allDay: Boolean, start: LocalTime, end: LocalTime, defaultTimesAt: LocalDateTime? = null): Event =
	when {
		allDay -> event.copy(startTime = null, endTime = null)
		defaultTimesAt != null -> applyDefaultTimes(event, defaultTimesAt)
		else -> applyEndTime(event, start, end.hour, end.minute)
	}


/**
 * The end date field changed, with raw (possibly incomplete or out of range) input.
 * Returns the new event and whether its end date is too far after the start (more than
 * [Settings.EVENT_DAYS_MAX] days), which the form reports as an error.
 */
fun applyEndDate(event: Event, day: Int, month: Int, year: Int): Pair<Event, Boolean> {
	val start = event.startDate
	val maxEnd = start.plusDays(Settings.EVENT_DAYS_MAX)

	var end = normalizeDate(day, month, year, notBefore = start)

	// an overnight event can not end on the day it starts
	if (event.startTime != null && event.endTime != null && event.endTime.isBefore(event.startTime) && !end.isAfter(start)) {
		end = start.plusDays(1)
	}

	return Pair(event.copy(endDate = end), end.isAfter(maxEnd))
}


/**
 * A weekly repeat day was turned on or off. The start date moves to the first selected day, and the
 * end date moves with it. Returns null when the change is not allowed (no days would be selected).
 */
fun applyWeeklyRepeatDay(event: Event, day: DayOfWeek, on: Boolean): Event? {
	val (newMask, first, endDate) = event.toggleWeeklyRepeatDay(day, on) ?: return null

	return event.copy(
		weekdays = newMask,
		startDate = first,
		endDate = endDate,
		monthWeek = MonthlyRepeatUnit.monthWeekFor(first, event.monthWeek),
		untilDate = event.untilDate?.coerceAtLeast(endDate),
	)
}


/** "Add reminder" was pressed: a new reminder with the default time is appended. */
fun addReminder(event: Event): Event =
	event.copy(reminders = event.reminders + Settings.REMINDER_DEFAULT)


/** The reminder at [index] was deleted. */
fun removeReminder(event: Event, index: Int): Event =
	event.copy(reminders = event.reminders.toMutableList().apply { removeAt(index) })


/** The reminder at [index] was changed to [minutes] before the start. */
fun applyReminder(event: Event, index: Int, minutes: Int): Event =
	event.copy(reminders = event.reminders.toMutableList().apply { set(index, minutes) })


/** The largest amount a reminder field accepts in [unit]. */
internal fun reminderMaxAmount(unit: ReminderUnit): Int = Settings.REMINDER_MAX_MINUTES / unit.factor


/** The amount a reminder field shows for [minutes] in [unit]. */
internal fun reminderAmount(minutes: Int, unit: ReminderUnit): Int =
	(minutes / unit.factor).coerceIn(0, reminderMaxAmount(unit))


/** The amount in a reminder field was set to [amount] of [unit]. Returns the reminder in minutes. */
internal fun reminderMinutes(amount: Int, unit: ReminderUnit): Int =
	amount.coerceIn(0, reminderMaxAmount(unit)) * unit.factor


/**
 * The unit of a reminder field changed from [oldUnit] to [newUnit]. The amount shown is kept, except
 * that it is never 0 ("0 minutes before"). "At event" is always 0. Returns the reminder in minutes.
 */
internal fun reminderMinutesForUnit(minutes: Int, oldUnit: ReminderUnit, newUnit: ReminderUnit): Int {
	if (newUnit == ReminderUnit.AT_EVENT) return 0

	val amount = reminderAmount(minutes, oldUnit)
	return reminderMinutes(if (amount == 0) 1 else amount, newUnit)
}


/**
 * The "repeat every N" field changed. Event requires interval >= 1, so 0 becomes 1. When that keeps
 * the value the event already had, the digit field re-syncs its text to it.
 */
fun applyRepeatInterval(event: Event, interval: Int): Event =
	event.copy(interval = interval.coerceAtLeast(1))


/**
 * A repeat unit was selected (days, weeks, ... or "does not repeat"). The interval shown is kept.
 * "Does not repeat" resets the interval, so no stale "every 5" survives, and the repeat end.
 */
internal fun applyRepeatUnit(event: Event, unit: RepeatUnit): Event {
	val none = unit == RepeatUnit.NONE

	return event.copy(
		freq = unit.frequency,
		interval = if (none) 1 else event.interval.coerceIn(1, Settings.REPEAT_MAX),
		maxOccurrences = if (none) null else event.maxOccurrences,
		untilDate = if (none) null else event.untilDate,
	)
}


/** The repeat end type was selected: never, on a date (by default the end date), or after N times. */
internal fun applyRepeatEnd(event: Event, endType: RepeatEndUnit): Event = when (endType) {
	RepeatEndUnit.NEVER -> event.copy(untilDate = null, maxOccurrences = null)
	RepeatEndUnit.ON_DATE -> event.copy(untilDate = event.untilDate ?: event.endDate, maxOccurrences = null)
	RepeatEndUnit.AFTER_N -> event.copy(untilDate = null, maxOccurrences = event.maxOccurrences ?: 1)
}


/** The repeat end date changed, with raw input. It can not be before the end of the first occurrence. */
fun applyRepeatEndDate(event: Event, day: Int, month: Int, year: Int): Event =
	event.copy(maxOccurrences = null, untilDate = normalizeDate(day, month, year, notBefore = event.endDate))


/** The "repeat N times" field changed. The count is kept within 1..[Settings.REPEAT_MAX]. */
fun applyRepeatCount(event: Event, count: Int): Event =
	event.copy(maxOccurrences = count.coerceIn(1, Settings.REPEAT_MAX), untilDate = null)


/** A monthly repeat option was selected: "on the 15th", "on the third Friday", "on the last Friday". */
fun applyMonthlyRepeatDay(event: Event, monthWeek: Int): Event = event.copy(monthWeek = monthWeek)


/**
 * Makes the monthly repeat rule fit the start date again, keeping its kind: "by date" stays "by date",
 * "Nth weekday" follows the date, "last weekday" stays as long as the date is in the last week of the
 * month. For example, "third Friday" with a start date on the 1st becomes "first Friday".
 */
fun repairMonthWeek(event: Event): Event =
	event.copy(monthWeek = MonthlyRepeatUnit.monthWeekFor(event.startDate, event.monthWeek))


/**
 * Whether the event can be saved: it has a title (not only spaces), and its end date is not too far
 * after the start. Further checks, such as reminders in the past, happen when save is pressed.
 */
fun canSave(event: Event, endDateTooFarInFuture: Boolean): Boolean =
	event.title.isNotBlank() && !endDateTooFarInFuture
