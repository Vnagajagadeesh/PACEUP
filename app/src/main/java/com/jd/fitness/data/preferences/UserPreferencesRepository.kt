package com.jd.fitness.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jd.fitness.data.security.KeystoreHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode(val label: String, val isSelectable: Boolean = true) {
    MINIMALISTIC("Minimalistic"),
    DARK_PREMIUM("Dark Premium"),
    LIGHT_MODERN("Light Modern"),
    AMOLED_BLACK("AMOLED Black"),
    NATURE_WELLNESS("Nature & Wellness"),
    VIBRANT_FITNESS("Vibrant Fitness"),
    ELEGANT_PREMIUM("Elegant Premium"),
    SYSTEM("System Default"),
    // Backward-compatible legacy aliases
    LIGHT("Light Modern", isSelectable = false),
    DARK("Dark Premium", isSelectable = false),
    AMOLED("AMOLED Black", isSelectable = false)
}

enum class AccentColor(val label: String) {
    COBALT("Cobalt Blue"),
    EMERALD("Emerald"),
    VIOLET("Violet"),
    AMBER("Amber"),
    CORAL("Coral"),
    DYNAMIC("System Dynamic")
}

enum class UnitSystem(val label: String, val weightUnit: String, val distanceUnit: String) {
    METRIC("Metric (kg / km)", "kg", "km"),
    IMPERIAL("Imperial (lb / mi)", "lb", "mi")
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

data class AppUserPreferences(
    val userName: String = "Member",
    val stepGoal: Int = 10000,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val themePalette: String = "LIGHT",
    val accentColor: AccentColor = AccentColor.COBALT,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val use24HourTime: Boolean = true,
    val hasCompletedOnboarding: Boolean = false,
    val isFastingEnabled: Boolean = false,
    val isAiCoachEnabled: Boolean = true,
    val isJournalCloudSyncEnabled: Boolean = false,
    val isNotificationsEnabled: Boolean = true,
    val morningSkincareReminder: String = "08:00",
    val nightSkincareReminder: String = "21:30",
    val studyReminder: String = "17:00",
    val workoutReminder: String = "18:30",
    val dailyReviewReminder: String = "22:00",
    val weightReminder: String = "07:30",
    val stepGoalReminder: String = "20:00",
    val defaultFastingHours: Int = 16,
    val isUnderageNoticeAccepted: Boolean = false,
    val supabaseUrl: String = "",
    val supabaseAnonKey: String = "",
    val supabaseAccessToken: String = "",
    val supabaseRefreshToken: String = "",
    val supabaseTokenExpiresAt: Long = 0L,
    val supabaseAuthUserId: String = "",
    val lastSyncTimestamp: Long = 0L,

    // Adaptive Onboarding Profile (3.1.0)
    val onboardingStep: Int = 0,
    val primaryGoal: String = "",
    val secondaryGoals: String = "",
    val experienceLevel: String = "Beginner",
    val coachingStyle: String = "BALANCED",
    val workoutLocation: String = "Bodyweight only",
    val workoutDaysPerWeek: Int = 3,
    val workoutDurationMinutes: Int = 30,
    val dietaryPreference: String = "Balanced",
    val hydrationGoalMl: Int = 2500,
    val ageRange: String = "",
    val heightCm: Int = 0,
    val startingWeightKg: Float = 0f,

    // Centralized Smart Notification Intelligence preferences
    val isMorningMotivationEnabled: Boolean = true,
    val morningMotivationTime: String = "07:00",
    val isAfternoonMotivationEnabled: Boolean = false,
    val afternoonMotivationTime: String = "13:30",
    val isEveningMotivationEnabled: Boolean = true,
    val eveningMotivationTime: String = "19:00",
    val isQuietHoursEnabled: Boolean = true,
    val quietHoursStart: String = "23:00",
    val quietHoursEnd: String = "06:30",
    val isWeeklyReportNotificationEnabled: Boolean = true,
    val isJournalReminderEnabled: Boolean = true,
    val journalReminderTime: String = "21:45",
    val isRecoveryReminderEnabled: Boolean = true,
    val recoveryReminderTime: String = "22:15"
)

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val USER_NAME = stringPreferencesKey("user_display_name")
        val STEP_GOAL = intPreferencesKey("step_goal")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val REMINDER_MORNING_SKINCARE = stringPreferencesKey("reminder_morning_skincare")
        val REMINDER_NIGHT_SKINCARE = stringPreferencesKey("reminder_night_skincare")
        val REMINDER_STUDY = stringPreferencesKey("reminder_study")
        val REMINDER_WORKOUT = stringPreferencesKey("reminder_workout")
        val REMINDER_DAILY_REVIEW = stringPreferencesKey("reminder_daily_review")
        val REMINDER_WEIGHT = stringPreferencesKey("reminder_weight")
        val REMINDER_STEP_GOAL = stringPreferencesKey("reminder_step_goal")
        val FASTING_HOURS = intPreferencesKey("fasting_hours")
        val UNDERAGE_NOTICE = booleanPreferencesKey("underage_notice")
        val SUPABASE_URL = stringPreferencesKey("supabase_url")
        val SUPABASE_ANON_KEY = stringPreferencesKey("supabase_anon_key")
        val SUPABASE_ACCESS_TOKEN = stringPreferencesKey("supabase_access_token")
        val SUPABASE_REFRESH_TOKEN = stringPreferencesKey("supabase_refresh_token")
        val SUPABASE_TOKEN_EXPIRES_AT = longPreferencesKey("supabase_token_expires_at")
        val SUPABASE_AUTH_USER_ID = stringPreferencesKey("supabase_auth_user_id")
        val ONBOARDING_STEP = intPreferencesKey("onboarding_step")
        val PRIMARY_GOAL = stringPreferencesKey("onboarding_primary_goal")
        val SECONDARY_GOALS = stringPreferencesKey("onboarding_secondary_goals")
        val EXPERIENCE_LEVEL = stringPreferencesKey("onboarding_experience_level")
        val COACHING_STYLE = stringPreferencesKey("coaching_style")
        val WORKOUT_LOCATION = stringPreferencesKey("onboarding_workout_location")
        val WORKOUT_DAYS_PER_WEEK = intPreferencesKey("onboarding_workout_days")
        val WORKOUT_DURATION_MINUTES = intPreferencesKey("onboarding_workout_duration")
        val DIETARY_PREFERENCE = stringPreferencesKey("onboarding_dietary_pref")
        val HYDRATION_GOAL_ML = intPreferencesKey("onboarding_hydration_goal_ml")
        val AGE_RANGE = stringPreferencesKey("onboarding_age_range")
        val HEIGHT_CM = intPreferencesKey("onboarding_height_cm")
        val STARTING_WEIGHT_KG = stringPreferencesKey("onboarding_starting_weight_kg")
        val LAST_SYNC_TIME = longPreferencesKey("last_sync_time")

        val MORNING_MOTIVATION_ENABLED = booleanPreferencesKey("morning_motivation_enabled")
        val MORNING_MOTIVATION_TIME = stringPreferencesKey("morning_motivation_time")
        val AFTERNOON_MOTIVATION_ENABLED = booleanPreferencesKey("afternoon_motivation_enabled")
        val AFTERNOON_MOTIVATION_TIME = stringPreferencesKey("afternoon_motivation_time")
        val EVENING_MOTIVATION_ENABLED = booleanPreferencesKey("evening_motivation_enabled")
        val EVENING_MOTIVATION_TIME = stringPreferencesKey("evening_motivation_time")
        val QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val QUIET_HOURS_START = stringPreferencesKey("quiet_hours_start")
        val QUIET_HOURS_END = stringPreferencesKey("quiet_hours_end")
        val WEEKLY_REPORT_ENABLED = booleanPreferencesKey("weekly_report_enabled")
        val JOURNAL_REMINDER_ENABLED = booleanPreferencesKey("journal_reminder_enabled")
        val JOURNAL_REMINDER_TIME = stringPreferencesKey("journal_reminder_time")
        val RECOVERY_REMINDER_ENABLED = booleanPreferencesKey("recovery_reminder_enabled")
        val RECOVERY_REMINDER_TIME = stringPreferencesKey("recovery_reminder_time")

        val THEME_MODE = stringPreferencesKey("theme_mode")
        val THEME_PALETTE = stringPreferencesKey("theme_palette")
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
        val USE_24_HOUR_TIME = booleanPreferencesKey("use_24_hour_time")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val FASTING_ENABLED = booleanPreferencesKey("fasting_enabled")
        val AI_COACH_ENABLED = booleanPreferencesKey("ai_coach_enabled")
        val JOURNAL_CLOUD_SYNC_ENABLED = booleanPreferencesKey("journal_cloud_sync_enabled")
    }

    val preferencesFlow: Flow<AppUserPreferences> = context.dataStore.data.map { prefs ->
        val rawAnonKey = prefs[PreferencesKeys.SUPABASE_ANON_KEY] ?: ""
        val decryptedAnonKey = if (rawAnonKey.isNotBlank()) KeystoreHelper.decrypt(rawAnonKey) else ""
        val themeMode = runCatching {
            ThemeMode.valueOf(prefs[PreferencesKeys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)
        val accentColor = runCatching {
            AccentColor.valueOf(prefs[PreferencesKeys.ACCENT_COLOR] ?: AccentColor.COBALT.name)
        }.getOrDefault(AccentColor.COBALT)
        val unitSystem = runCatching {
            UnitSystem.valueOf(prefs[PreferencesKeys.UNIT_SYSTEM] ?: UnitSystem.METRIC.name)
        }.getOrDefault(UnitSystem.METRIC)

        AppUserPreferences(
            userName = prefs[PreferencesKeys.USER_NAME] ?: "Member",
            stepGoal = prefs[PreferencesKeys.STEP_GOAL] ?: 10000,
            themeMode = themeMode,
            themePalette = prefs[PreferencesKeys.THEME_PALETTE] ?: "LIGHT",
            accentColor = accentColor,
            unitSystem = unitSystem,
            use24HourTime = prefs[PreferencesKeys.USE_24_HOUR_TIME] ?: true,
            hasCompletedOnboarding = prefs[PreferencesKeys.ONBOARDING_COMPLETED] ?: false,
            onboardingStep = prefs[PreferencesKeys.ONBOARDING_STEP] ?: 0,
            primaryGoal = prefs[PreferencesKeys.PRIMARY_GOAL] ?: "",
            secondaryGoals = prefs[PreferencesKeys.SECONDARY_GOALS] ?: "",
            experienceLevel = prefs[PreferencesKeys.EXPERIENCE_LEVEL] ?: "Beginner",
            coachingStyle = prefs[PreferencesKeys.COACHING_STYLE] ?: "BALANCED",
            workoutLocation = prefs[PreferencesKeys.WORKOUT_LOCATION] ?: "Bodyweight only",
            workoutDaysPerWeek = prefs[PreferencesKeys.WORKOUT_DAYS_PER_WEEK] ?: 3,
            workoutDurationMinutes = prefs[PreferencesKeys.WORKOUT_DURATION_MINUTES] ?: 30,
            dietaryPreference = prefs[PreferencesKeys.DIETARY_PREFERENCE] ?: "Balanced",
            hydrationGoalMl = prefs[PreferencesKeys.HYDRATION_GOAL_ML] ?: 2500,
            ageRange = prefs[PreferencesKeys.AGE_RANGE] ?: "",
            heightCm = prefs[PreferencesKeys.HEIGHT_CM] ?: 0,
            startingWeightKg = prefs[PreferencesKeys.STARTING_WEIGHT_KG]?.toFloatOrNull() ?: 0f,
            isFastingEnabled = prefs[PreferencesKeys.FASTING_ENABLED] ?: false,
            isAiCoachEnabled = prefs[PreferencesKeys.AI_COACH_ENABLED] ?: true,
            isJournalCloudSyncEnabled = prefs[PreferencesKeys.JOURNAL_CLOUD_SYNC_ENABLED] ?: false,
            isNotificationsEnabled = prefs[PreferencesKeys.NOTIFICATIONS_ENABLED] ?: true,
            morningSkincareReminder = prefs[PreferencesKeys.REMINDER_MORNING_SKINCARE] ?: "08:00",
            nightSkincareReminder = prefs[PreferencesKeys.REMINDER_NIGHT_SKINCARE] ?: "21:30",
            studyReminder = prefs[PreferencesKeys.REMINDER_STUDY] ?: "17:00",
            workoutReminder = prefs[PreferencesKeys.REMINDER_WORKOUT] ?: "18:30",
            dailyReviewReminder = prefs[PreferencesKeys.REMINDER_DAILY_REVIEW] ?: "22:00",
            weightReminder = prefs[PreferencesKeys.REMINDER_WEIGHT] ?: "07:30",
            stepGoalReminder = prefs[PreferencesKeys.REMINDER_STEP_GOAL] ?: "20:00",
            defaultFastingHours = prefs[PreferencesKeys.FASTING_HOURS] ?: 16,
            isUnderageNoticeAccepted = prefs[PreferencesKeys.UNDERAGE_NOTICE] ?: false,
            supabaseUrl = prefs[PreferencesKeys.SUPABASE_URL] ?: "",
            supabaseAnonKey = decryptedAnonKey,
            supabaseAccessToken = (prefs[PreferencesKeys.SUPABASE_ACCESS_TOKEN] ?: "").let { if (it.isNotBlank()) KeystoreHelper.decrypt(it) else "" },
            supabaseAuthUserId = prefs[PreferencesKeys.SUPABASE_AUTH_USER_ID] ?: "",
            lastSyncTimestamp = prefs[PreferencesKeys.LAST_SYNC_TIME] ?: 0L,

            isMorningMotivationEnabled = prefs[PreferencesKeys.MORNING_MOTIVATION_ENABLED] ?: true,
            morningMotivationTime = prefs[PreferencesKeys.MORNING_MOTIVATION_TIME] ?: "07:00",
            isAfternoonMotivationEnabled = prefs[PreferencesKeys.AFTERNOON_MOTIVATION_ENABLED] ?: false,
            afternoonMotivationTime = prefs[PreferencesKeys.AFTERNOON_MOTIVATION_TIME] ?: "13:30",
            isEveningMotivationEnabled = prefs[PreferencesKeys.EVENING_MOTIVATION_ENABLED] ?: true,
            eveningMotivationTime = prefs[PreferencesKeys.EVENING_MOTIVATION_TIME] ?: "19:00",
            isQuietHoursEnabled = prefs[PreferencesKeys.QUIET_HOURS_ENABLED] ?: true,
            quietHoursStart = prefs[PreferencesKeys.QUIET_HOURS_START] ?: "23:00",
            quietHoursEnd = prefs[PreferencesKeys.QUIET_HOURS_END] ?: "06:30",
            isWeeklyReportNotificationEnabled = prefs[PreferencesKeys.WEEKLY_REPORT_ENABLED] ?: true,
            isJournalReminderEnabled = prefs[PreferencesKeys.JOURNAL_REMINDER_ENABLED] ?: true,
            journalReminderTime = prefs[PreferencesKeys.JOURNAL_REMINDER_TIME] ?: "21:45",
            isRecoveryReminderEnabled = prefs[PreferencesKeys.RECOVERY_REMINDER_ENABLED] ?: true,
            recoveryReminderTime = prefs[PreferencesKeys.RECOVERY_REMINDER_TIME] ?: "22:15"
        )
    }

    suspend fun updateUserName(name: String) {
        context.dataStore.edit { it[PreferencesKeys.USER_NAME] = name }
    }

    suspend fun updateStepGoal(goal: Int) {
        context.dataStore.edit { it[PreferencesKeys.STEP_GOAL] = goal }
    }

    suspend fun updateCoachingStyle(style: String) {
        context.dataStore.edit { it[PreferencesKeys.COACHING_STYLE] = style }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun updateReminderTime(keyName: String, time: String) {
        context.dataStore.edit { prefs ->
            when (keyName) {
                "morning_skincare" -> prefs[PreferencesKeys.REMINDER_MORNING_SKINCARE] = time
                "night_skincare" -> prefs[PreferencesKeys.REMINDER_NIGHT_SKINCARE] = time
                "study" -> prefs[PreferencesKeys.REMINDER_STUDY] = time
                "workout" -> prefs[PreferencesKeys.REMINDER_WORKOUT] = time
                "daily_review" -> prefs[PreferencesKeys.REMINDER_DAILY_REVIEW] = time
                "weight" -> prefs[PreferencesKeys.REMINDER_WEIGHT] = time
                "step_goal" -> prefs[PreferencesKeys.REMINDER_STEP_GOAL] = time
                "morning_motivation" -> prefs[PreferencesKeys.MORNING_MOTIVATION_TIME] = time
                "afternoon_motivation" -> prefs[PreferencesKeys.AFTERNOON_MOTIVATION_TIME] = time
                "evening_motivation" -> prefs[PreferencesKeys.EVENING_MOTIVATION_TIME] = time
                "journal_reminder" -> prefs[PreferencesKeys.JOURNAL_REMINDER_TIME] = time
                "recovery_reminder" -> prefs[PreferencesKeys.RECOVERY_REMINDER_TIME] = time
                "quiet_start" -> prefs[PreferencesKeys.QUIET_HOURS_START] = time
                "quiet_end" -> prefs[PreferencesKeys.QUIET_HOURS_END] = time
            }
        }
    }

    suspend fun toggleNotificationSetting(keyName: String, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (keyName) {
                "morning_motivation" -> prefs[PreferencesKeys.MORNING_MOTIVATION_ENABLED] = enabled
                "afternoon_motivation" -> prefs[PreferencesKeys.AFTERNOON_MOTIVATION_ENABLED] = enabled
                "evening_motivation" -> prefs[PreferencesKeys.EVENING_MOTIVATION_ENABLED] = enabled
                "quiet_hours" -> prefs[PreferencesKeys.QUIET_HOURS_ENABLED] = enabled
                "weekly_report" -> prefs[PreferencesKeys.WEEKLY_REPORT_ENABLED] = enabled
                "journal" -> prefs[PreferencesKeys.JOURNAL_REMINDER_ENABLED] = enabled
                "recovery" -> prefs[PreferencesKeys.RECOVERY_REMINDER_ENABLED] = enabled
            }
        }
    }

    suspend fun updateFastingHours(hours: Int) {
        context.dataStore.edit { it[PreferencesKeys.FASTING_HOURS] = hours }
    }

    suspend fun setUnderageNoticeAccepted(accepted: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.UNDERAGE_NOTICE] = accepted }
    }

    suspend fun updateSupabaseConfig(url: String, anonKey: String) {
        val encryptedKey = if (anonKey.isNotBlank()) KeystoreHelper.encrypt(anonKey) else ""
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.SUPABASE_URL] = url
            prefs[PreferencesKeys.SUPABASE_ANON_KEY] = encryptedKey
        }
    }

    suspend fun clearSupabaseConfig() {
        context.dataStore.edit { prefs ->
            prefs.remove(PreferencesKeys.SUPABASE_URL)
            prefs.remove(PreferencesKeys.SUPABASE_ANON_KEY)
            prefs.remove(PreferencesKeys.SUPABASE_ACCESS_TOKEN)
            prefs.remove(PreferencesKeys.SUPABASE_AUTH_USER_ID)
            prefs.remove(PreferencesKeys.LAST_SYNC_TIME)
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[PreferencesKeys.THEME_MODE] = mode.name }
    }

    suspend fun updateThemePalette(palette: String) {
        context.dataStore.edit { it[PreferencesKeys.THEME_PALETTE] = palette }
    }

    suspend fun updateAccentColor(accent: AccentColor) {
        context.dataStore.edit { it[PreferencesKeys.ACCENT_COLOR] = accent.name }
    }

    suspend fun updateUnitSystem(unitSystem: UnitSystem) {
        context.dataStore.edit { it[PreferencesKeys.UNIT_SYSTEM] = unitSystem.name }
    }

    suspend fun setUse24HourTime(use24Hour: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.USE_24_HOUR_TIME] = use24Hour }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun updateOnboardingStep(step: Int) {
        context.dataStore.edit { it[PreferencesKeys.ONBOARDING_STEP] = step.coerceIn(0, 7) }
    }

    suspend fun updateOnboardingProfile(
        primaryGoal: String,
        secondaryGoals: String,
        experienceLevel: String,
        workoutLocation: String,
        workoutDaysPerWeek: Int,
        workoutDurationMinutes: Int,
        dietaryPreference: String,
        hydrationGoalMl: Int,
        ageRange: String = "",
        heightCm: Int = 0,
        startingWeightKg: Float = 0f
    ) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.PRIMARY_GOAL] = primaryGoal
            prefs[PreferencesKeys.SECONDARY_GOALS] = secondaryGoals
            prefs[PreferencesKeys.EXPERIENCE_LEVEL] = experienceLevel
            prefs[PreferencesKeys.WORKOUT_LOCATION] = workoutLocation
            prefs[PreferencesKeys.WORKOUT_DAYS_PER_WEEK] = workoutDaysPerWeek.coerceIn(1, 7)
            prefs[PreferencesKeys.WORKOUT_DURATION_MINUTES] = workoutDurationMinutes.coerceIn(10, 180)
            prefs[PreferencesKeys.DIETARY_PREFERENCE] = dietaryPreference
            prefs[PreferencesKeys.HYDRATION_GOAL_ML] = hydrationGoalMl.coerceIn(1000, 6000)
            prefs[PreferencesKeys.AGE_RANGE] = ageRange
            prefs[PreferencesKeys.HEIGHT_CM] = heightCm.coerceAtLeast(0)
            prefs[PreferencesKeys.STARTING_WEIGHT_KG] = startingWeightKg.coerceAtLeast(0f).toString()
        }
    }

    suspend fun setFastingEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.FASTING_ENABLED] = enabled }
    }

    suspend fun setAiCoachEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.AI_COACH_ENABLED] = enabled }
    }

    suspend fun setJournalCloudSyncEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.JOURNAL_CLOUD_SYNC_ENABLED] = enabled }
    }

    suspend fun resetAllPreferences() {
        context.dataStore.edit { it.clear() }
    }

    suspend fun updateSupabaseAuth(
        accessToken: String,
        authUserId: String,
        refreshToken: String = "",
        expiresAt: Long = 0L
    ) {
        val encryptedToken = if (accessToken.isNotBlank()) KeystoreHelper.encryptOrNull(accessToken) ?: return else ""
        val encryptedRefresh = if (refreshToken.isNotBlank()) KeystoreHelper.encryptOrNull(refreshToken) ?: "" else ""
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.SUPABASE_ACCESS_TOKEN] = encryptedToken
            prefs[PreferencesKeys.SUPABASE_AUTH_USER_ID] = authUserId
            if (encryptedRefresh.isNotBlank()) {
                prefs[PreferencesKeys.SUPABASE_REFRESH_TOKEN] = encryptedRefresh
            }
            if (expiresAt > 0L) {
                prefs[PreferencesKeys.SUPABASE_TOKEN_EXPIRES_AT] = expiresAt
            }
        }
    }
    suspend fun updateLastSyncTime(timestamp: Long) {
        context.dataStore.edit { it[PreferencesKeys.LAST_SYNC_TIME] = timestamp }
    }
}
