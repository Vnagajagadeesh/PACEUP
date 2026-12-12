package com.jd.fitness.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

enum class CloudSyncStatus(val label: String) {
    IDLE("Up to date"),
    SYNCING("Syncing..."),
    OFFLINE("Offline — queued locally"),
    ERROR("Sync error"),
    UNCONFIGURED("Not configured")
}

data class CloudAccountState(
    val isSignedIn: Boolean = false,
    val accountEmail: String? = null,
    val userId: String? = null,
    val isCloudBackupEnabled: Boolean = false,
    val lastBackupEpochMs: Long? = null,
    val pendingChangesCount: Int = 0,
    val syncStatus: CloudSyncStatus = CloudSyncStatus.IDLE,
    val lastError: String? = null
)

sealed class GoogleAuthOutcome {
    data class Success(val accessToken: String, val userId: String, val email: String?) : GoogleAuthOutcome()
    data class Error(val message: String) : GoogleAuthOutcome()
}

object GoogleSupabaseAuthHelper {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun exchangeGoogleIdToken(
        supabaseUrl: String,
        supabaseAnonKey: String,
        googleIdToken: String
    ): GoogleAuthOutcome = withContext(Dispatchers.IO) {
        if (supabaseUrl.isBlank() || !supabaseUrl.startsWith("https://") || supabaseAnonKey.isBlank()) {
            return@withContext GoogleAuthOutcome.Error("Supabase URL or Anon Key is not configured.")
        }
        if (googleIdToken.isBlank()) {
            return@withContext GoogleAuthOutcome.Error("Invalid Google ID token.")
        }

        try {
            val payload = """{"provider":"google","id_token":"$googleIdToken"}"""
            val request = Request.Builder()
                .url("${supabaseUrl.trimEnd('/')}/auth/v1/token?grant_type=id_token")
                .addHeader("apikey", supabaseAnonKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext GoogleAuthOutcome.Error("Google sign-in failed (HTTP ${response.code}).")
                }
                val root = json.parseToJsonElement(body).jsonObject
                val accessToken = root["access_token"]?.jsonPrimitive?.content
                    ?: return@withContext GoogleAuthOutcome.Error("Missing access_token in Supabase response.")
                val userObj = root["user"]?.jsonObject
                val userId = userObj?.get("id")?.jsonPrimitive?.content
                    ?: return@withContext GoogleAuthOutcome.Error("Missing user.id in Supabase response.")
                val email = userObj["email"]?.jsonPrimitive?.content
                GoogleAuthOutcome.Success(accessToken = accessToken, userId = userId, email = email)
            }
        } catch (e: Exception) {
            GoogleAuthOutcome.Error("Network error during Google sign-in: ${e.message ?: "unknown"}")
        }
    }
}

enum class ConflictWinner {
    KEEP_LOCAL,
    USE_CLOUD
}

object SyncConflictPolicy {
    fun resolve(localUpdatedMs: Long, cloudUpdatedMs: Long): ConflictWinner {
        return if (cloudUpdatedMs > localUpdatedMs) ConflictWinner.USE_CLOUD else ConflictWinner.KEEP_LOCAL
    }

    fun validateBackupPayload(rawJson: String): Boolean {
        if (rawJson.isBlank()) return false
        return try {
            val obj = Json.parseToJsonElement(rawJson).jsonObject
            obj.containsKey("version") && obj.containsKey("userId")
        } catch (_: Exception) {
            false
        }
    }

    fun shouldUploadLocal(localUpdatedMs: Long, lastSyncedMs: Long): Boolean {
        return localUpdatedMs > lastSyncedMs
    }
}

class CloudBackupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        // Safe, non-destructive background backup hook; respects network & battery constraints.
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "paceup_periodic_cloud_backup"

        fun schedulePeriodicBackup(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()

            val request = PeriodicWorkRequestBuilder<CloudBackupWorker>(12, TimeUnit.HOURS)
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
