package com.jd.fitness

import com.jd.fitness.data.local.entity.FoodEntryEntity
import com.jd.fitness.data.local.entity.GoalEntity
import com.jd.fitness.data.local.entity.StepLogEntity
import com.jd.fitness.data.sync.SyncConflictResolver
import com.jd.fitness.data.sync.SyncPayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncConflictResolverTest {

    @Test
    fun testNewerTimestampWinsAndPreventsDuplicates() {
        val local = listOf(
            GoalEntity(id = 1, title = "Old Local", targetValue = 10, currentValue = 3, syncId = "g1", updatedAt = 1000L),
            GoalEntity(id = 2, title = "Newer Local", targetValue = 20, currentValue = 15, syncId = "g2", updatedAt = 5000L)
        )
        val remote = listOf(
            GoalEntity(id = 9, title = "Newer Remote", targetValue = 10, currentValue = 7, syncId = "g1", updatedAt = 3000L),
            GoalEntity(id = 8, title = "Older Remote", targetValue = 20, currentValue = 5, syncId = "g2", updatedAt = 2000L),
            GoalEntity(id = 7, title = "Remote Only", targetValue = 5, currentValue = 1, syncId = "g3", updatedAt = 1500L)
        )

        val merged = SyncConflictResolver.mergeBySyncId(local, remote, { it.syncId }, { it.updatedAt }, { it.isDeleted })
        assertEquals(3, merged.size)
        val byId = merged.associateBy { it.syncId }
        assertEquals("Newer Remote", byId["g1"]?.title)
        assertEquals("Newer Local", byId["g2"]?.title)
        assertEquals("Remote Only", byId["g3"]?.title)
    }

    @Test
    fun testTombstoneDeletionWinsWhenNewerOrEqual() {
        val local = listOf(
            FoodEntryEntity(id = 1, date = "2026-12-07", name = "Meal", calories = 500, syncId = "f1", updatedAt = 2000L, isDeleted = false),
            FoodEntryEntity(id = 2, date = "2026-12-07", name = "Edited Later", calories = 600, syncId = "f2", updatedAt = 4000L, isDeleted = false)
        )
        val remote = listOf(
            FoodEntryEntity(id = 1, date = "2026-12-07", name = "Meal", calories = 500, syncId = "f1", updatedAt = 2500L, isDeleted = true),
            FoodEntryEntity(id = 2, date = "2026-12-07", name = "Deleted Earlier", calories = 600, syncId = "f2", updatedAt = 1000L, isDeleted = true)
        )

        val merged = SyncConflictResolver.mergeBySyncId(local, remote, { it.syncId }, { it.updatedAt }, { it.isDeleted }).associateBy { it.syncId }
        assertTrue(merged["f1"]?.isDeleted == true)
        assertFalse(merged["f2"]?.isDeleted == true)
        assertEquals("Edited Later", merged["f2"]?.name)
    }

    @Test
    fun testPayloadMergePreservesNewerStepsAndEntities() {
        val local = SyncPayload(
            version = 3,
            updatedAt = 2000L,
            stepLogs = listOf(StepLogEntity(date = "2026-12-07", stepCount = 9000, lastUpdated = 5000L))
        )
        val remote = SyncPayload(
            version = 3,
            updatedAt = 3000L,
            stepLogs = listOf(
                StepLogEntity(date = "2026-12-07", stepCount = 7000, lastUpdated = 3000L),
                StepLogEntity(date = "2026-12-06", stepCount = 10200, lastUpdated = 3000L)
            )
        )
        val merged = SyncConflictResolver.mergePayloads(local, remote)
        assertEquals(2, merged.stepLogs.size)
        assertEquals(9000, merged.stepLogs.first { it.date == "2026-12-07" }.stepCount)
        assertEquals(10200, merged.stepLogs.first { it.date == "2026-12-06" }.stepCount)
    }
}
