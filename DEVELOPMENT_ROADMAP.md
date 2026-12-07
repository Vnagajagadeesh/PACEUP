# Cadence 3.0 — Audit, Compatibility Matrix & Implementation Roadmap

**Audit Baseline:** Branch `feat/public-release-v2`, Commit `b08c323` (`v2.0.0`, `versionCode = 3`)  
**Status:** Audit & Planning Phase Only (No Cadence 3.0 features implemented yet)

---

## 1. Existing Feature Inventory

| Module | Current State | Source Evidence |
| :--- | :--- | :--- |
| **Habits & Streaks** | ✅ Complete | `HabitListScreen`, `HabitEditDialog`, `HabitDao`, `HabitStreakTest` |
| **90-Day Challenge** | ✅ Complete | `ChallengeScreen`, `ChallengeDao`, `ChallengeCalculationTest` |
| **Calendar & Retroactive Edit** | ✅ Complete | `CalendarScreen`, `CalendarViewModel` |
| **Fasting Tracker 3.0** | ✅ Complete | `FastingScreen`, `FastingViewModel`, `FastingCalculator`, `FastingCalculationTest` |
| **Weight Tracking** | ✅ Complete (Basic) | `WeightScreen`, `WeightDao`, Metric/Imperial display on Dashboard |
| **Skincare AM/PM** | ✅ Complete | `SkincareScreen`, `SkincareDao` |
| **Recovery Centre** | ✅ Complete (Basic) | `RecoveryScreen`, `RecoveryDao`, `RecoveryCalculationTest` |
| **My Daily Plan** | ✅ Complete (Basic) | `PlannerScreen`, `PlannerDao` |
| **Discipline Milestones** | ✅ Complete | `MilestonesScreen`, `AchievementDao`, `MilestonesCalculationTest` |
| **Weekly Intelligence Reports** | ✅ Complete | `WeeklyReportScreen`, `PdfDocument` export, `WeeklyReportCalculationTest` |
| **Private Journal** | ✅ Complete | `JournalScreen`, `JournalDao`, local-only default |
| **Motivation Hub** | ✅ Complete | `MotivationScreen`, `MotivationDao` |
| **Adaptive Coach** | ✅ Complete (Local Rule Engine) | `CoachScreen`, `FitnessRepository` coach logic, `CoachAdaptiveEngineTest` |
| **Health Connect** | ⚠️ Partial | `HealthConnectManager` reads `StepsRecord` only; missing Sleep, Exercise, Weight, HR, Hydration |
| **Themes & Onboarding** | ✅ Complete | `Theme.kt`, `Color.kt`, `OnboardingScreen`, `SettingsScreen` |
| **Workout Builder** | ❌ Missing | Only a single daily habit ("Home workout — once") exists |
| **Nutrition & Water Tracker** | ❌ Missing | Only fasting meal text notes exist (`FastingMealEntity`) |
| **Home Screen Widgets** | ❌ Missing | No `AppWidgetProvider` or Glance widget |
| **Crash / Error Monitoring** | ❌ Missing | No local crash logger or opt-in diagnostic capture |

---

## 2. Technical Debt & Known Bugs Identified

1. **Monolithic `FitnessRepository.kt` (797 lines):** Mixes 13 unrelated domains in one file; harder to unit-test with fakes.
2. **Unused WorkManager Dependency:** `work-runtime-ktx:2.9.0` is bundled in `build.gradle.kts` but unused; background tasks rely on `AlarmManager` + `BOOT_COMPLETED` only.
3. **`HealthConnectManager.readStepsByRecordsFallback` Bug:** Comment states it merges overlapping intervals, but lines 92–96 simply sum `record.count`, which can double-count overlapping sensors if `aggregate()` throws.
4. **Room `exportSchema = false`:** Prevents automated Room `MigrationTestHelper` verification across versions (`v1 -> v2 -> v3 -> v4`).
5. **Coarse Cloud Sync (`SupabaseManager`):** Overwrites entire JSON snapshot (`season10_progress`) without per-entity timestamps or merge conflict resolution; `SyncPayload` lacks `updatedAt`/tombstones for deletions.
6. **Legacy `WeightScreen` Unit Consistency:** Dashboard converts `weightKg` to `lb` in Imperial mode, but `WeightScreen` still displays/inputs raw `kg` directly.
7. **Zero UI / Room Migration / ViewModel Tests:** Only 8 pure-JVM unit test classes (35 tests) exist; no Robolectric/AndroidX Room migration tests or Compose UI tests exist.

---

## 3. Dependency & Performance Review

- **Gradle / AGP / Kotlin:** AGP `8.3.2`, Kotlin `1.9.24`, KSP `1.9.24-1.0.20`, Compose BOM `2024.06.00`, Room `2.6.1`, OkHttp `4.12.0`, Health Connect `1.1.0-alpha07`.
- **Performance Notes:**
  - `FastingLiveTimerWidget` isolates 1-second timer recompositions cleanly.
  - `DashboardViewModel` and `FitnessRepository` run `getAllLogs()` / `getAllSteps()` without date-range limits in several places; as history grows over 1+ years, unbounded `SELECT *` queries will increase memory and startup latency. Add date-bounded DAO queries and pagination for histories.
  - `NotificationScheduler.rescheduleAll` runs on every `FitnessApp.onCreate()` even if alarms are already scheduled; move periodic maintenance to WorkManager.

---

## 4. Feature Compatibility Matrix (Cadence 2.0 -> 3.0)

| Cadence 3.0 Vision Area | Compatibility with Existing App | Required Action |
| :--- | :--- | :--- |
| **A. AI Adaptive Life Coach** | High (`CoachInsightEntity`, `CoachScreen` exist) | Add monthly summaries, explainability breakdown, explicit AI consent gate, and optional remote provider adapter with offline fallback. |
| **B. Health Connect** | Partial (`StepsRecord` only) | Expand `HealthConnectManager` & `health_permissions.xml` for Exercise, Sleep, Weight, Heart Rate; add source attribution, sync status, and interval overlap deduplication. |
| **C. Smart Health Dashboard** | Medium (`DashboardScreen` exists) | Add Sleep, Water, Workout summary cards, weekly/monthly comparison charts, and non-causal correlation insights. |
| **D. Consistency Engine** | Medium (`AnalyticsScreen`, `CalendarScreen`) | Add GitHub-style calendar heatmap, personal records, flexible streak recovery (grace/freeze), and missed-day pattern analysis. |
| **E. Personal Goal Planner** | Medium (`PlannerTaskEntity`, `AchievementEntity`) | Add custom long-term `GoalEntity` with deadlines, milestones, and weekly planning view. |
| **F. Workout Builder** | New Module | New Room tables (`exercises`, `workout_routines`, `workout_sessions`, `workout_sets`), rest timer, PR tracking, progress charts. |
| **G. Nutrition Tracker** | New Module | New Room tables (`food_entries`, `water_logs`), serving editor, macro totals, estimate vs verified badge. |
| **H. Wellness & Lifestyle** | High (Journal, Skincare, Recovery, Fasting exist) | Unify mood/energy, sleep consistency, and preserve optional non-extreme Fasting 3.0. |
| **I. Premium Experience** | High (Multi-theme, units exist) | Add Home Screen Widgets (Glance), complete Imperial conversion across `WeightScreen`/charts, and refine responsive layouts. |
| **J. Engineering Quality** | Medium | Split `FitnessRepository`, enable Room `exportSchema = true`, add migration/VM/UI tests, add local crash logger & sync conflict resolution. |

---

## 5. Phased Implementation Roadmap & File Impact

### Phase 0 — Audit & Plan *(Current Phase — Complete)*
- **Deliverables:** `ARCHITECTURE.md`, `DEVELOPMENT_ROADMAP.md`, `DATABASE_MIGRATION_GUIDE.md`, `PRIVACY_AND_DATA_FLOW.md`, `TEST_REPORT.md`.

### Phase 1 — Stability, Security, Data Integrity & Modularization
- **Scope:** Split `FitnessRepository` into domain repositories; enable Room `exportSchema = true`; fix `HealthConnectManager` interval deduplication; implement WorkManager background worker; add local crash/error log buffer (no PII) + conflict-safe sync metadata (`updatedAt`, `isDeleted` tombstones); unify Imperial/Metric formatting across `WeightScreen` and charts.
- **Impacted Files:** `FitnessRepository.kt` (split), `FitnessDatabase.kt`, `HealthConnectManager.kt`, `SupabaseManager.kt`, `WeightScreen.kt`, new `data/worker/` & `data/repository/*`.
- **Acceptance Criteria:** Zero regressions in existing 35 tests; new Room migration tests pass; `WeightScreen` respects Metric/Imperial.

### Phase 2 — AI Coach & Consistency Intelligence
- **Scope:** Expand Coach with monthly analysis, explainable evidence cards, and explicit user-controlled AI data access settings; upgrade `AnalyticsScreen` & `CalendarScreen` with interactive heatmap, personal records, missed-day insights, and flexible streak recovery.
- **Impacted Files:** `CoachViewModel.kt`, `CoachScreen.kt`, `AnalyticsViewModel.kt`, `AnalyticsScreen.kt`, `CalendarScreen.kt`, `UserPreferencesRepository.kt`.
- **Acceptance Criteria:** Unit tests for consistency heatmap, streak recovery, and coach explainability; zero external AI calls without explicit opt-in.

### Phase 3 — Health Connect Expansion & Smart Health Dashboard
- **Scope:** Add `ExerciseSessionRecord`, `SleepSessionRecord`, `WeightRecord`, `HeartRateRecord` to `HealthConnectManager` & `health_permissions.xml`; add data source badges & duplicate prevention; upgrade `DashboardScreen` with Sleep/Water/Workout/Trend comparisons and non-causal correlation cards.
- **Impacted Files:** `HealthConnectManager.kt`, `health_permissions.xml`, `AndroidManifest.xml`, `DashboardViewModel.kt`, `DashboardScreen.kt`, `StepTrackingScreen.kt`.
- **Acceptance Criteria:** Graceful handling when all or subset of Health Connect permissions are denied or Health Connect is unavailable.

### Phase 4 — Workout Builder & Nutrition Tracker (Room `MIGRATION_3_4`)
- **Scope:** Add Workout Builder (seed exercise library, custom routines, sets/reps, live rest timer, PR detection, exercise charts) and Nutrition Tracker (food diary, meal history, editable servings, macro/calorie estimates clearly labeled as estimates, water intake tracker).
- **Impacted Files:** `FitnessDatabase.kt` (`v3 -> v4`), new entities/DAOs (`ExerciseEntity`, `WorkoutRoutineEntity`, `WorkoutSessionEntity`, `FoodEntryEntity`, `WaterLogEntity`), `Screen.kt`, `AppNavigation.kt`, new `ui/screens/workout/` & `ui/screens/nutrition/`.
- **Acceptance Criteria:** `MIGRATION_3_4` tested from `v3` data; Workout rest timer isolated from outer list recompositions; Nutrition distinguishes estimates from verified entries.

### Phase 5 — Personal Goal Planner & Wellness Polish
- **Scope:** Add custom `GoalEntity` with deadlines & milestone links to `PlannerScreen`; integrate Sleep consistency & Mood trends across `RecoveryScreen` and `JournalScreen`.
- **Impacted Files:** `PlannerTaskEntity.kt`, new `GoalEntity.kt`, `PlannerScreen.kt`, `PlannerViewModel.kt`, `RecoveryScreen.kt`.
- **Acceptance Criteria:** Goals CRUD + deadline reminders verified; no forced lifestyle or extreme fasting prompts.

### Phase 6 — Home Screen Widgets & Premium UX
- **Scope:** Add Jetpack Glance (or `AppWidgetProvider`) home screen widgets (Daily Habits Summary + Water/Steps Quick Glance) with Light/Dark support and WorkManager refresh.
- **Impacted Files:** `app/build.gradle.kts` (Glance if cached/available, or standard `AppWidgetProvider`), `AndroidManifest.xml`, `res/xml/widget_info.xml`, `ui/widget/`.
- **Acceptance Criteria:** Widget renders cleanly on Android 14 launcher and updates on habit/water completion.

### Phase 7 — Comprehensive QA & Release Preparation
- **Scope:** Full unit + migration + Compose UI test suite, Android Lint, security audit update, `RELEASE_REPORT.md`, `SECURITY_REPORT.md`, signed release APK (`versionCode = 4`, `versionName = "3.0.0"`).

---

## 6. Risks & Mitigations

| Risk | Impact | Mitigation |
| :--- | :--- | :--- |
| **Schema migration failure (`v3 -> v4`)** | High (Data loss) | Enable `exportSchema = true`, write automated `MIGRATION_3_4` tests on real `v3` DB fixtures, never use `fallbackToDestructiveMigration()`. |
| **Health Connect Play Store / OS restrictions** | Medium | Request only needed permissions incrementally; handle `SecurityException` / denied states gracefully with manual entry fallback. |
| **Scope creep / UI clutter** | Medium | Keep Dashboard modular with optional module toggles; reuse `GlassCard` / `SubScreenHeader` design system. |
| **Sync conflicts between devices** | Medium | Add `updatedAt` + `syncId` (UUID) + `isDeleted` soft-delete tombstones before multi-device sync. |
