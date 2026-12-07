# Test Coverage & QA Report — Cadence

**Baseline Audited:** Branch `feat/public-release-v2` (`v2.0.0`, `versionCode = 3`)  
**Last Test Run:** `./gradlew.bat testDebugUnitTest lintDebug` & `assembleRelease` — **38 tests, 0 failures, 0 ignored (0.262s)**

---

## 1. Existing Test Inventory (Verified)

| Test Suite | Tests | Scope Covered |
| :--- | :---: | :--- |
| `FastingCalculationTest.kt` | 7 | `HH:MM:SS` formatting, progress %, educational stage boundaries, invalid/negative/zero/>168h intervals, overlap & cancelled-session checks, DST spring-forward accuracy, timezone-preserving formatting |
| `RecoveryCalculationTest.kt` | 6 | Rest-day readiness, 5+ consecutive workout alert, low sleep/energy states, optimal/moderate readiness |
| `MilestonesCalculationTest.kt` | 5 | First workout unlock, progress clamping, anti-regression lock preservation, 10k steps, study milestones |
| `WeeklyReportCalculationTest.kt` | 3 | Weekly compliance %, best/worst habit selection, overtraining & low-step suggestions |
| `CoachAdaptiveEngineTest.kt` | 5 | High Performance, Struggling, Inconsistent, Recovery Needed states & record evidence |
| `HabitStreakTest.kt` | 4 | Consecutive day streaks, missed day resets, perfect day calculation |
| `ChallengeCalculationTest.kt` | 2 | 90-day progress percentage and milestone boundaries |
| `LegacyMigrationValidationTest.kt` | 3 | Season 10 legacy JSON parsing, weight average, `FITNESS 1.2` -> `Cadence 2.0.0` backup JSON deserialization |
| `HealthConnectDeduplicationTest.kt` | 3 | Overlapping step interval deduplication, empty/invalid intervals, `FitnessExportBackup` round-trip JSON serialization |
| **Total** | **38** | **100% Pass Rate (JVM Unit Tests)** |

---

## 2. Coverage Gaps Identified for Cadence 3.0

| Gap | Risk | Planned Fix |
| :--- | :--- | :--- |
| **Room Migration Tests (`MigrationTestHelper`)** | High | Enable `exportSchema = true` and add `androidTest` / Robolectric SQLite migration tests for `v1 -> v2 -> v3 -> v4`. |
| **Repository & ViewModel Coroutine Tests** | Medium | Split `FitnessRepository` and add `runTest` + fake DAO unit tests for `FastingViewModel`, `DashboardViewModel`, `WorkoutViewModel`, `NutritionViewModel`. |
| **Compose UI Tests** | Medium | Add `createComposeRule()` tests for Onboarding, Theme switching, Fasting edit/undo, and empty/error states. |
| **On-Device Hardware Smoke Test** | High | Run on physical Android 14 device (`POCO X7 Pro`) via ADB to verify live `MIGRATION_2_3`, Health Connect permission flows, and WorkManager scheduling. |
