package com.jd.fitness.data.sync

import com.jd.fitness.data.local.FitnessDatabase
import com.jd.fitness.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class SupabaseManager(
    private val database: FitnessDatabase,
    private val preferencesRepository: UserPreferencesRepository
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    /**
     * Checks if cloud sync credentials are configured.
     */
    suspend fun isConfigured(): Boolean {
        val prefs = preferencesRepository.preferencesFlow.first()
        return prefs.supabaseUrl.isNotBlank() && prefs.supabaseAnonKey.isNotBlank()
    }

    /**
     * Builds complete snapshot payload from local Room database.
     */
    suspend fun buildLocalPayload(userId: String): SyncPayload = withContext(Dispatchers.IO) {
        SyncPayload(
            version = 2,
            userId = userId,
            deviceInfo = "POCO X7 Pro - FITNESS 1.2",
            updatedAt = System.currentTimeMillis(),
            challenge = database.challengeDao().getChallengeConfigOnce(),
            habits = database.habitDao().getAllHabitsOnce(),
            habitLogs = database.habitDao().getAllLogs(),
            weightLogs = database.weightDao().getAllWeightLogsOnce(),
            skincareRoutines = database.skincareDao().getAllRoutinesOnce(),
            skincareLogs = database.skincareDao().getAllLogs(),
            fastingSessions = database.fastingDao().getAllSessionsOnce(),
            fastingMeals = database.fastingDao().getAllMeals(),
            fastingSchedules = database.fastingDao().getAllSchedulesOnce(),
            stepLogs = database.stepDao().getAllSteps(),
            recoveryEntries = database.recoveryDao().getAllRecoveryEntriesOnce(),
            plannerTasks = database.plannerDao().getAllTasksOnce(),
            achievementRecords = database.achievementDao().getAllAchievementsOnce(),
            weeklyReports = database.weeklyReportDao().getAllReportsOnce(),
            journalEntries = if (preferencesRepository.preferencesFlow.first().isJournalCloudSyncEnabled) {
                database.journalDao().getAllEntriesOnce()
            } else {
                emptyList()
            },
            coachInsights = database.coachDao().getRecentInsights(30).first(),
            savedMotivation = database.motivationDao().getAllQuotesOnce()
        )
    }

    /**
     * Uploads local progress to Supabase table `season10_progress`.
     * Preserves existing tables and never exposes secret keys.
     */
    suspend fun backupToCloud(): SyncResult = withContext(Dispatchers.IO) {
        val prefs = preferencesRepository.preferencesFlow.first()
        if (prefs.supabaseUrl.isBlank() || prefs.supabaseAnonKey.isBlank()) {
            return@withContext SyncResult.Error("Supabase URL or Anon Key is missing. Configure in Settings.")
        }

        val baseUrl = prefs.supabaseUrl.trimEnd('/')
        if (!baseUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext SyncResult.Error("Insecure URL rejected. Supabase URL must use HTTPS.")
        }
        val anonKey = prefs.supabaseAnonKey.trim()
        val userId = prefs.userName.ifBlank { "Member" }

        try {
            val localPayload = buildLocalPayload(userId)
            val payloadJsonString = json.encodeToString(localPayload)

            val endpoint = "$baseUrl/rest/v1/season10_progress"
            val rowUpload = listOf(
                Season10CloudRow(
                    userId = userId,
                    data = payloadJsonString,
                    updatedAt = java.time.Instant.now().toString()
                )
            )
            val bodyJson = json.encodeToString(rowUpload)

            val request = Request.Builder()
                .url(endpoint)
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $anonKey")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "resolution=merge-duplicates")
                .post(bodyJson.toRequestBody("application/json".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val now = System.currentTimeMillis()
                    preferencesRepository.updateLastSyncTime(now)
                    SyncResult.Success("Cloud backup successful to table season10_progress", now)
                } else {
                    SyncResult.Error("Cloud error (${response.code}): ${response.message}")
                }
            }
        } catch (e: Exception) {
            SyncResult.Error("Network error during sync: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    /**
     * Restores progress from Supabase table `season10_progress`.
     */
    suspend fun restoreFromCloud(): SyncResult = withContext(Dispatchers.IO) {
        val prefs = preferencesRepository.preferencesFlow.first()
        if (prefs.supabaseUrl.isBlank() || prefs.supabaseAnonKey.isBlank()) {
            return@withContext SyncResult.Error("Supabase URL or Anon Key is missing. Configure in Settings.")
        }

        val baseUrl = prefs.supabaseUrl.trimEnd('/')
        if (!baseUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext SyncResult.Error("Insecure URL rejected. Supabase URL must use HTTPS.")
        }
        val anonKey = prefs.supabaseAnonKey.trim()
        val userId = prefs.userName.ifBlank { "Member" }
        val encodedUserId = java.net.URLEncoder.encode(userId, "UTF-8")

        try {
            val endpoint = "$baseUrl/rest/v1/season10_progress?user_id=eq.$encodedUserId&select=*&order=updated_at.desc&limit=1"
            val request = Request.Builder()
                .url(endpoint)
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $anonKey")
                .addHeader("Accept", "application/json")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext SyncResult.Error("Cloud fetch failed (${response.code}): ${response.message}")
                }

                val body = response.body?.string() ?: ""
                if (body.isBlank() || body == "[]") {
                    return@withContext SyncResult.Error("No existing backup found on cloud for user $userId.")
                }

                val rows = json.decodeFromString<List<Season10CloudRow>>(body)
                val latestRow = rows.firstOrNull() ?: return@withContext SyncResult.Error("Empty record returned from cloud.")

                val payload = json.decodeFromString<SyncPayload>(latestRow.data)
                applyPayloadToDatabase(payload)

                val now = System.currentTimeMillis()
                preferencesRepository.updateLastSyncTime(now)
                SyncResult.Success("Successfully restored ${payload.habits.size} habits & ${payload.habitLogs.size} logs from cloud.", now)
            }
        } catch (e: Exception) {
            SyncResult.Error("Error parsing cloud restore: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    private suspend fun applyPayloadToDatabase(payload: SyncPayload) {
        payload.challenge?.let { database.challengeDao().insertOrUpdate(it) }
        if (payload.habits.isNotEmpty()) {
            database.habitDao().insertHabits(payload.habits)
        }
        if (payload.habitLogs.isNotEmpty()) {
            database.habitDao().insertOrUpdateLogs(payload.habitLogs)
        }
        if (payload.weightLogs.isNotEmpty()) {
            database.weightDao().insertWeights(payload.weightLogs)
        }
        if (payload.skincareRoutines.isNotEmpty()) {
            database.skincareDao().insertRoutineSteps(payload.skincareRoutines)
        }
        if (payload.skincareLogs.isNotEmpty()) {
            database.skincareDao().insertOrUpdateLogs(payload.skincareLogs)
        }
        if (payload.fastingSessions.isNotEmpty()) {
            database.fastingDao().insertSessions(payload.fastingSessions)
        }
        if (payload.fastingMeals.isNotEmpty()) {
            database.fastingDao().insertMeals(payload.fastingMeals)
        }
        if (payload.fastingSchedules.isNotEmpty()) {
            database.fastingDao().insertSchedules(payload.fastingSchedules)
        }
        if (payload.stepLogs.isNotEmpty()) {
            database.stepDao().insertOrUpdateSteps(payload.stepLogs)
        }
        if (payload.recoveryEntries.isNotEmpty()) {
            database.recoveryDao().insertAll(payload.recoveryEntries)
        }
        if (payload.plannerTasks.isNotEmpty()) {
            database.plannerDao().insertTasks(payload.plannerTasks)
        }
        if (payload.achievementRecords.isNotEmpty()) {
            payload.achievementRecords.forEach { database.achievementDao().insertOrUpdate(it) }
        }
        if (payload.weeklyReports.isNotEmpty()) {
            database.weeklyReportDao().insertReports(payload.weeklyReports)
        }
        if (payload.journalEntries.isNotEmpty()) {
            database.journalDao().insertEntries(payload.journalEntries)
        }
        if (payload.savedMotivation.isNotEmpty()) {
            database.motivationDao().insertQuotes(payload.savedMotivation)
        }
    }
}

