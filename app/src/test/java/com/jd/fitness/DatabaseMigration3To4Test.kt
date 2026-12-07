package com.jd.fitness

import androidx.sqlite.db.SupportSQLiteDatabase
import com.jd.fitness.data.local.FitnessDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy
import java.sql.Connection
import java.sql.DriverManager

class DatabaseMigration3To4Test {

    @Test
    fun testMigration3To4CreatesNewTablesAndPreservesExistingV3Data() {
        Class.forName("org.sqlite.JDBC")
        val conn = DriverManager.getConnection("jdbc:sqlite::memory:")
        conn.use {
            conn.createStatement().use { st ->
                st.execute("PRAGMA foreign_keys = ON")
                // Existing v3 table sample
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
                st.execute("INSERT INTO weight_logs (weightKg, date, timestamp, notes) VALUES (73.5, '2026-12-07', 1700000000000, 'v3 record')")
            }

            FitnessDatabase.MIGRATION_3_4.migrate(createJdbcSupportDb(conn))

            conn.createStatement().use { st ->
                // Verify v3 data intact
                st.executeQuery("SELECT weightKg, notes FROM weight_logs").use { rs ->
                    assertTrue(rs.next())
                    assertEquals(73.5, rs.getDouble("weightKg"), 0.001)
                    assertEquals("v3 record", rs.getString("notes"))
                }

                // Verify all 8 new tables exist and accept foreign-key-linked inserts
                st.execute("INSERT INTO exercises (id, name, muscleGroup, equipment, syncId, updatedAt) VALUES (1, 'Push-Up', 'Chest', 'Bodyweight', 'ex-1', 100)")
                st.execute("INSERT INTO workout_routines (id, name, syncId, updatedAt) VALUES (1, 'Full Body', 'rt-1', 100)")
                st.execute("INSERT INTO workout_routine_exercises (routineId, exerciseId, orderIndex, targetSets, targetReps) VALUES (1, 1, 0, 3, 12)")
                st.execute("INSERT INTO workout_sessions (id, routineId, title, date, startTime, totalVolumeKg, totalSets, syncId, updatedAt) VALUES (1, 1, 'Morning Push', '2026-12-07', 1000, 0.0, 3, 'ws-1', 100)")
                st.execute("INSERT INTO workout_sets (sessionId, exerciseId, exerciseName, setNumber, reps, weightKg, timestamp) VALUES (1, 1, 'Push-Up', 1, 15, 0.0, 1000)")
                st.execute("INSERT INTO food_entries (date, mealType, name, calories, proteinGrams, carbsGrams, fatGrams, isEstimated, timestamp, syncId, updatedAt) VALUES ('2026-12-07', 'Lunch', 'Chicken Rice Bowl', 620, 42.0, 65.0, 16.0, 1, 1000, 'fd-1', 100)")
                st.execute("INSERT INTO water_logs (date, amountMl, timestamp, syncId, updatedAt) VALUES ('2026-12-07', 500, 1000, 'wl-1', 100)")
                st.execute("INSERT INTO goals (title, category, targetValue, currentValue, unitLabel, milestonesCount, createdAt, syncId, updatedAt) VALUES ('Run 10K', 'Fitness', 10, 4, 'km', 4, 1000, 'gl-1', 100)")

                st.executeQuery("SELECT COUNT(*) FROM workout_sets").use { rs ->
                    assertTrue(rs.next())
                    assertEquals(1, rs.getInt(1))
                }
                st.executeQuery("SELECT amountMl FROM water_logs").use { rs ->
                    assertTrue(rs.next())
                    assertEquals(500, rs.getInt(1))
                }
            }
        }
    }

    private fun createJdbcSupportDb(conn: Connection): SupportSQLiteDatabase {
        return Proxy.newProxyInstance(
            SupportSQLiteDatabase::class.java.classLoader,
            arrayOf(SupportSQLiteDatabase::class.java)
        ) { _, method, args ->
            when (method.name) {
                "execSQL" -> {
                    val sql = args[0] as String
                    conn.createStatement().use { it.execute(sql) }
                    Unit
                }
                "isOpen" -> !conn.isClosed
                else -> throw UnsupportedOperationException(method.name)
            }
        } as SupportSQLiteDatabase
    }
}
