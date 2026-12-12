package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpNutritionIntelligence
import com.jd.fitness.data.sync.ConflictWinner
import com.jd.fitness.data.sync.SyncConflictPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp560Test {

    @Test
    fun `food intelligence 2_0 finds poha, paratha, rajma, chaas`() {
        assertTrue(PaceUpNutritionIntelligence.search("poha").isNotEmpty())
        assertTrue(PaceUpNutritionIntelligence.search("paratha").isNotEmpty())
        assertTrue(PaceUpNutritionIntelligence.search("rajma").isNotEmpty())
        assertTrue(PaceUpNutritionIntelligence.search("chaas").isNotEmpty())
    }

    @Test
    fun `sync conflict policy never overwrites newer local data`() {
        assertEquals(ConflictWinner.KEEP_LOCAL, SyncConflictPolicy.resolve(localUpdatedMs = 2000L, cloudUpdatedMs = 1500L))
        assertEquals(ConflictWinner.KEEP_LOCAL, SyncConflictPolicy.resolve(localUpdatedMs = 2000L, cloudUpdatedMs = 2000L))
        assertEquals(ConflictWinner.USE_CLOUD, SyncConflictPolicy.resolve(localUpdatedMs = 2000L, cloudUpdatedMs = 2500L))
    }

    @Test
    fun `backup payload validation rejects malformed or incomplete json`() {
        assertFalse(SyncConflictPolicy.validateBackupPayload(""))
        assertFalse(SyncConflictPolicy.validateBackupPayload("not-json"))
        assertFalse(SyncConflictPolicy.validateBackupPayload("""{"version":3}"""))
        assertTrue(SyncConflictPolicy.validateBackupPayload("""{"version":3,"userId":"u123"}"""))
    }
}
