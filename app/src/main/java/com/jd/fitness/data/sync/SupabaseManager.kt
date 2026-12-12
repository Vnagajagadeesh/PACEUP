package com.jd.fitness.data.sync

import com.jd.fitness.data.local.FitnessDatabase
import com.jd.fitness.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.time.Instant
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
            version = 3,
            userId = userId,
            deviceInfo = "Android - PACEUP 3.0.0",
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
            savedMotivation = database.motivationDao().getAllQuotesOnce(),
            exercises = database.workoutDao().getAllExercisesRawOnce(),
            workoutRoutines = database.workoutDao().getAllRoutinesRawOnce(),
            workoutRoutineExercises = database.workoutDao().getAllRoutineExercisesOnce(),
            workoutSessions = database.workoutDao().getAllSessionsRawOnce(),
            workoutSets = database.workoutDao().getAllSetsOnce(),
            foodEntries = database.nutritionDao().getAllFoodEntriesRawOnce(),
            waterLogs = database.nutritionDao().getAllWaterLogsRawOnce(),
            goals = database.goalDao().getAllGoalsRawOnce()
        )
    }

    /**
     * Authenticates with Supabase GoTrue using email/password and persists the user JWT + auth.uid().
     */
    suspend fun signInWithEmail(email: String, password: String): SyncResult =
        authenticateWithSupabase("/auth/v1/token?grant_type=password", email, password)

    /**
     * Registers a new Supabase Auth user with email/password.
     */
    suspend fun signUpWithEmail(email: String, password: String): SyncResult =
        authenticateWithSupabase("/auth/v1/signup", email, password)

    private suspend fun authenticateWithSupabase(
        path: String,
        email: String,
        password: String
    ): SyncResult = withContext(Dispatchers.IO) {
        val prefs = preferencesRepository.preferencesFlow.first()
        if (prefs.supabaseUrl.isBlank() || prefs.supabaseAnonKey.isBlank()) {
            return@withContext SyncResult.Error("Supabase URL or Anon Key is missing. Configure in Settings.")
        }
        val baseUrl = prefs.supabaseUrl.trimEnd('/')
        if (!baseUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext SyncResult.Error("Insecure URL rejected. Supabase URL must use HTTPS.")
        }
        val anonKey = prefs.supabaseAnonKey.trim()
        try {
            val bodyJson = buildJsonObject {
                put("email", email.trim())
                put("password", password)
            }.toString()
            val request = Request.Builder()
                .url("$baseUrl$path")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(bodyJson.toRequestBody("application/json".toMediaType()))
                .build()
            val response = httpClient.newCall(request).execute()
            val rawBody = response.body?.string() ?: ""
            if (!response.isSuccessful) {
                return@withContext SyncResult.Error("Auth failed (${response.code}): ${response.message}")
            }
            val obj = json.parseToJsonElement(rawBody).jsonObject
            val token = obj["access_token"]?.jsonPrimitive?.content ?: ""
            val refreshToken = obj["refresh_token"]?.jsonPrimitive?.content ?: ""
            val expiresInSec = obj["expires_in"]?.jsonPrimitive?.content?.toLongOrNull() ?: 3600L
            val expiresAt = System.currentTimeMillis() + (expiresInSec * 1000L)
            val uid = obj["user"]?.jsonObject?.get("id")?.jsonPrimitive?.content ?: ""
            if (token.isBlank() || uid.isBlank()) {
                return@withContext SyncResult.Error("Auth succeeded without active session token. Confirm email if required.")
            }
            preferencesRepository.updateSupabaseAuth(token, uid, refreshToken, expiresAt)
            SyncResult.Success("Authenticated with Supabase Auth", System.currentTimeMillis())
        } catch (e: Exception) {
            SyncResult.Error("Auth network error: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    /**
     * Uploads local progress to Supabase table `season10_progress`.
     * Requires authenticated Supabase Auth JWT matching `auth.uid()::text = user_id`.
     */
    suspend fun backupToCloud(): SyncResult = withContext(Dispatchers.IO) {
        val prefs = preferencesRepository.preferencesFlow.first()
        if (prefs.supabaseUrl.isBlank() || prefs.supabaseAnonKey.isBlank()) {
            return@withContext SyncResult.Error("Supabase URL or Anon Key is missing. Configure in Settings.")
        }
        if (prefs.supabaseAccessToken.isBlank() || prefs.supabaseAuthUserId.isBlank()) {
            return@withContext SyncResult.Error("Sign in to Supabase Auth before cloud backup.")
        }

        val baseUrl = prefs.supabaseUrl.trimEnd('/')
        if (!baseUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext SyncResult.Error("Insecure URL rejected. Supabase URL must use HTTPS.")
        }
        val refreshed = refreshSessionIfNeeded(baseUrl, prefs.supabaseAnonKey.trim())
        val activePrefs = if (refreshed) preferencesRepository.preferencesFlow.first() else prefs
        val anonKey = activePrefs.supabaseAnonKey.trim()
        val accessToken = activePrefs.supabaseAccessToken.trim()
        val userId = activePrefs.supabaseAuthUserId.trim()

        try {
            val localPayload = buildLocalPayload(userId)
            val remotePayload = fetchLatestRemotePayload(baseUrl, anonKey, accessToken, userId)
            val mergedPayload = if (remotePayload != null) {
                SyncConflictResolver.mergePayloads(localPayload, remotePayload)
            } else {
                localPayload
            }
            val payloadJsonString = json.encodeToString(mergedPayload)

            val endpoint = "$baseUrl/rest/v1/season10_progress?on_conflict=user_id"
            val updatedAtIso = Instant.ofEpochMilli(System.currentTimeMillis()).toString()
            val bodyJson = buildJsonArray {
                add(
                    buildJsonObject {
                        put("user_id", userId)
                        put("data", payloadJsonString)
                        put("device_info", mergedPayload.deviceInfo)
                        put("version", mergedPayload.version)
                        put("updated_at", updatedAtIso)
                    }
                )
            }.toString()

            val request = Request.Builder()
                .url(endpoint)
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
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
        if (prefs.supabaseAccessToken.isBlank() || prefs.supabaseAuthUserId.isBlank()) {
            return@withContext SyncResult.Error("Sign in to Supabase Auth before cloud restore.")
        }

        val baseUrl = prefs.supabaseUrl.trimEnd('/')
        if (!baseUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext SyncResult.Error("Insecure URL rejected. Supabase URL must use HTTPS.")
        }
        val refreshed = refreshSessionIfNeeded(baseUrl, prefs.supabaseAnonKey.trim())
        val activePrefs = if (refreshed) preferencesRepository.preferencesFlow.first() else prefs
        val anonKey = activePrefs.supabaseAnonKey.trim()
        val accessToken = activePrefs.supabaseAccessToken.trim()
        val userId = activePrefs.supabaseAuthUserId.trim()

        try {
            val encodedUserId = URLEncoder.encode(userId, "UTF-8")
            val endpoint = "$baseUrl/rest/v1/season10_progress?user_id=eq.$encodedUserId&select=*&order=updated_at.desc&limit=1"
            val request = Request.Builder()
                .url(endpoint)
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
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

                if (!SyncConflictPolicy.validateBackupPayload(latestRow.data)) {
                    return@withContext SyncResult.Error("Invalid cloud backup payload")
                }
                val remotePayload = json.decodeFromString<SyncPayload>(latestRow.data)
                val localLastSync = preferencesRepository.preferencesFlow.first().lastSyncTimestamp
                if (SyncConflictPolicy.resolve(localLastSync, remotePayload.updatedAt) == ConflictWinner.KEEP_LOCAL) {
                    return@withContext SyncResult.Success("Local data is newer than or equal to cloud backup; preserved local records.", localLastSync)
                }
                val localPayload = buildLocalPayload(userId)
                val merged = SyncConflictResolver.mergePayloads(localPayload, remotePayload)
                applyPayloadToDatabase(merged)

                val now = System.currentTimeMillis()
                preferencesRepository.updateLastSyncTime(now)
                SyncResult.Success("Successfully merged ${merged.habits.size} habits, ${merged.workoutSessions.size} workouts & ${merged.goals.size} goals from cloud.", now)
            }
        } catch (e: Exception) {
            SyncResult.Error("Error parsing cloud restore: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    private suspend fun refreshSessionIfNeeded(baseUrl: String, anonKey: String): Boolean {
        val prefs = preferencesRepository.preferencesFlow.first()
        val expiresAt = prefs.supabaseTokenExpiresAt
        val refreshToken = prefs.supabaseRefreshToken.trim()
        if (refreshToken.isBlank()) return false
        if (expiresAt > 0L && System.currentTimeMillis() < (expiresAt - 60_000L)) {
            return false
        }
        return runCatching {
            val bodyJson = buildJsonObject {
                put("refresh_token", refreshToken)
            }.toString()
            val request = Request.Builder()
                .url("$baseUrl/auth/v1/token?grant_type=refresh_token")
                .addHeader("apikey", anonKey)
                .addHeader("Content-Type", "application/json")
                .post(bodyJson.toRequestBody("application/json".toMediaType()))
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use false
                val rawBody = response.body?.string() ?: return@use false
                val obj = json.parseToJsonElement(rawBody).jsonObject
                val newToken = obj["access_token"]?.jsonPrimitive?.content ?: return@use false
                val newRefresh = obj["refresh_token"]?.jsonPrimitive?.content ?: refreshToken
                val expiresInSec = obj["expires_in"]?.jsonPrimitive?.content?.toLongOrNull() ?: 3600L
                val newExpiresAt = System.currentTimeMillis() + (expiresInSec * 1000L)
                val uid = obj["user"]?.jsonObject?.get("id")?.jsonPrimitive?.content ?: prefs.supabaseAuthUserId
                preferencesRepository.updateSupabaseAuth(newToken, uid, newRefresh, newExpiresAt)
                true
            }
        }.getOrDefault(false)
    }

    private fun fetchLatestRemotePayload(
        baseUrl: String,
        anonKey: String,
        accessToken: String,
        userId: String
    ): SyncPayload? {
        return runCatching {
            val encodedUserId = URLEncoder.encode(userId, "UTF-8")
            val endpoint = "$baseUrl/rest/v1/season10_progress?user_id=eq.$encodedUserId&select=*&order=updated_at.desc&limit=1"
            val request = Request.Builder()
                .url(endpoint)
                .addHeader("apikey", anonKey)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Accept", "application/json")
                .get()
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@runCatching null
                val body = response.body?.string() ?: return@runCatching null
                if (body.isBlank() || body == "[]") return@runCatching null
                val rows = json.decodeFromString<List<Season10CloudRow>>(body)
                val latest = rows.firstOrNull() ?: return@runCatching null
                json.decodeFromString<SyncPayload>(latest.data)
            }
        }.getOrNull()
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
        if (payload.exercises.isNotEmpty()) {
            database.workoutDao().insertExercises(payload.exercises)
        }
        if (payload.workoutRoutines.isNotEmpty()) {
            database.workoutDao().insertRoutines(payload.workoutRoutines)
        }
        if (payload.workoutRoutineExercises.isNotEmpty()) {
            database.workoutDao().insertRoutineExercises(payload.workoutRoutineExercises)
        }
        if (payload.workoutSessions.isNotEmpty()) {
            database.workoutDao().insertSessions(payload.workoutSessions)
        }
        if (payload.workoutSets.isNotEmpty()) {
            database.workoutDao().insertSets(payload.workoutSets)
        }
        if (payload.foodEntries.isNotEmpty()) {
            database.nutritionDao().insertFoodEntries(payload.foodEntries)
        }
        if (payload.waterLogs.isNotEmpty()) {
            database.nutritionDao().insertWaterLogs(payload.waterLogs)
        }
        if (payload.goals.isNotEmpty()) {
            database.goalDao().insertGoals(payload.goals)
        }
    }
}

