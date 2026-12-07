package com.jd.fitness

import android.database.Cursor
import androidx.sqlite.db.SupportSQLiteDatabase
import com.jd.fitness.data.local.FitnessDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.DriverManager

class DatabaseMigrationTest {

    @Test
    fun testMigration2To3PreservesUserDataAndRemovesAlcoholSmokingDefaults() {
        Class.forName("org.sqlite.JDBC")
        val conn = DriverManager.getConnection("jdbc:sqlite::memory:")
        conn.use {
            // 1. Create v2 tables matching FITNESS 1.2 schema
            conn.createStatement().use { st ->
                st.execute(
                    """
                    CREATE TABLE habits (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        category TEXT NOT NULL,
                        description TEXT NOT NULL DEFAULT '',
                        orderIndex INTEGER NOT NULL DEFAULT 0,
                        isDefault INTEGER NOT NULL DEFAULT 0,
                        isPrivate INTEGER NOT NULL DEFAULT 0,
                        isEnabled INTEGER NOT NULL DEFAULT 1,
                        isSkincareSpecific INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                st.execute(
                    """
                    CREATE TABLE habit_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        date TEXT NOT NULL,
                        habitId INTEGER NOT NULL,
                        isCompleted INTEGER NOT NULL DEFAULT 0,
                        notes TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
                st.execute(
                    """
                    CREATE TABLE fasting_sessions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        startTime INTEGER NOT NULL,
                        endTime INTEGER,
                        plannedStartTime INTEGER NOT NULL DEFAULT 0,
                        plannedEndTime INTEGER,
                        targetHours INTEGER NOT NULL DEFAULT 16,
                        isOMAD INTEGER NOT NULL DEFAULT 0,
                        state TEXT NOT NULL DEFAULT 'ACTIVE',
                        notes TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
                st.execute(
                    """
                    CREATE TABLE weight_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        weightKg REAL NOT NULL,
                        date TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        notes TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )

                // 2. Seed realistic v1.2 user data
                st.execute("INSERT INTO habits (id, title, category, orderIndex, isDefault) VALUES (1, 'Brush teeth daily', 'PERSONAL_CARE', 1, 1)")
                st.execute("INSERT INTO habits (id, title, category, orderIndex, isDefault) VALUES (11, 'No smoking', 'MINDSET', 11, 1)")
                st.execute("INSERT INTO habits (id, title, category, orderIndex, isDefault) VALUES (12, 'No alcohol', 'MINDSET', 12, 1)")
                st.execute("INSERT INTO habits (id, title, category, orderIndex, isDefault) VALUES (99, 'Custom Evening Walk', 'FITNESS', 14, 0)")

                st.execute("INSERT INTO habit_logs (date, habitId, isCompleted) VALUES ('2026-11-10', 1, 1)")
                st.execute("INSERT INTO habit_logs (date, habitId, isCompleted) VALUES ('2026-11-10', 11, 1)")
                st.execute("INSERT INTO habit_logs (date, habitId, isCompleted) VALUES ('2026-11-10', 12, 1)")
                st.execute("INSERT INTO habit_logs (date, habitId, isCompleted) VALUES ('2026-11-10', 99, 1)")

                // Completed fast + ongoing fast
                st.execute("INSERT INTO fasting_sessions (id, startTime, endTime, plannedStartTime, targetHours, state, notes) VALUES (1, 1700000000000, 1700057600000, 1700000000000, 16, 'COMPLETED', 'Clean 16h')")
                st.execute("INSERT INTO fasting_sessions (id, startTime, endTime, plannedStartTime, targetHours, state, notes) VALUES (2, 1700100000000, NULL, 1700100000000, 18, 'ACTIVE', 'Ongoing')")

                st.execute("INSERT INTO weight_logs (weightKg, date, timestamp, notes) VALUES (74.2, '2026-11-10', 1700000000000, 'Morning')")
            }

            // 3. Execute actual production MIGRATION_2_3
            val supportDb = createJdbcSupportDb(conn)
            FitnessDatabase.MIGRATION_2_3.migrate(supportDb)

            // 4. Verify alcohol & smoking defaults + their logs were removed, while unrelated data survived
            conn.createStatement().use { st ->
                val habitIds = mutableListOf<Long>()
                st.executeQuery("SELECT id FROM habits ORDER BY id").use { rs ->
                    while (rs.next()) habitIds.add(rs.getLong(1))
                }
                assertEquals(listOf(1L, 99L), habitIds)

                val logHabitIds = mutableListOf<Long>()
                st.executeQuery("SELECT habitId FROM habit_logs ORDER BY habitId").use { rs ->
                    while (rs.next()) logHabitIds.add(rs.getLong(1))
                }
                assertEquals(listOf(1L, 99L), logHabitIds)

                // Verify weight log preserved
                st.executeQuery("SELECT weightKg FROM weight_logs").use { rs ->
                    assertTrue(rs.next())
                    assertEquals(74.2, rs.getDouble(1), 0.001)
                }

                // Verify fasting_sessions new columns & backfill
                st.executeQuery("SELECT id, timeZoneId, isManualEntry, createdAt, updatedAt, notes FROM fasting_sessions ORDER BY id").use { rs ->
                    assertTrue(rs.next())
                    assertEquals(1L, rs.getLong("id"))
                    assertEquals("UTC", rs.getString("timeZoneId"))
                    assertEquals(0, rs.getInt("isManualEntry"))
                    assertEquals(1700000000000L, rs.getLong("createdAt"))
                    assertEquals(1700057600000L, rs.getLong("updatedAt"))
                    assertEquals("Clean 16h", rs.getString("notes"))

                    assertTrue(rs.next())
                    assertEquals(2L, rs.getLong("id"))
                    assertEquals("UTC", rs.getString("timeZoneId"))
                    assertEquals(1700100000000L, rs.getLong("createdAt"))
                    assertEquals(1700100000000L, rs.getLong("updatedAt")) // COALESCE(NULL, startTime)
                }
            }
        }
    }

    /**
     * Minimal SupportSQLiteDatabase proxy over JDBC SQLite for executing Room Migrations on JVM.
     */
    private fun createJdbcSupportDb(conn: Connection): SupportSQLiteDatabase {
        return Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            when (method.name) {
                "execSQL" -> {
                    val sql = args[0] as String
                    if (args.size == 1) {
                        conn.createStatement().use { it.execute(sql) }
                    } else {
                        val bindArgs = args[1] as Array<*>
                        conn.prepareStatement(sql).use { ps ->
                            bindArgs.forEachIndexed { idx, arg -> ps.setObject(idx + 1, arg) }
                            ps.execute()
                        }
                    }
                    Unit
                }
                "beginTransaction", "beginTransactionNonExclusive" -> {
                    conn.autoCommit = false
                    Unit
                }
                "setTransactionSuccessful" -> {
                    conn.commit()
                    Unit
                }
                "endTransaction" -> {
                    conn.autoCommit = true
                    Unit
                }
                "inTransaction" -> !conn.autoCommit
                "isOpen" -> !conn.isClosed
                "close" -> {
                    conn.close()
                    Unit
                }
                else -> throw UnsupportedOperationException("Unsupported method in migration test: ${method.name}")
            }
        } as SupportSQLiteDatabase
    }
}
