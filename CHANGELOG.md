# Changelog

All notable changes to **PACEUP** (formerly **Cadence** `2.x` and **FITNESS** `1.x`) are documented in this file.

---

## [3.0.0] — 2026-12-07 (Release Candidate — Pending On-Device Upgrade Validation)

### Brand Transformation (Cadence → PACEUP)
- Rebranded application to **PACEUP — Your pace. Your progress.** across launcher label, adaptive & monochrome vector icons, cold-start & Compose splash views, onboarding, dashboard, AI coach, settings, notifications, PDF/text weekly reports, motivation share sheets, and Home Screen Summary Widget.
- Preserved `applicationId = com.jd.fitness`, release signing certificate (`0057ce1587080d1466227d97389d09b42711eb240ae82aa112deadabc71408b7`), `KeystoreHelper.KEY_ALIAS`, `DailySyncWorker.WORK_NAME`, notification channel ID, and widget component ID for seamless in-place upgrades.

### New Modules & Engineering (Room v4)
- **Room Database v4 (`MIGRATION_3_4`):** Non-destructive migration adding 8 relational entities (`exercises`, `workout_routines`, `workout_routine_exercises`, `workout_sessions`, `workout_sets`, `food_entries`, `water_logs`, `goals`) across `WorkoutDao`, `NutritionDao`, and `GoalDao` with exported `4.json` schema.
- **Workout Builder (`WorkoutScreen`):** 12 seeded exercises + custom exercises, muscle-group filtering, routine builder, live set/rep/weight logging (`kg`/`lb`), isolated 1-second rest timer, and transactional session saving.
- **Nutrition & Water Tracker (`NutritionScreen`):** Daily calorie & macro logging with `ESTIMATE` vs `VERIFIED` badges, editable food entries, and quick water intake logging (`+250 ml`, `+500 ml`).
- **Long-Term Goals (`GoalsScreen`):** Custom goals, categories, target dates, milestone tracking, archiving, and progress-preserving edits (`GoalCalculator.applyGoalEdit`).
- **Home Screen Summary Widget (`CadenceSummaryWidgetProvider`):** Glanceable daily habits, steps vs goal, water intake, and workout count, refreshed via `DailySyncWorker`.
- **Conflict-Aware Cloud Sync (`SyncConflictResolver`):** Merges local and remote `SyncPayload` v3 records by `syncId`, `updatedAt`, and `isDeleted` tombstones.
- **Automated Verification:** 66/66 unit & SQLite migration tests passing (`testDebugUnitTest`), `lintDebug` and `lintVitalRelease` clean, signed `PACEUP-3.0.0-release.apk` built (`2,220,811` bytes).

---

## [2.1.0] — 2026-12-07 (Release Candidate)
- Added `DailySyncWorker` (WorkManager 6-hour periodic Health Connect step sync with `requiresBatteryNotLow` constraint and runtime permission check).
- Added `BackupJsonValidator` (non-empty check, 10 MB safety limit, valid `exportVersion >= 1`).
- Added TalkBack accessibility semantics to 30-day consistency heatmap cells and resolved compiler warnings.
- Added `BackupValidationTest`, `DailySyncWorkerTest`, and `DatabaseMigrationTest` (`MIGRATION_2_3`).

---

## [2.0.0] — 2026-12-07 (Public Release)
- Rebranded **FITNESS 1.x** to **Cadence — Personal Wellness & Discipline** (`com.jd.fitness`).
- Added System/Light/Dark/AMOLED themes, 6 accent palettes, Metric/Imperial units, 3-step onboarding, editable Custom Fasting Tracker 3.0 (`MIGRATION_2_3`), Health Connect sleep/exercise reads, step interval deduplication, 30-day consistency heatmap, `AndroidKeyStore` AES-256-GCM credential encryption, and GitHub Actions CI.

---

## [1.2.0] — 2026-11-12
- Added Fasting Tracker 2.0, Recovery Centre, My Daily Plan, Discipline Milestones, Weekly Intelligence Reports (PDF), Private Journal, Motivation Hub, Adaptive Coach, and Room `MIGRATION_1_2`.

---

## [1.0.0] — 2026-11-08
- Initial native Android Kotlin/Jetpack Compose release with 90-day challenge, 13 habits, Health Connect steps, skincare, weight, and Supabase sync.
