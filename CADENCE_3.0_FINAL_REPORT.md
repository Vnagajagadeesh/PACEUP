# Cadence 3.0.0 — Final Engineering & Release Report

**Branch:** `feat/cadence-3.0.0` (branched from `feat/cadence-2.1.0` @ `e223457`)  
**Target Version:** `3.0.0` (`versionCode = 5`, `com.jd.fitness`)  
**Date:** 2026-12-07  

---

## 1. Architecture Changes
- **Room Database v4 (`FitnessDatabase.kt`):** Added 8 relational entities across 3 new DAOs (`WorkoutDao`, `NutritionDao`, `GoalDao`) with foreign keys, cascade deletes, query indices, and `syncId`/`updatedAt`/`isDeleted` sync metadata.
- **Navigation & Dashboard Integration:** Added `Screen.Workout`, `Screen.Nutrition`, and `Screen.Goals` routes to `AppNavigation.kt` and shortcuts to `DashboardScreen.kt`.
- **Isolated Timers & Pure Calculators:** Kept live rest timer (`WorkoutViewModel.restSecondsLeft`) isolated from outer lists, and placed domain math in pure-Kotlin calculators (`WorkoutCalculator`, `NutritionCalculator`, `GoalCalculator`, `WidgetDataFormatter`, `SyncConflictResolver`).
- **Home Screen Widget:** Evaluated Jetpack Glance vs `AppWidgetProvider`; selected standard `AppWidgetProvider` (`CadenceSummaryWidgetProvider`) to avoid adding external Glance dependencies while supporting WorkManager refresh and stale-state fallback.
- **Conflict-Aware Sync:** Replaced blind whole-snapshot overwrites in `SupabaseManager` with `SyncConflictResolver.mergePayloads(...)` honoring `updatedAt` timestamps and `isDeleted` tombstones.

---

## 2. Features Implemented
1. **Workout Builder (`WorkoutScreen`, `WorkoutViewModel`, `WorkoutCalculator`):**
   - Seeded 12-exercise library + custom exercise creation, muscle group filtering, routine builder, live set/rep/weight logging (Metric `kg` / Imperial `lb`), isolated rest timer, transactional session saving, and workout history.
2. **Nutrition & Water Tracker (`NutritionScreen`, `NutritionViewModel`, `NutritionCalculator`):**
   - Daily calorie & macro (protein/carbs/fat) logging, editable food entries, explicit `ESTIMATE` vs `VERIFIED` badges (no fabricated values or extreme calorie targets), and quick water logging (`+250ml`, `+500ml`) with 7-day average and `L`/`fl oz` formatting.
3. **Long-Term Goals (`GoalsScreen`, `GoalViewModel`, `GoalCalculator`):**
   - Custom goals, categories, target dates, milestone tracking, progress increments, archiving, and progress-preserving goal edits (`GoalCalculator.applyGoalEdit` never resets `currentValue`).
4. **Home Screen Summary Widget (`CadenceSummaryWidgetProvider`, `WidgetDataFormatter`):**
   - Displays daily habits completion, steps vs goal, water intake, and today's workout count with one-tap launch and `DailySyncWorker` refresh.
5. **Conflict-Aware Multi-Device Sync (`SyncConflictResolver`, `SupabaseManager`):**
   - Merges local and remote `SyncPayload` records by `syncId` (`updatedAt` wins, `isDeleted` tombstones preserved) and prevents duplicate step/entity records.

---

## 3. Database Migration Details (`MIGRATION_3_4`)
- **Path:** Room `version = 3` → `version = 4` (`exportSchema = true`, `app/schemas/.../4.json` generated).
- **New Tables:** `exercises`, `workout_routines`, `workout_routine_exercises` (FKs to `workout_routines` & `exercises`), `workout_sessions`, `workout_sets` (FKs to `workout_sessions` & `exercises`), `food_entries`, `water_logs`, `goals`.
- **Safety:** Zero `DROP` or destructive statements; all existing v1–v3 user data (`habits`, `habit_logs`, `weight_logs`, `step_logs`, `fasting_sessions`, `journal_entries`, etc.) preserved intact. Verified via `DatabaseMigration3To4Test` on in-memory SQLite (`sqlite-jdbc`).

---

## 4. Files Changed (Highlights)
- **Entities & DAOs:** `WorkoutEntities.kt`, `NutritionEntities.kt`, `GoalEntity.kt`, `WorkoutDao.kt`, `NutritionDao.kt`, `GoalDao.kt`, `FitnessDatabase.kt`
- **Backup & Sync:** `BackupModels.kt`, `BackupManager.kt`, `SyncModels.kt`, `SyncConflictResolver.kt`, `SupabaseManager.kt`, `DailySyncWorker.kt`
- **UI & ViewModels:** `WorkoutCalculator.kt`, `WorkoutViewModel.kt`, `WorkoutScreen.kt`, `NutritionCalculator.kt`, `NutritionViewModel.kt`, `NutritionScreen.kt`, `GoalCalculator.kt`, `GoalViewModel.kt`, `GoalsScreen.kt`, `WidgetDataFormatter.kt`, `CadenceSummaryWidgetProvider.kt`, `Screen.kt`, `AppNavigation.kt`, `DashboardScreen.kt`
- **Resources & Config:** `app/build.gradle.kts`, `AndroidManifest.xml`, `cadence_summary_widget.xml`, `cadence_widget_info.xml`
- **Tests:** `DatabaseMigration3To4Test.kt`, `WorkoutCalculationTest.kt`, `NutritionCalculationTest.kt`, `GoalCalculationTest.kt`, `WidgetDataTest.kt`, `SyncConflictResolverTest.kt`

---

## 5. Test Results
- **`./gradlew.bat testDebugUnitTest`:** **65 tests, 0 failures, 0 ignored** (`0.906s`)
  - Includes `DatabaseMigrationTest` (v2→v3), `DatabaseMigration3To4Test` (v3→v4), `WorkoutCalculationTest`, `NutritionCalculationTest`, `GoalCalculationTest`, `WidgetDataTest`, `SyncConflictResolverTest`, `BackupValidationTest`, `DailySyncWorkerTest`, `HealthConnectDeduplicationTest`, `ProductionCoreTests`, `FastingCalculationTest`, `RecoveryCalculationTest`, `MilestonesCalculationTest`, `WeeklyReportCalculationTest`, `CoachAdaptiveEngineTest`, `HabitStreakTest`, `ChallengeCalculationTest`, `LegacyMigrationValidationTest`.
- **`lintDebug` & `lintVitalRelease`:** Passed with 0 fatal errors.

---

## 6. Security Findings
- All new Supabase sync paths continue to enforce `https://`, Supabase Auth JWT (`Bearer` token), `AndroidKeyStore` AES-256-GCM credential encryption, `allowBackup="false"`, and opt-in-only journal sync.
- `CadenceSummaryWidgetProvider` is `exported="true"` (required by Android `AppWidgetManager` for `APPWIDGET_UPDATE` broadcasts) and exposes only summary counts via `RemoteViews` with no sensitive journal/credential data.

---

## 7. Performance Findings
- `WorkoutViewModel` isolates the rest timer countdown to its own `StateFlow<Int>` so 1-second ticks only recompose `RestTimerBanner`.
- `CadenceSummaryWidgetProvider.onUpdate` uses `goAsync()` on `Dispatchers.IO` and `DailySyncWorker` runs on a 6-hour periodic schedule with `setRequiresBatteryNotLow(true)`.
- Release APK uses R8 minification and resource shrinking (`2,218,183` bytes).

---

## 8. APK Information (`Cadence-3.0.0-release.apk`)
- **File:** `Cadence-3.0.0-release.apk` (**2,218,183 bytes**)
- **SHA-256 Checksum:** `72ECFEB1C1199BCD499C29C899BE33663C9737454C4BA7F0CFE3FCC882CFE297`
- **Package & Version:** `com.jd.fitness`, `versionCode='5'`, `versionName='3.0.0'`, `application-label:'Cadence'`, `minSdk='26'`, `targetSdk='34'`
- **Signing Certificate:** `SHA-256: 0057ce1587080d1466227d97389d09b42711eb240ae82aa112deadabc71408b7` (verified identical to `v1.2.0`, `v2.0.0`, and `2.1.0`)

---

## 9. Remaining Limitations
- **On-Device ADB Testing:** No Android device/emulator was attached via ADB, so on-hardware `MIGRATION_3_4`, Home Screen Widget rendering, and live `3.0.0` upgrade smoke testing remain unverified on physical hardware until approved and installed.
- **UI & Room `MigrationTestHelper` Instrumentation Tests:** Migration and domain logic were verified via JVM unit tests (`sqlite-jdbc` + JUnit 4); Compose UI instrumentation tests (`androidTest`) were not run without an emulator/device.

---

## 10. Next Recommended Improvements
1. Smoke-test `Cadence-3.0.0-release.apk` on a connected Android 14 device (`adb install -r`) after exporting a backup.
2. Add Compose UI instrumentation tests (`androidTest`) for Workout, Nutrition, and Goals flows.
3. Add per-exercise historical PR progress charts inside `WorkoutScreen`.
