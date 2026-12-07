<p align="center">
  <img src="docs/images/paceup-banner.svg" alt="PACEUP — Your pace. Your progress." width="100%" />
</p>

<h1 align="center">PACEUP (v3.0.0)</h1>
<p align="center"><strong>Your pace. Your progress.</strong></p>
<p align="center">
  An offline-first native Android fitness, workout, nutrition, habits, and personal progress companion built with Kotlin, Jetpack Compose, Material 3, and Room SQLite.
</p>

<p align="center">
  <a href="https://github.com/Vnagajagadeesh/PACEUP/actions/workflows/android-ci.yml"><img src="https://github.com/Vnagajagadeesh/PACEUP/actions/workflows/android-ci.yml/badge.svg?branch=feat%2Fpaceup-3.0.0" alt="Android CI" /></a>
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026--34)-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20%2B%20Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Database-Room%20SQLite%20v4-00599C?style=flat-square&logo=sqlite&logoColor=white" alt="Room v4" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-38BDF8?style=flat-square" alt="License: MIT" /></a>
</p>

---

## Overview

**PACEUP** is a privacy-first, offline-capable Android application designed to unify daily fitness tracking, structured workouts, nutrition & hydration logging, long-term goals, habit discipline, and recovery insights in one clean interface.

- **Local-First & Private by Default:** Works completely offline with no forced account creation. Private journal entries remain excluded from cloud sync unless explicitly opted in.
- **Seamless In-Place Upgrade Continuity:** Evolved from **FITNESS (1.x)** and **Cadence (2.x)** into **PACEUP (3.0.0)** while preserving `applicationId = com.jd.fitness`, the release signing certificate, and all historical user records via non-destructive Room migrations (`MIGRATION_1_2` → `MIGRATION_2_3` → `MIGRATION_3_4`).

---

## Feature Highlights (v3.0.0)

1. **Workout Builder (`WorkoutScreen`):** Seeded 12-exercise library plus custom exercises, muscle-group filtering, routine builder, live set/rep/weight logging (`kg` / `lb`), isolated 1-second rest timer, and transactional workout history.
2. **Nutrition & Water Tracker (`NutritionScreen`):** Daily calorie & macro logging with explicit `ESTIMATE` vs `VERIFIED` labels, editable food entries, and quick water intake logging (`+250 ml`, `+500 ml`) with 7-day averages.
3. **Long-Term Goals (`GoalsScreen`):** Custom goals across categories, target dates, milestone tracking, archiving, and progress-preserving goal edits (`GoalCalculator.applyGoalEdit`).
4. **Daily Habits, Challenge & Editable Fasting:** 90-day discipline challenge, habit streaks, retrospective calendar editing, and timezone-aware editable fasting tracker with overlap validation and Snackbar Undo.
5. **Home Screen Summary Widget (`CadenceSummaryWidgetProvider`):** Glanceable daily summary for habits, step goal progress, hydration, and workouts, refreshed by `DailySyncWorker`.
6. **Health Connect Integration:** Optional background and on-demand step, sleep, and exercise synchronization with interval deduplication (`HealthConnectManager`).
7. **Conflict-Aware Cloud Sync & Portable Backups:** Optional HTTPS-only Supabase sync using `SyncConflictResolver` (`updatedAt` timestamps + `isDeleted` tombstones) alongside JSON backup/restore (`PACEUP`, `Cadence`, and `FITNESS 1.x` formats).
8. **Adaptive Themes & Reporting:** Instant switching across System, Light, Dark, AMOLED Black, 5 accent palettes, Android 12+ Dynamic Color, and weekly PDF report export (`PdfDocument`).

---

## Technology Stack

| Layer | Technologies |
| :--- | :--- |
| **Language & Concurrency** | Kotlin, Coroutines, `StateFlow` / `Flow` |
| **UI & Design System** | Jetpack Compose, Material 3, Navigation Compose |
| **Local Persistence** | Room SQLite (`v4`, KSP), Preferences DataStore |
| **Background & Health** | WorkManager (`DailySyncWorker`), Android Health Connect |
| **Security** | `AndroidKeyStore` AES-256-GCM (`KeystoreHelper`), HTTPS-only transport, `allowBackup="false"` |
| **Optional Cloud Sync** | Supabase REST & Auth (`kotlinx.serialization`, OkHttp) |
| **Testing** | JUnit 4, Robolectric / WorkManager Testing, `sqlite-jdbc` migration tests, Android Lint |

---

## Architecture & Database Migrations

- **Architecture:** Clean modular separation with Room DAOs/entities, `FitnessRepository`, domain-pure Kotlin calculators (`WorkoutCalculator`, `NutritionCalculator`, `GoalCalculator`, `WidgetDataFormatter`, `SyncConflictResolver`), and `ViewModel` state holders.
- **Database Schema (`fitness_database.db`, Room v4):**
  - `MIGRATION_1_2` → `MIGRATION_2_3` → `MIGRATION_3_4` (non-destructive, zero `DROP` statements).
  - v4 adds 8 relational tables (`exercises`, `workout_routines`, `workout_routine_exercises`, `workout_sessions`, `workout_sets`, `food_entries`, `water_logs`, `goals`) with foreign keys, cascade rules, indices, and `syncId` / `updatedAt` / `isDeleted` sync metadata.
  - Schema JSON exported under `app/schemas/com.jd.fitness.data.local.FitnessDatabase/`.

---

## Health Connect, Backup & Sync

- **Health Connect:** Declares `READ_STEPS`, `READ_SLEEP`, and `READ_EXERCISE` with explicit runtime permission checks and interval deduplication so repeated 6-hour `DailySyncWorker` runs do not double-count steps.
- **Backup & Restore:** `BackupJsonValidator` validates JSON structure, `exportVersion >= 1`, and a 10 MB safety ceiling before restoring. Accepts `PACEUP`, `Cadence`, and `FITNESS 1.x` exports.
- **Cloud Sync (Optional):** Configured by the user in Settings; credentials are encrypted via `AndroidKeyStore` (`KeystoreHelper`). Never required for offline operation.

---

## Building & Testing

### Prerequisites
- JDK 17
- Android SDK (API 26–34)

### Commands (Windows PowerShell)

```powershell
# Run JVM unit & Room migration tests
.\gradlew.bat testDebugUnitTest

# Run Android Lint (debug & release vital)
.\gradlew.bat lintDebug
.\gradlew.bat lintVitalRelease

# Build Debug APK
.\gradlew.bat assembleDebug

# Build Signed Release APK (requires signing env vars)
.\gradlew.bat assembleRelease
```

---

## Verified Quality & Release Status (v3.0.0)

| Check | Status | Details |
| :--- | :--- | :--- |
| **Unit & Migration Tests (`testDebugUnitTest`)** | Passed | **66 tests, 0 failures, 0 skipped** (`0.721s`), covering Room `v2→v3` & `v3→v4` migrations, backup validation, `DailySyncWorker`, Health Connect deduplication, Workout, Nutrition, Goal, Widget, and `SyncConflictResolver` tests |
| **Android Lint (`lintDebug` & `lintVitalRelease`)** | Passed | 0 fatal errors |
| **Signed Release Build (`assembleRelease`)** | Passed | `PACEUP-3.0.0-release.apk` (`2,220,811` bytes, `com.jd.fitness`, `versionCode = 5`, `versionName = 3.0.0`) |
| **Physical-Device Upgrade Validation** | Pending | On-hardware `adb install -r` smoke test on POCO X7 Pro has not yet been executed |

---

## Project Structure

```text
app/src/main/java/com/jd/fitness/
├── data/
│   ├── backup/         # BackupManager, BackupModels, LegacyMigrationManager
│   ├── health/         # HealthConnectManager & deduplication
│   ├── local/          # FitnessDatabase (v4), DAOs, Entities, MIGRATION_3_4
│   ├── preferences/    # DataStore UserPreferencesRepository
│   ├── repository/     # FitnessRepository & AI Coach engine
│   ├── security/       # KeystoreHelper (AndroidKeyStore AES-256-GCM)
│   ├── sync/           # SupabaseManager & SyncConflictResolver
│   └── worker/         # DailySyncWorker (6h periodic WorkManager sync)
├── notification/       # NotificationScheduler & NotificationReceiver
└── ui/
    ├── components/     # BrandComponents, HolographicComponents, shared UI
    ├── navigation/     # Screen routes & AppNavigation
    ├── screens/        # Dashboard, Workout, Nutrition, Goals, Fasting, Habits, Settings, etc.
    ├── theme/          # Color, Theme, Type (Light, Dark, AMOLED, Dynamic)
    └── widget/         # CadenceSummaryWidgetProvider & WidgetDataFormatter
```

---

## Roadmap

- Complete physical-device in-place upgrade smoke testing (`2.x` → `3.0.0`) via ADB.
- Add Compose UI instrumentation tests (`androidTest`) for Workout, Nutrition, and Goals flows.
- Add per-exercise historical personal-record progression charts inside `WorkoutScreen`.
- Publish the verified `v3.0.0` GitHub Release after on-device validation.

---

## Documentation & Contributing

- [`PACEUP_3.0_BRANDING_FINAL_REPORT.md`](PACEUP_3.0_BRANDING_FINAL_REPORT.md) — Brand transformation & release verification report
- [`CADENCE_3.0_FINAL_REPORT.md`](CADENCE_3.0_FINAL_REPORT.md) — 3.0.0 engineering milestone report
- [`SECURITY.md`](SECURITY.md) & [`SECURITY_REPORT.md`](SECURITY_REPORT.md) — Security architecture and audit
- [`HEALTH_CONNECT_SETUP.md`](HEALTH_CONNECT_SETUP.md) — Health Connect integration guide
- [`SUPABASE_SETUP.md`](SUPABASE_SETUP.md) — Optional Supabase sync & RLS setup
- [`CONTRIBUTING.md`](CONTRIBUTING.md) — Contribution guidelines
