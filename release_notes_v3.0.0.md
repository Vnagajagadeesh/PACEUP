# PACEUP 3.0.0 — Your pace. Your progress.

**PACEUP 3.0.0** (`com.jd.fitness`, `versionCode = 5`) brings a complete brand transformation alongside Workout Builder, Nutrition & Water Tracker, Long-Term Goals, Home Screen Summary Widget, and Conflict-Aware Multi-Device Sync, while preserving seamless in-place upgrades from **FITNESS 1.x** and **Cadence 2.x**.

---

## What's New in PACEUP 3.0.0

- **PACEUP Brand Identity:** Launcher name (`PACEUP`), tagline (`Your pace. Your progress.`), adaptive & monochrome vector icons, cold-start and Compose splash screen, and blue/violet theme polish.
- **Workout Builder:** Seeded 12-exercise library + custom exercises, muscle-group filtering, routine builder, live set/rep/weight logging (`kg`/`lb`), isolated rest timer, and workout history.
- **Nutrition & Water Tracker:** Daily calorie & macro logging with `ESTIMATE` vs `VERIFIED` indicators, editable entries, and quick water intake logging (`+250 ml`, `+500 ml`).
- **Long-Term Goals:** Custom goals, categories, target dates, milestone tracking, archiving, and progress-preserving edits.
- **Home Screen Summary Widget:** Daily habits, step goal progress, hydration, and workouts at a glance, refreshed via `DailySyncWorker`.
- **Conflict-Aware Multi-Device Sync:** `SyncConflictResolver` merges local and remote payloads by `syncId`, `updatedAt`, and `isDeleted` tombstones.
- **Non-Destructive Room v4 Migration (`MIGRATION_3_4`):** Preserves all historical steps, sleep, habits, weight, fasting, journal, and recovery records.

---

## Installation & Upgrade Notes

- **Package ID:** `com.jd.fitness`
- **Version:** `3.0.0` (`versionCode = 5`)
- **Minimum / Target SDK:** Android 8.0 (API 26) / Android 14 (API 34)
- **In-Place Upgrade:** Signed with the existing release certificate (`0057ce1587080d1466227d97389d09b42711eb240ae82aa112deadabc71408b7`), supporting direct `adb install -r` upgrades without uninstalling or clearing user data.
- **Recommended Precaution:** Export an in-app JSON backup in Settings before upgrading.

---

## Verification & Artifact Details

- **Physical-Device Upgrade Validation:** Completed on **POCO X7 Pro** (user-confirmed in-place upgrade succeeded; previous steps, sleep, weight, and historical records preserved; weight and core features working smoothly).
- **Unit & Migration Tests (`testDebugUnitTest`):** 66 tests, 0 failures, 0 skipped (`0.721s`)
- **Lint (`lintDebug` & `lintVitalRelease`):** Passed (0 fatal errors)
- **GitHub Actions CI (`main` @ `6c78ed8`):** `Android CI — Build, Test, Lint & Security` (`47835640542`) & `FITNESS 1.0 Android CI` (`47835640529`) passed.
- **Artifact:** `PACEUP-3.0.0-release.apk` (`2,220,811` bytes)
- **APK SHA-256:** `081ADB6AD1F7FCCD1EA14AB4D514C113DE96AA21EB20FA8118A3DA11C4FBB383`

---

## Known Limitations

- Automated Compose UI instrumentation tests (`androidTest`) were not executed.
