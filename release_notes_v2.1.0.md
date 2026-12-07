## Cadence 2.1.0 (Release Candidate)

Incremental reliability, background sync, and quality release built on top of `v2.0.0` (`com.jd.fitness`, `versionCode = 4`).

### What's New
- **Background Health Connect Sync:** Added `DailySyncWorker` (WorkManager, 6-hour periodic unique work with `requiresBatteryNotLow` constraint and runtime permission checks) to keep daily step counts synchronized without requiring foreground UI.
- **Backup Integrity:** Added `BackupJsonValidator.parseAndValidate` enforcing non-empty payloads, 10 MB size safety bounds, and valid export versions before restoring.
- **Accessibility & Code Quality:** Added TalkBack `contentDescription` semantics to 30-day consistency heatmap cells and eliminated Kotlin compiler warnings.
- **Expanded Automated Testing:** Added `BackupValidationTest`, `DailySyncWorkerTest`, and `DatabaseMigrationTest` (verifying `MIGRATION_2_3` against an in-memory SQLite v2 database).

### Verification
- **Unit Tests:** 53 tests, 0 failures, 0 ignored (`0.737s`)
- **Lint:** `lintDebug` & `lintVitalRelease` passed (0 fatal errors)
- **APK SHA-256:** `5E1789B7816ADD439D1569F412A84F49D681E8A13752397F63A946CE7126C135`
- **Note:** Pending final on-device smoke test via ADB before official publication.
