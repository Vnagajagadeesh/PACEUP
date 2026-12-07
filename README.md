# PACEUP — Your pace. Your progress.
### Native Android Fitness, Habits, Workouts, Nutrition, Goals & Editable Fasting Companion

[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026--34)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Language-Kotlin%201.9.24-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2B%20Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Database](https://img.shields.io/badge/Database-Room%20SQLite%20(v4)-00599C?style=for-the-badge&logo=sqlite&logoColor=white)](https://developer.android.com/training/data-storage/room)
[![License](https://img.shields.io/badge/License-MIT-00E5FF?style=for-the-badge)](LICENSE)

> **Migration Note:** **PACEUP (v3.0.0)** is the rebranded evolution of **Cadence (v2.x)** and **FITNESS (1.x)**. It preserves the `com.jd.fitness` application ID, signing certificate, and user database via safe, non-destructive Room migrations (`MIGRATION_1_2`, `MIGRATION_2_3`, and `MIGRATION_3_4`) so existing users can upgrade in-place without losing any data.

---

## Overview

**PACEUP** is an offline-first, privacy-respecting native Android fitness and wellness companion engineered with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Room SQLite**.

- **Privacy-First & Local by Default:** No forced account creation, no telemetry, and a local-only Private Journal excluded from cloud sync unless explicitly opted in.
- **Multi-Theme Material 3 Design:** Instant switching between **System Default**, **Light**, **Dark**, and **AMOLED Black** themes, 5 curated accent colors, and **Android 12+ Dynamic Color**.
- **Universal Customization:** First-launch onboarding, **Metric (kg/km)** and **Imperial (lb/mi)** units, 12/24-hour clock format, and optional modules.

---

## Core Modules

1. **Daily Habits & 90-Day Discipline Challenge:** Customizable habit checklist, streak tracking, retrospective calendar editing, and progress analytics.
2. **Custom Fasting Tracker 3.0 (Optional):**
   - Independent start & end date-time pickers, preset schedules (12:12, 14:10, 16:8, 18:6, 20:4, 23:1), and manual past-session logging.
   - Full historical editing of start/end times, notes, and targets, with interval/overlap validation and **Undo** delete snackbar.
   - Timezone-aware storage (`timeZoneId`), DST-accurate elapsed math, and clearly labeled educational stage estimates.
3. **Adaptive Local Coach (Optional):** On-device deterministic rule engine supporting High Performance, Struggling, Inconsistent, and Recovery Needed modes—citing actual stored records.
4. **My Daily Plan:** Categorized 9-slot agenda with smart schedule suggestions from active habits.
5. **Recovery Centre:** Rest-day logging, sleep hours, perceived energy tracking, and non-medical overtraining reminders.
6. **Discipline Milestones & Weekly Reports:** Genuine database-backed achievements and weekly summaries with native Android `PdfDocument` export.
7. **My Private Journal:** Local-only reflection prompts, mood chips, and instant keyword search.
8. **Health Connect & Optional Cloud Sync:** Optional step sync via Android Health Connect and optional HTTPS-only Supabase REST backup/restore.

---

## Security Architecture

- `android:allowBackup="false"` and `android:usesCleartextTraffic="false"` in `AndroidManifest.xml`.
- Hardware-backed `AndroidKeyStore` AES-256-GCM encryption (`KeystoreHelper`) for stored Supabase anon keys.
- `kotlinx.serialization` payload encoding and URL-encoded query parameters in `SupabaseManager`.
- Zero hardcoded production secrets; CI secret scanning enabled in `.github/workflows/android-ci.yml`.
- See [`SECURITY_REPORT.md`](SECURITY_REPORT.md) for the complete audit and remediation log.

---

## Building & Testing

```powershell
# Run unit tests
.\gradlew.bat testDebugUnitTest

# Run Android Lint
.\gradlew.bat lintDebug

# Build Debug APK
.\gradlew.bat assembleDebug

# Build Signed Release APK
.\gradlew.bat assembleRelease
```

---

## Supporting Documentation

- [`CHANGELOG.md`](CHANGELOG.md) — Version history and upgrade notes
- [`SECURITY_REPORT.md`](SECURITY_REPORT.md) — Security audit, controls, and remaining risks
- [`RELEASE_REPORT.md`](RELEASE_REPORT.md) — Verified build, test, lint, and APK metadata report
- [`SUPABASE_SETUP.md`](SUPABASE_SETUP.md) — Optional Supabase cloud sync & RLS setup
- [`HEALTH_CONNECT_SETUP.md`](HEALTH_CONNECT_SETUP.md) — Health Connect setup guide
- [`LAUNCH_PACKAGE.md`](LAUNCH_PACKAGE.md) — Public launch & LinkedIn materials
- [`AI_HANDOFF.md`](AI_HANDOFF.md) — Repository state & engineering handoff
