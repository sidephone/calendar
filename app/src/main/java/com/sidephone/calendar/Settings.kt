package com.sidephone.calendar

import android.content.Context
import androidx.core.content.edit
import com.sidephone.calendar.input.Keypad
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class Settings(context: Context) {
	companion object {
		const val EVENT_DAYS_MAX = 14L // prevents filling up the database with too long events

		// Default times of a new event, for EVENT_DEFAULT_DURATION. Today: from the first multiple of
		// EVENT_DEFAULT_START_STEP that is at least EVENT_DEFAULT_START_MIN_AHEAD in the future; from
		// EVENT_DEFAULT_START_LATE_FROM on (or when the start would be midnight), at EVENT_DEFAULT_START_LATEST.
		// Other days: at EVENT_DEFAULT_START_OTHER_DAY.
		const val EVENT_DEFAULT_DURATION = 60L // minutes
		val EVENT_DEFAULT_START_OTHER_DAY: LocalTime = LocalTime.of(9, 0)
		const val EVENT_DEFAULT_START_MIN_AHEAD = 35 // minutes
		const val EVENT_DEFAULT_START_STEP = 30 // minutes: round hours and half past
		val EVENT_DEFAULT_START_LATE_FROM: LocalTime = LocalTime.of(23, 30)
		val EVENT_DEFAULT_START_LATEST: LocalTime = LocalTime.of(23, 59)

		val REMINDER_CATCH_UP_LIMIT: Duration = Duration.ofHours(12) // reminders older than this are not shown late
		const val REMINDER_DEFAULT = 15 // minutes before
		const val REMINDER_EARLY_TOLERANCE = 5L // seconds
		const val REMINDER_MAX_DAYS = 30
		const val REMINDER_MAX_MINUTES = REMINDER_MAX_DAYS * 24 * 60

		const val REPEAT_MAX = 999

		const val YEAR_MAX = 2100

		private const val PREFS_NAME = "SidephoneCalendarSettings"
		private const val LAST_NOTIFIED_KEY = "last_notified"
		private const val SCREEN_LAYOUT_KEY = "screen_layout"
	}

	private val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)


		var lastNotified: LocalDateTime =
		LocalDateTime
			.ofInstant(
				Instant.ofEpochMilli(sharedPreferences.getLong(LAST_NOTIFIED_KEY, 0L)),
				ZoneId.systemDefault()
			)
		set(value) {
			field = value
			sharedPreferences.edit {putLong(
				LAST_NOTIFIED_KEY,
				value.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
			)}
		}


	var tile =
		sharedPreferences
			.getInt(SCREEN_LAYOUT_KEY, Keypad.Layout.UNKNOWN.ordinal)
			.let { ordinal -> Keypad.Layout.entries.getOrElse(ordinal) { Keypad.Layout.UNKNOWN } }
		set(value) {
			field = value
			sharedPreferences.edit { putInt(SCREEN_LAYOUT_KEY, value.ordinal) }
		}
}
