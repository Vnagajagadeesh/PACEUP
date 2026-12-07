# Cadence (v2.0.0) — Public Launch & LinkedIn Package

---

## 1. GitHub Repository Description (Short)
> Offline-first native Android personal wellness, habit discipline, daily planning & fasting companion built with Kotlin, Jetpack Compose, Material 3, and Room SQLite.

## 2. Project Overview & Technical Feature List
**Cadence** (upgraded from FITNESS 1.x) is a privacy-first native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room SQLite**, **Jetpack DataStore**, and **Health Connect**.

- **Multi-Theme Material 3 System:** System Default, Light, Dark, and AMOLED Black modes, plus 5 curated accent palettes and Android 12+ Dynamic Color.
- **Customizable Habits & 90-Day Discipline Engine:** Category-grouped daily habits, streak tracking, retrospective calendar editing, and progress analytics.
- **Timezone-Aware Editable Fasting Tracker (Optional):** Start/end date-time pickers, manual past-session logging, historical editing, interval/overlap validation, DST-accurate duration math, and educational stage estimates.
- **Adaptive Local Coach (On-Device):** Deterministic, rule-based coaching across High Performance, Struggling, Inconsistent, and Recovery Needed modes—citing actual database records with zero cloud dependency.
- **Daily Planner, Recovery Centre & Weekly Reports:** 9-category daily agenda, sleep/energy/rest-day logging, and automated weekly summaries with native Android `PdfDocument` export.
- **Private Journal:** Local-only storage by default, excluded from cloud sync and notifications unless explicitly opted in.
- **Security Hardening:** `allowBackup="false"`, `usesCleartextTraffic="false"`, hardware-backed `AndroidKeyStore` AES-256-GCM encryption for optional Supabase credentials, and HTTPS-enforced REST sync.

---

## 3. Architecture Summary
- **UI Layer:** Single-activity Jetpack Compose with `NavHost`, state-hoisted ViewModels (`StateFlow`), and theme-driven `MaterialTheme.colorScheme` tokens.
- **Data Layer:** Room SQLite (`version = 3` with tested `MIGRATION_1_2` and `MIGRATION_2_3`), DataStore Preferences with Android Keystore encryption (`KeystoreHelper`), and optional Health Connect + Supabase REST sync.
- **Quality & CI:** JUnit 4 unit test suite, Android Lint, and GitHub Actions CI pipeline (build, test, lint, secret scan).

---

## 4. LinkedIn Project Entry
**Title:** Cadence — Offline-First Android Wellness & Habit Companion (Kotlin / Jetpack Compose)  
**Description:**
Built and upgraded a native Android personal wellness and habit-tracking application from a personal prototype into a universal, privacy-first public release (`v2.0.0`) while preserving in-place upgrade compatibility (`com.jd.fitness`).
- Engineered a multi-theme Material 3 UI supporting Light, Dark, AMOLED Black, and Android 12+ Dynamic Color.
- Implemented a timezone- and DST-aware fasting tracker with full historical editing, overlap/interval validation, and non-prescriptive safety defaults.
- Hardened local storage and optional cloud sync using `AndroidKeyStore` AES-256-GCM encryption, `allowBackup="false"`, `kotlinx.serialization`, and HTTPS enforcement.
- Automated build, unit tests, Android Lint, and secret scanning via GitHub Actions.

---

## 5. LinkedIn Launch Post (Draft for Review)
> Excited to share **Cadence v2.0.0**, an offline-first native Android companion for habits, daily planning, recovery tracking, and optional fasting—built with **Kotlin**, **Jetpack Compose**, and **Material 3**.
>
> Key engineering highlights from this release:
> - **Multi-Theme Architecture:** Light, Dark, AMOLED Black, and Android 12+ Dynamic Color driven consistently via `MaterialTheme.colorScheme`.
> - **Privacy by Default:** No forced account creation, local-only journaling, and hardware-backed `AndroidKeyStore` AES-256-GCM encryption for optional cloud credentials.
> - **Reliable Date/Time Math:** Timezone-preserving, DST-accurate fasting history with full start/end editing and overlap validation.
> - **Safe Schema Evolution:** Room SQLite migrations (`v1 -> v2 -> v3`) preserving existing user records during in-place upgrades.
>
> Check out the source code, architecture docs, and CI setup on GitHub: https://github.com/Vnagajagadeesh/fitness-1.0
>
> #AndroidDev #Kotlin #JetpackCompose #Material3 #MobileSecurity #OpenSource

---

## 6. Short Release Announcement
> **Cadence v2.0.0 is ready!** Featuring a new visual identity, Light / Dark / AMOLED / Dynamic themes, Metric & Imperial units, first-launch onboarding, a fully editable timezone-aware fasting tracker, and Android Keystore security hardening—with seamless in-place upgrades from FITNESS 1.x.

---

## 7. Resume-Ready Project Bullets
- Architected and shipped **Cadence (v2.0.0)**, a native Android wellness and habit-tracking app in **Kotlin** and **Jetpack Compose** using **MVVM**, **StateFlow**, and **Room SQLite**.
- Designed and implemented zero-data-loss Room schema migrations (`MIGRATION_1_2`, `MIGRATION_2_3`) and a multi-theme Material 3 design system (Light, Dark, AMOLED, Dynamic Color).
- Built a timezone- and DST-aware interval engine (`java.time`) supporting historical session editing, overlap detection, and unit-tested boundary validation.
- Remediated client security risks by implementing hardware-backed `AndroidKeyStore` AES-256-GCM credential encryption, disabling ADB backups, enforcing HTTPS, and adding CI secret scanning.

---

## 8. Concise Demo Plan (Screenshots / Video)
1. **Onboarding Flow (15s):** Show welcome screen, Theme switcher (Light -> AMOLED), and Metric/Imperial selection.
2. **Dashboard & Habits (20s):** Toggle daily habits, show adaptive local coach card and steps/weight summary.
3. **Editable Fasting History (25s):** Log a past fast with start/end date-time pickers, filter history, delete with Undo snackbar.
4. **Settings & Privacy (15s):** Switch accent color live and show privacy toggles + export backup.
