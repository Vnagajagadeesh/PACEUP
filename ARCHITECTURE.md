# Cadence — Architecture Report & 3.0 Evolution Blueprint

**Current Version:** `2.0.0` (`versionCode = 3`, `com.jd.fitness`, branch `feat/public-release-v2`, commit `b08c323`)  
**Scope:** Audit of existing architecture and target modular architecture for Cadence 3.0.

---

## 1. Current Architecture Report (Verified in Source)

Cadence currently uses a **single-activity MVVM + Repository** architecture in **Kotlin** (`1.9.24`) and **Jetpack Compose** (`BOM 2024.06.00`, `Material 3`):

```mermaid
flowchart TD
    UI["Jetpack Compose UI (18 Screens, MaterialTheme.colorScheme)"]
    NAV["AppNavigation.kt (NavHost + rememberViewModel)"]
    VM["Feature ViewModels (StateFlow)"]
    REPO["FitnessRepository.kt (797 lines — Monolithic Repository)"]
    ROOM["Room SQLite (FitnessDatabase v3, 17 Entities, 13 DAOs)"]
    DS["DataStore Preferences + KeystoreHelper (AES-256-GCM)"]
    HC["HealthConnectManager (StepsRecord only)"]
    SUPA["SupabaseManager (OkHttp PostgREST -> season10_progress)"]
    NOTIF["NotificationScheduler + NotificationReceiver (AlarmManager)"]

    UI --> NAV
    NAV --> VM
    VM --> REPO
    VM --> DS
    VM --> HC
    REPO --> ROOM
    SUPA --> ROOM
    SUPA --> DS
    NOTIF --> DS
```

### Observed Characteristics
- **UI & Navigation:** `MainActivity.kt` hosts `FitnessTheme` (System/Light/Dark/AMOLED + 6 accents) and `AppNavigation.kt` (18 routes, single-top Dashboard routing, `SubScreenHeader` back/home navigation, 3-step `OnboardingScreen`).
- **Dependency Wiring:** Manual constructor injection via `FitnessApp.kt` singletons and `rememberViewModel` in `AppNavigation.kt`. Lightweight and fast-starting, with zero Hilt/Dagger build overhead.
- **Persistence:**
  - **Room (`fitness_database.db`, version 3):** 17 `@Entity` tables and 13 `@Dao` interfaces.
  - **DataStore (`user_preferences`):** Preferences, theme/accent/units, quiet hours, optional module flags, and hardware-encrypted `supabase_anon_key` via `KeystoreHelper`.
- **Integrations:**
  - **Health Connect:** Reads `StepsRecord` only (`aggregate` + fallback).
  - **Supabase REST:** Uploads/downloads a single JSON snapshot (`SyncPayload`) to `season10_progress`.
  - **WorkManager:** Declared in `app/build.gradle.kts` (`2.9.0`) but **currently unused** (`0` references in source).

---

## 2. Target Cadence 3.0 Architecture

To support Workout Builder, Nutrition Tracker, Smart Health Dashboard, Multi-Record Health Connect, Home Screen Widgets, and Conflict-Aware Sync without bloating `FitnessRepository.kt` (currently 797 lines):

1. **Modularize Repositories (Keep `FitnessRepository` as Facade if Needed):**
   - `HabitRepository` (Habits, Streaks, Consistency Intelligence, 90-Day Challenge)
   - `HealthDataRepository` (Health Connect multi-record sync, Steps, Sleep, Weight, Exercise, Heart Rate, Hydration)
   - `WorkoutRepository` (Exercise Library, Custom Routines, Sets/Reps, Rest Timer, Personal Records)
   - `NutritionRepository` (Food Diary, Meal History, Macros/Calorie Estimates, Water Intake)
   - `WellnessRepository` (Fasting, Recovery, Skincare, Journal, Motivation)
   - `PlannerAndCoachRepository` (Goals, Daily Plan, Weekly Reports, Adaptive Local Coach)
2. **Domain Use-Cases / Calculators (Pure Kotlin, 100% Unit-Testable):**
   - Follow the pattern established by `FastingCalculator.kt`: pure JVM logic for Consistency Intelligence, Correlation Insights, Macro Totals, Workout PRs, and Sync Conflict Resolution.
3. **Background & Widgets:**
   - Wire **WorkManager** (`PeriodicWorkRequest`) for reliable Health Connect background sync, weekly report generation, and widget refresh—replacing fragile boot-only scheduling where appropriate.
   - Add **Jetpack Glance** (or `AppWidgetProvider`) for Home Screen Widgets backed by Room/DataStore snapshots.
