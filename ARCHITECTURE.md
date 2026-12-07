# PACEUP 3.0.0 — Architecture Overview

**Product:** PACEUP — *Your pace. Your progress.*  
**Package ID:** `com.jd.fitness`  
**Current Version:** `3.0.0` (`versionCode = 5`, branch `feat/paceup-3.0.0`)  

---

## 1. High-Level Architecture (Verified in Source)

PACEUP uses a **single-activity MVVM + Repository + Domain Calculator** architecture in **Kotlin** (`1.9.24`) and **Jetpack Compose** (`BOM 2024.06.00`, **Material 3**):

```mermaid
flowchart TD
    UI["Jetpack Compose UI (Material 3, Light/Dark/AMOLED/Dynamic)"]
    NAV["AppNavigation.kt (NavHost + PaceUpSplashView)"]
    VM["Feature ViewModels (StateFlow)"]
    CALC["Pure Domain Calculators (Workout, Nutrition, Goal, Fasting, Widget, SyncConflictResolver)"]
    REPO["FitnessRepository + DAOs"]
    ROOM["Room SQLite (fitness_database.db, v4, MIGRATION_1_2 -> 2_3 -> 3_4)"]
    DS["DataStore Preferences + KeystoreHelper (AES-256-GCM)"]
    HC["HealthConnectManager (Steps, Sleep, Exercise + Deduplication)"]
    WM["DailySyncWorker (6h Periodic WorkManager)"]
    SUPA["SupabaseManager (HTTPS REST + Auth JWT)"]
    WIDGET["CadenceSummaryWidgetProvider (AppWidgetProvider -> PACEUP Widget)"]

    UI --> NAV
    NAV --> VM
    VM --> REPO
    VM --> CALC
    VM --> DS
    VM --> HC
    REPO --> ROOM
    WM --> HC
    WM --> ROOM
    WM --> WIDGET
    SUPA --> ROOM
    SUPA --> DS
```

---

## 2. Persistence & Non-Destructive Migrations

- **Room Database (`fitness_database.db`, version 4, `exportSchema = true`):**
  - `MIGRATION_1_2`: Added `fasting_meals`, `recovery_entries`, `planner_tasks`, `achievements`, `weekly_reports`, `journal_entries`, `coach_insights`, `motivation_quotes`.
  - `MIGRATION_2_3`: Added timezone/manual/audit columns to `fasting_sessions`; removed legacy alcohol/smoking default habits safely.
  - `MIGRATION_3_4`: Added 8 relational v3.0.0 tables (`exercises`, `workout_routines`, `workout_routine_exercises`, `workout_sessions`, `workout_sets`, `food_entries`, `water_logs`, `goals`) with foreign keys, cascade deletes, indices, and `syncId` / `updatedAt` / `isDeleted` sync metadata.
- **Preferences DataStore + Hardware Keystore:**
  - `UserPreferencesRepository` stores UI theme, accent, units, reminders, and onboarding state.
  - `KeystoreHelper` (`cadence_prefs_aes_key` in `AndroidKeyStore`) encrypts stored Supabase anon credentials with AES-256-GCM.

---

## 3. Sync, Backup & Security

- **Conflict-Aware Sync (`SyncConflictResolver`):** Merges local and remote `SyncPayload` v3 records by `syncId` using latest `updatedAt` and preserving `isDeleted` tombstones.
- **Backup & Restore (`BackupManager` & `LegacyMigrationManager`):** `BackupJsonValidator` enforces non-empty payloads, 10 MB size ceiling, and `exportVersion >= 1`; supports `PACEUP`, `Cadence`, and `FITNESS 1.x` exports.
- **Manifest Hardening:** `android:allowBackup="false"`, `android:usesCleartextTraffic="false"`, and runtime `POST_NOTIFICATIONS` / Health Connect permission checks.
