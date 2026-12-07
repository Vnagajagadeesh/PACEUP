# Security Review Report — Cadence (v2.0.0)

**Package:** `com.jd.fitness`  
**Target SDK:** Android 14 (API 34), Min SDK: Android 8.0 (API 26)  
**Review Scope:** Android source code, Manifest, DataStore/Keystore storage, Room SQLite database, Supabase REST integration, backup/migration logic, and CI pipeline.

---

## 1. Executive Summary

A comprehensive security audit was performed on the existing `FITNESS 1.2` codebase prior to the `Cadence 2.0.0` public release. All identified **High** and **Medium** severity findings in the client application have been remediated and verified. Residual operational/backend risks are documented honestly in Section 4.

---

## 2. Findings & Remediations

| ID | Severity | Finding | Remediation Applied | Status |
| :--- | :--- | :--- | :--- | :--- |
| **SEC-01** | **High** | `android:allowBackup="true"` in `AndroidManifest.xml` allowed unencrypted ADB extraction of local database, private journal, and preferences. | Set `android:allowBackup="false"` and explicitly enforced `android:usesCleartextTraffic="false"`. | ✅ Fixed |
| **SEC-02** | **High** | `SupabaseManager.kt` constructed JSON upload payloads via raw string interpolation (`$userId`), risking JSON injection if user display name contained quotes/special characters. | Replaced raw string interpolation with `kotlinx.serialization` (`Season10CloudRow` serialization) and URL-encoded `user_id` query parameters. | ✅ Fixed |
| **SEC-03** | **High** | `supabaseAnonKey` was stored in plaintext inside Jetpack DataStore (`user_preferences.preferences_pb`). | Implemented hardware-backed AES-256-GCM encryption in `KeystoreHelper.kt` using `AndroidKeyStore` (`KeyGenParameterSpec`) before persisting to DataStore. | ✅ Fixed |
| **SEC-04** | **Medium** | `SupabaseManager` accepted arbitrary URLs without verifying HTTPS transport. | Added strict `https://` scheme validation on `supabaseUrl` in both `SettingsViewModel` and `SupabaseManager` before transmitting any API key or data. | ✅ Fixed |
| **SEC-05** | **Medium** | Private journal entries were unconditionally included in cloud backup snapshots. | Added `isJournalCloudSyncEnabled` preference (default `false`); `SupabaseManager` omits `journalEntries` unless explicitly opted in by the user. | ✅ Fixed |
| **SEC-06** | **Medium** | `USE_EXACT_ALARM` permission in `AndroidManifest.xml` violates Play Store policy for non-alarm/calendar apps. | Removed `USE_EXACT_ALARM`; retained `SCHEDULE_EXACT_ALARM` with safe `canScheduleExactAlarms()` runtime check and WorkManager/inexact fallback. | ✅ Fixed |
| **SEC-07** | **Low** | Personal-project `fitness-release-key.jks` exists locally in workspace root. | Verified `.gitignore` excludes `*.jks`, `*.keystore`, `*.key`, `.env`, and `app/src_backup_fitness_1_0/`. Added CI secret scanning to `.github/workflows/android-ci.yml`. | ✅ Verified |
| **SEC-08** | **High** | `BackupManager.restoreNativeBackup` executed raw SQL string interpolation for `challenges` table (`execSQL("INSERT OR REPLACE ... '${it.title}' ...")`), risking SQL injection or crashes on apostrophes. | Replaced raw `execSQL` with parameterized Room DAO call `db.challengeDao().insertOrUpdate(it)`. | ✅ Fixed |
| **SEC-09** | **Medium** | `NotificationReceiver.postNotification` called `notificationManager.notify()` without checking `POST_NOTIFICATIONS` permission on Android 13+ and lacked `goAsync()` lifecycle protection. | Added `goAsync()` with `try/finally` finish and explicit `Manifest.permission.POST_NOTIFICATIONS` guard on API 33+. | ✅ Fixed |

---

## 3. Verified Security Controls

- **Zero Hardcoded Production Secrets:** Repository scan confirmed zero service-role keys, private keys, or hardcoded API tokens in `app/src/`.
- **Least-Privilege Exported Components:** Only `MainActivity` (launcher) and Health Connect `ViewPermissionUsageActivity` (protected by `START_VIEW_PERMISSION_USAGE`) are exported. `NotificationReceiver` is `exported="false"`.
- **No WebView Attack Surface:** Application uses native Jetpack Compose UI exclusively with zero `WebView` instances.
- **Data Deletion Controls:** Users can clear cloud credentials (`clearSupabaseConfig`) or wipe all local Room tables and preferences (`clearAllLocalData`) directly from Settings.

---

## 4. Remaining Risks & Honest Limitations

1. **Client-Configured Supabase Anon Access:** When a user configures their own Supabase project using the public `anon` key without Supabase Auth, `supabase_schema_v2.sql` default policies allow `anon` read/write. Users deploying a shared multi-user backend **must** enable Supabase Auth and apply the user-isolated `auth.uid()::text = user_id` RLS policies documented in `SUPABASE_SETUP.md`.
2. **Local JSON Backup Files:** Manual JSON exports copied to clipboard or external storage are unencrypted JSON to preserve cross-version restore portability. Users should store exported backups securely.
3. **No Independent Penetration Test:** Security verification was performed via static code review, manifest inspection, CI secret scanning, and automated unit tests—not a third-party external penetration test.
