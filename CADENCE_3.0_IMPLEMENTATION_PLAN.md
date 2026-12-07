# Cadence 3.0.0 — Implementation Plan

**Branch:** `feat/cadence-3.0.0` (branched from `feat/cadence-2.1.0` @ `e223457`)  
**Target Version:** `3.0.0` (`versionCode = 5`, `com.jd.fitness`)  
**Database Upgrade:** Room `version = 3` → `version = 4` (`MIGRATION_3_4`)  

---

## 1. Audit Summary of Reusable Components
- **Design System:** `GlassCard`, `HolographicButton`, `NeonProgressBar`, `SubScreenHeader`, and `MaterialTheme.colorScheme` (System/Light/Dark/AMOLED + 6 accents).
- **Persistence & Security:** `FitnessDatabase` (`exportSchema = true`), `BackupJsonValidator`, `KeystoreHelper` (AndroidKeyStore AES-256-GCM), `UserPreferencesRepository` (Metric/Imperial `UnitSystem`, 12/24h time).
- **Integrations:** `HealthConnectManager` (Steps deduplication + Sleep + Exercise), `DailySyncWorker` (WorkManager 6h periodic sync), `SupabaseManager` (Auth JWT + HTTPS + scoped RLS).

---

## 2. Milestones & Architecture Plan

1. **Milestone 1 (Current):** Repository audit, branch setup (`feat/cadence-3.0.0`), `versionCode = 5`, `versionName = "3.0.0"`.
2. **Milestone 2 — Database Schema v4 & `MIGRATION_3_4`:**
   - Add `ExerciseEntity`, `WorkoutRoutineEntity`, `WorkoutRoutineExerciseEntity`, `WorkoutSessionEntity`, `WorkoutSetEntity`, `FoodEntryEntity`, `WaterLogEntity`, `GoalEntity` with foreign keys, indices, and sync metadata (`syncId`, `updatedAt`, `isDeleted`).
   - Add `WorkoutDao`, `NutritionDao`, `GoalDao`.
   - Implement non-destructive `MIGRATION_3_4`, update `BackupModels` / `SyncModels` / `BackupManager` / `SupabaseManager`, and verify with `DatabaseMigration3To4Test`.
3. **Milestone 3 — Workout Builder:**
   - Exercise library (seeded + custom), routine builder, live workout logging (sets/reps/weight in Metric or Imperial, isolated rest timer), workout history, volume/PR calculations (`WorkoutCalculator` + `WorkoutCalculationTest`).
4. **Milestone 4 — Nutrition & Water Tracker:**
   - Manual & estimated calorie/macro logging (`isEstimated` badge, no extreme calorie targets), water intake quick-add (+250ml, +500ml, custom) with daily/weekly summaries (`NutritionCalculator` + `NutritionCalculationTest`).
5. **Milestone 5 — Long-Term Goals:**
   - Custom goals, milestone count, target dates, progress updates without resetting historical progress when goals are edited, archiving (`GoalCalculator` + `GoalCalculationTest`).
6. **Milestone 6 — Home Screen Widgets:**
   - Evaluate Jetpack Glance vs `AppWidgetProvider`: use standard `AppWidgetProvider` (`CadenceSummaryWidgetProvider`) to avoid adding external Glance dependencies while supporting Light/Dark theming, Steps, Habits, Water, Today's Workout, and WorkManager refresh (`WidgetDataFormatter` + `WidgetDataTest`).
7. **Milestone 7 — Conflict-Aware Multi-Device Sync:**
   - Implement `SyncConflictResolver` with `updatedAt` last-write-wins, `isDeleted` tombstone handling, and duplicate `syncId` prevention so newer local/remote records are never silently discarded (`SyncConflictResolverTest`).
8. **Milestone 8 — QA, Lint, Signed Release APK & Final Report:**
   - Run `testDebugUnitTest`, `lintDebug`, `lintVitalRelease`, signed `assembleRelease` (`Cadence-3.0.0-release.apk`), and produce `CADENCE_3.0_FINAL_REPORT.md`.
