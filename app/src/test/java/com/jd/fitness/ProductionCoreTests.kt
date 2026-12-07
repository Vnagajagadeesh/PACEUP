package com.jd.fitness

import com.jd.fitness.data.backup.FitnessExportBackup
import com.jd.fitness.data.local.Converters
import com.jd.fitness.data.local.entity.ChallengeEntity
import com.jd.fitness.data.local.entity.FastingEntity
import com.jd.fitness.data.local.entity.FastingState
import com.jd.fitness.data.local.entity.HabitCategory
import com.jd.fitness.data.local.entity.PerceivedEnergy
import com.jd.fitness.data.local.entity.RecoveryEntity
import com.jd.fitness.data.local.entity.SkincareRoutineType
import com.jd.fitness.data.sync.Season10CloudRow
import com.jd.fitness.data.sync.SyncPayload
import com.jd.fitness.ui.navigation.BottomNavItems
import com.jd.fitness.ui.navigation.Screen
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductionCoreTests {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun roomConverters_roundTripEnumsAndFallbackSafely() {
        val converters = Converters()
        assertEquals("FITNESS", converters.fromHabitCategory(HabitCategory.FITNESS))
        assertEquals(HabitCategory.FITNESS, converters.toHabitCategory("FITNESS"))
        assertEquals(HabitCategory.CUSTOM, converters.toHabitCategory("UNKNOWN_CATEGORY"))

        assertEquals("MORNING", converters.fromSkincareRoutineType(SkincareRoutineType.MORNING))
        assertEquals(SkincareRoutineType.NIGHT, converters.toSkincareRoutineType("NIGHT"))

        assertEquals("ACTIVE", converters.fromFastingState(FastingState.ACTIVE))
        assertEquals(FastingState.COMPLETED, converters.toFastingState("INVALID_STATE"))
    }

    @Test
    fun backupModel_roundTripSerializationPreservesVersionAndData() {
        val backup = FitnessExportBackup(
            app = "FITNESS 1.2",
            exportVersion = 2,
            exportedAt = 1796460000000L,
            userName = "Athlete",
            challenge = ChallengeEntity(
                id = 1,
                title = "90-Day Discipline",
                startDate = "2026-11-03",
                endDate = "2027-01-31",
                totalDays = 90
            ),
            recoveryEntries = listOf(
                RecoveryEntity(
                    date = "2026-12-05",
                    isRestDay = true,
                    sleepHours = 8.0f,
                    perceivedEnergy = PerceivedEnergy.WELL_RESTED.name,
                    workoutDone = false,
                    workoutType = "REST",
                    notes = "Recovered"
                )
            )
        )
        val raw = json.encodeToString(backup)
        val decoded = json.decodeFromString<FitnessExportBackup>(raw)
        assertEquals("FITNESS 1.2", decoded.app)
        assertEquals(2, decoded.exportVersion)
        assertEquals("Athlete", decoded.userName)
        assertEquals(1, decoded.recoveryEntries.size)
        assertEquals(8.0f, decoded.recoveryEntries.first().sleepHours)
    }

    @Test
    fun syncPayload_andCloudRow_deserializeCleanly() {
        val payload = SyncPayload(
            version = 2,
            userId = "user-123",
            deviceInfo = "Android - FITNESS 1.2",
            updatedAt = 1796460000000L,
            fastingSessions = listOf(
                FastingEntity(
                    id = 1L,
                    startTime = 1796400000000L,
                    endTime = 1796457600000L,
                    targetHours = 16,
                    state = FastingState.COMPLETED
                )
            )
        )
        val payloadJson = json.encodeToString(payload)
        val rowJson = json.encodeToString(
            Season10CloudRow(
                id = "uuid-1",
                userId = "user-123",
                data = payloadJson,
                updatedAt = "2026-12-05T10:00:00Z"
            )
        )
        val parsedRow = json.decodeFromString<Season10CloudRow>(rowJson)
        val parsedPayload = json.decodeFromString<SyncPayload>(parsedRow.data)
        assertEquals("user-123", parsedPayload.userId)
        assertEquals(1, parsedPayload.fastingSessions.size)
        assertEquals(FastingState.COMPLETED, parsedPayload.fastingSessions.first().state)
    }

    @Test
    fun navigationScreens_haveUniqueRoutesAndValidBottomNav() {
        val routes = BottomNavItems.map { it.route }
        assertEquals(routes.size, routes.distinct().size)
        assertTrue(routes.contains(Screen.Dashboard.route))
        assertFalse(Screen.Settings.route.isBlank())
    }
}
