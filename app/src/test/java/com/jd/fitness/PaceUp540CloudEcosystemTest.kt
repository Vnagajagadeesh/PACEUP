package com.jd.fitness

import com.jd.fitness.data.sync.CloudAccountState
import com.jd.fitness.data.sync.CloudSyncStatus
import com.jd.fitness.data.sync.GoogleAuthOutcome
import com.jd.fitness.data.sync.GoogleSupabaseAuthHelper
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp540CloudEcosystemTest {

    @Test
    fun `unconfigured supabase url rejects google id token exchange`() = runBlocking {
        val result = GoogleSupabaseAuthHelper.exchangeGoogleIdToken(
            supabaseUrl = "",
            supabaseAnonKey = "",
            googleIdToken = "sample-token"
        )
        assertTrue(result is GoogleAuthOutcome.Error)
    }

    @Test
    fun `blank google id token is rejected`() = runBlocking {
        val result = GoogleSupabaseAuthHelper.exchangeGoogleIdToken(
            supabaseUrl = "https://example.supabase.co",
            supabaseAnonKey = "anon-key",
            googleIdToken = ""
        )
        assertTrue(result is GoogleAuthOutcome.Error)
    }

    @Test
    fun `cloud account state keeps auth and backup status separate`() {
        val state = CloudAccountState(
            isSignedIn = true,
            accountEmail = "user@example.com",
            isCloudBackupEnabled = false,
            syncStatus = CloudSyncStatus.OFFLINE
        )
        assertTrue(state.isSignedIn)
        assertFalse(state.isCloudBackupEnabled)
        assertEquals(CloudSyncStatus.OFFLINE, state.syncStatus)
    }
}
