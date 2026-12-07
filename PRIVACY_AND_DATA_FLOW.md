# Privacy & Data Flow — Cadence

**Last Updated:** 2026-12-07  
**Baseline:** Cadence v2.0.0 (`b08c323`) -> Cadence 3.0 Plan

---

## 1. Core Privacy Guarantees

1. **Offline-First & Guest Mode by Default:** Cadence requires zero account creation, login, or network connectivity for any core feature.
2. **Private Journal Isolation:** `journal_entries` are stored strictly in local Room SQLite. They are excluded from notifications, excluded from AI analysis unless explicitly opted in, and excluded from Supabase cloud sync unless `isJournalCloudSyncEnabled = true` is explicitly toggled by the user in Settings.
3. **Optional Modules:** Fasting (`isFastingEnabled`, default `false`) and Adaptive Local Coach (`isAiCoachEnabled`, default `true`, runs 100% deterministically on-device) can be disabled anytime.
4. **No ADB Backup Extraction:** `android:allowBackup="false"` prevents unencrypted `adb backup` extraction.
5. **Hardware-Backed Credential Encryption:** Optional Supabase `anon` key is encrypted at rest using `AndroidKeyStore` AES-256-GCM (`KeystoreHelper.kt`) before storage in Jetpack DataStore.

---

## 2. Data Flow Map

```mermaid
flowchart LR
    USER["User Input (UI)"] --> ROOM["Local Room DB (fitness_database.db)"]
    HC["Android Health Connect (Read-Only, User Granted)"] -->|"Steps (v2) / Sleep, Weight, Exercise, HR (v3 Planned)"| ROOM
    USER -->|"Preferences & Units"| DS["DataStore + KeystoreHelper"]
    ROOM -->|"On-Device Rule Engine"| COACH["Local Adaptive Coach"]
    ROOM -->|"Opt-In Manual/HTTPS Only (Journal Excluded by Default)"| SUPA["User-Configured Supabase"]
    ROOM -->|"Manual User Action"| EXPORT["JSON Backup / PDF Report"]
```

---

## 3. Permissions Audit

| Permission | Purpose | Requirement |
| :--- | :--- | :--- |
| `health.READ_STEPS` | Read device step counts via Health Connect | Optional; manual step entry fallback works if denied |
| `POST_NOTIFICATIONS` | Show user-configured habit/planner reminders (API 33+) | Optional; checked at runtime before posting |
| `SCHEDULE_EXACT_ALARM` | Schedule time-accurate user reminders | Optional; falls back to inexact alarms if denied |
| `RECEIVE_BOOT_COMPLETED` | Restore user-enabled alarms after device reboot | Standard alarm persistence |
| `INTERNET` / `ACCESS_NETWORK_STATE` | Optional user-configured Supabase HTTPS sync | Only used when user configures Supabase URL & key |

---

## 4. Data Deletion Controls
Users can:
- Clear optional cloud credentials (`SettingsViewModel.clearSupabaseConfig()`).
- Delete individual fasting sessions, journal entries, habits, or weight logs.
- Wipe all local Room tables and DataStore preferences (`SettingsViewModel.deleteAllLocalData()`).
