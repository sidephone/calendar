package com.sidephone.calendar

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import com.sidephone.calendar.db.AppDatabase_AutoMigration_2_3_Impl
import kotlinx.coroutines.runBlocking
import java.lang.reflect.Proxy
import java.time.DayOfWeek
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A connection that only records the SQL it is asked to run, so migrations can be checked on the
 * JVM, without a device or a native SQLite. Statements do nothing and return no rows.
 */
private class RecordingConnection {
	val sql = mutableListOf<String>()

	private val statement = Proxy.newProxyInstance(
		SQLiteStatement::class.java.classLoader, arrayOf(SQLiteStatement::class.java)
	) { _, method, _ -> if (method.returnType == Boolean::class.javaPrimitiveType) false else null } as SQLiteStatement

	val connection = Proxy.newProxyInstance(
		SQLiteConnection::class.java.classLoader, arrayOf(SQLiteConnection::class.java)
	) { _, method, args ->
		when (method.name) {
			"prepare" -> statement.also { sql += args[0] as String }
			else -> if (method.returnType == Boolean::class.javaPrimitiveType) false else null
		}
	} as SQLiteConnection
}


class DatabaseMigrationTest {
	/**
	 * Events stored before the week start existed must keep their dates, so they get Monday, the week
	 * start their recurrence was always calculated with.
	 */
	@Test
	fun migrationFrom2To3GivesExistingEventsMondayAsWeekStart() {
		val db = RecordingConnection()
		runBlocking { AppDatabase_AutoMigration_2_3_Impl().migrate(db.connection) }

		assertEquals(1, db.sql.size, "statements: ${db.sql}")
		val (statement, default) = Regex("""ALTER TABLE `Event` ADD COLUMN `weekStart` TEXT NOT NULL DEFAULT '(\w+)'""")
			.matchEntire(db.sql[0])?.let { it.value to it.groupValues[1] }
			?: error("unexpected migration: ${db.sql[0]}")

		// Room stores enums by name, so the default must be one that reads back as Monday
		assertEquals(DayOfWeek.MONDAY, DayOfWeek.valueOf(default), statement)
	}
}
