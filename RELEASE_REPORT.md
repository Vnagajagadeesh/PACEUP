# Release & Quality Verification Report — Cadence v2.1.0 (Release Candidate)

**Product Name:** Cadence  
**Application ID:** `com.jd.fitness`  
**Candidate Version:** `2.1.0` (`versionCode = 4`)  
**Previous Stable Release:** `2.0.0` (`versionCode = 3`, tag `v2.0.0`)  
**Branch:** `feat/cadence-2.1.0`  

---

## 1. Release Gate Summary

| Gate / Category | Status | Measured Evidence |
| :--- | :--- | :--- |
| **Release Build (`assembleRelease`)** | ✅ Passed | Signed R8-minified APK built cleanly (`Cadence-2.1.0-release.apk`, 2,134,115 bytes). |
| **Unit Test Suite (`testDebugUnitTest`)** | ✅ Passed | **53 tests, 0 failures, 0 ignored** (0.737s), including `BackupValidationTest` (5), `DailySyncWorkerTest` (5), `DatabaseMigrationTest` (SQLite `MIGRATION_2_3`), `HealthConnectDeduplicationTest` (3), and `ProductionCoreTests` (7). |
| **Static Analysis & Lint** | ✅ Passed | `lintDebug` and `lintVitalRelease` passed with 0 fatal errors and 0 Kotlin compiler warnings. |
| **Signing & Upgrade Compatibility** | ✅ Verified | `apksigner verify --print-certs` matches `v2.0.0` & `v1.2.0` (`SHA-256: 0057ce1587080d1466227d97389d09b42711eb240ae82aa112deadabc71408b7`). |
| **On-Device ADB Smoke Test** | ⚠️ Not Measured (Blocked) | `adb devices -l` returned empty (`List of devices attached` = none). Live in-place upgrade, backup/restore UI flow, Health Connect permission prompt, and WorkManager background execution on hardware were **not** executed. |

---

## 2. Candidate APK Metadata

- **Filename:** `Cadence-2.1.0-release.apk` (2,134,115 bytes)
- **SHA-256 Checksum:** `5E1789B7816ADD439D1569F412A84F49D681E8A13752397F63A946CE7126C135`
- **Package:** `com.jd.fitness`
- **Version:** `versionCode='4'`, `versionName='2.1.0'`
- **Application Label:** `Cadence`
- **SDK:** `minSdkVersion='26'`, `targetSdkVersion='34'`

---

## 3. Required Before Publishing v2.1.0

1. Connect your Android device via USB debugging (`adb devices`).
2. In the currently installed Cadence `2.0.0`, export a manual backup via **Settings > Export Backup**.
3. Run `adb install -r Cadence-2.1.0-release.apk` (in-place upgrade).
4. Verify existing records, Health Connect sync, WorkManager scheduling, notifications, themes, and backup/restore.
