package com.sidephone.calendar.db

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.sidephone.calendar.Settings
import com.sidephone.calendar.core.events.EventRecurrence
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields
import java.util.Locale

/**
 * A base event. For recurring events this describes the FIRST occurrence;
 * every other occurrence has the same length (endDate - startDate days).
 *
 * - startTime == null  -> all-day event. endDate is INCLUSIVE (Mon..Fri = start Mon, end Fri).
 *                         endTime is ignored.
 * - startTime != null  -> timed event. It ends on endDate at endTime (endTime may be null = unspecified).
 *                         Overnight: startDate = D, endDate = D+1, endTime < startTime is fine.
 */
@Entity(indices = [Index("startDate"), Index("freq")])
data class Event(
	@PrimaryKey(autoGenerate = true) val id: Long = 0,
	val title: String,
	val description: String = "",
	val address: String? = null,
	val startDate: LocalDate,
	val startTime: LocalTime? = null,
	val endDate: LocalDate = startDate,
	val endTime: LocalTime? = null,
	val freq: EventRecurrence.Freq = EventRecurrence.Freq.NONE,
	val interval: Int = 1, // every N days/weeks/months/years
	val weekdays: Int = 0, // WEEKLY only: bit 0 = Mon ... bit 6 = Sun; 0 = weekday of startDate
	@ColumnInfo(defaultValue = "0") val monthWeek: Int = 0,   // MONTHLY only: 0 = same day of month; 1..4 = nth weekday; -1 = last weekday
	// WEEKLY only: the first day of the week, which decides which weeks "every N weeks" counts (as
	// WKST in iCalendar). Set from the locale when the event is created, and then never changed, so a
	// later change of the locale does not move the occurrences. Events from before it existed: Monday.
	@ColumnInfo(defaultValue = "MONDAY") val weekStart: DayOfWeek = DayOfWeek.MONDAY,
	val untilDate: LocalDate? = null, // last allowed START date of an occurrence
	val maxOccurrences: Int? = null,
	val reminders: List<Int> = emptyList(), // minutes before start; applies to every occurrence
) {
	companion object {
		// Bit of [day] in Event.weekdays: bit 0 = Monday ... bit 6 = Sunday.
		fun dayBit(day: DayOfWeek): Int = 1 shl (day.value - 1)

		/**
		 * A blank event on [startDate], the day selected in the calendar. Its week starts as in
		 * [locale], the same order the weekday chips are shown in. Stored events keep the week start
		 * they were created with, even if the locale changes later.
		 */
		fun create(startDate: LocalDate, locale: Locale): Event = Event(
			title = "",
			startDate = startDate,
			weekStart = WeekFields.of(locale).firstDayOfWeek,
		)
	}


	// Length of the event in days, minus one (0 = single day)
	val spanDays: Long get() = ChronoUnit.DAYS.between(startDate, endDate)


	// When the (first occurrence of the) event starts. All-day events start at 00:00.
	val start: LocalDateTime get() = startDate.atTime(startTime ?: LocalTime.MIDNIGHT)


	init {
		require(!endDate.isBefore(startDate)) { "endDate must not be before startDate" }
		require(interval >= 1) { "interval must be >= 1" }
		require(maxOccurrences == null || maxOccurrences >= 1) { "maxOccurrences must be >= 1" }
		if (freq == EventRecurrence.Freq.WEEKLY) {
			require(weekdays in 0..0b1111111) { "weekdays must use bits 0..6" }
		}
		if (freq == EventRecurrence.Freq.MONTHLY) {
			require(monthWeek in -1..4) { "monthWeek must be between -1 and 4" }
		}
		if (startTime != null && endTime != null && endDate == startDate) {
			require(!endTime.isBefore(startTime)) { "endTime must not be before startTime on the same day" }
		}
		require(reminders.all { it in 0..Settings.REMINDER_MAX_MINUTES }) { "reminder out of range" }
	}



	fun toggleWeeklyRepeatDay(day: DayOfWeek, on: Boolean): Triple<Int, LocalDate, LocalDate>? {
		// if editing for the first time, preserve the "today" selection (weekdays == 0), instead of
		// overriding it with the first day the user clicks
		val currentMask = if (weekdays == 0) dayBit(startDate.dayOfWeek) else weekdays

		val newMask =
			if (on) currentMask or dayBit(day)
			else currentMask and dayBit(day).inv()

		val first = generateSequence(startDate) { it.plusDays(1) }
			.take(7)
			.firstOrNull { newMask and dayBit(it.dayOfWeek) != 0 }

		if (first == null) return null

		// startDate moved forward to the first selected weekday (on or after it)
		// endDate moves by the same amount so the length of the event is kept
		val shift = ChronoUnit.DAYS.between(startDate, first)
		return Triple(newMask, first, endDate.plusDays(shift))
	}


	fun weeklyRepeatDaySelected(day: DayOfWeek): Boolean {
		// 0 means "same weekday as startDate" in the recurrence code, so show it that way
		val mask = if (weekdays == 0) dayBit(startDate.dayOfWeek) else weekdays
		return mask and dayBit(day) != 0
	}
}
