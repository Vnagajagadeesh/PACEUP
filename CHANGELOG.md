# Changelog

All notable changes to **Cadence** (formerly FITNESS) are documented in this file.

## [2.0.0] — 2026-12-07 (Public Release)

### Brand & Design
- Rebranded application to **Cadence — Personal Wellness & Discipline** with new vector launcher icon, adaptive monochrome icon, and refined UI typography.
- Preserved application ID (`com.jd.fitness`) and signing identity for seamless in-place upgrades from `1.x`.

### Themes & Customization
- Added full multi-theme support: **System Default**, **Light**, **Dark**, and **AMOLED Black**.
- Added 6 accent color palettes: **Cobalt Blue**, **Emerald**, **Violet**, **Amber**, **Coral**, and **System Dynamic** (Android 12+).
- Added **Metric (kg/km)** and **Imperial (lb/mi)** unit system support plus 12/24-hour time format toggle.
- Updated all screens, dialogs, navigation bars, and cards to read from `MaterialTheme.colorScheme`.

### Universal Onboarding & Privacy
- Added 3-step first-launch onboarding (`OnboardingScreen`) with optional display name, theme/unit selection, and optional module toggles.
- Made **Fasting Tracker** optional and disabled by default for new users.
- **Removed Alcohol and Smoking trackers** completely from default habit templates, legacy migration mappings, and active database records via safe `MIGRATION_2_3`.

### Custom Fasting Tracker 3.0
- Added `timeZoneId`, `isManualEntry`, `createdAt`, and `updatedAt` to `fasting_sessions` via `MIGRATION_2_3`.
- Added **Log Past Fasting Session** modal with independent Start and End date/time pickers.
- Upgraded **Edit Fasting Session** modal to allow editing start date/time, end date/time, target hours, and notes.
- Added interval validation (preventing negative durations, zero durations, and >168h bounds) and overlap detection.
- Added search bar, status filter chips (`All`, `Completed`, `Cancelled`, `Manual`), `MANUAL`/`TIMED` badges, and **Undo** snackbar on delete.

### Reliability, Health Connect & Analytics
- Fixed Health Connect step fallback interval deduplication (`HealthConnectManager.deduplicateStepIntervals`) to merge overlapping multi-source intervals instead of double-counting.
- Added Health Connect `SleepSessionRecord` (`READ_SLEEP`) and `ExerciseSessionRecord` (`READ_EXERCISE`) read support with graceful permission-denied fallbacks.
- Added Metric/Imperial (`kg` / `lb`) unit conversion across `WeightViewModel` and `WeightScreen` (display, averages, chart, and entry dialog).
- Fixed OkHttp response closing (`.use {}`) in `SupabaseManager` backup and restore calls.
- Added 30-day Consistency Heatmap and live per-habit 30-day completion metrics in `AnalyticsScreen` / `AnalyticsViewModel`.
- Enhanced `FitnessRepository.generateAdaptiveCoachInsight` with 7-day vs 30-day consistency comparison.
- Enabled Room `exportSchema = true` (`app/schemas/com.jd.fitness.data.local.FitnessDatabase/3.json`).

### Security & Quality
- Disabled `android:allowBackup` and `usesCleartextTraffic` in `AndroidManifest.xml`; removed `USE_EXACT_ALARM`.
- Added hardware-backed `AndroidKeyStore` AES-256-GCM encryption (`KeystoreHelper`) for stored Supabase anon keys.
- Hardened `SupabaseManager` with `https://` enforcement, `kotlinx.serialization` request bodies, URL-encoded queries, and opt-in-only journal sync.
- Replaced raw SQL string interpolation in `BackupManager.restoreNativeBackup` with parameterized Room DAO calls, and updated `LegacyMigrationManager` to recognize `Cadence` backups.
- Hardened `NotificationReceiver` with `goAsync()` lifecycle handling and explicit Android 13+ `POST_NOTIFICATIONS` permission check.
- Added GitHub Actions CI workflow (`.github/workflows/android-ci.yml`) and issue templates.

---

## [1.2.0] — 2026-11-12
- Added Fasting Tracker 2.0, Recovery Centre, My Daily Plan, Discipline Milestones, Weekly Intelligence Reports (PDF), Private Journal, Motivation Hub, Adaptive Coach, and Room `MIGRATION_1_2`.

## [1.0.0] — 2026-11-08
- Initial native Android Kotlin/Jetpack Compose release with 90-day challenge, 13 habits, Health Connect steps, skincare, weight, and Supabase sync.
