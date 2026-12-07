# PACEUP 3.0.0 — Release Status

**Product:** PACEUP — *Your pace. Your progress.*  
**Application ID:** `com.jd.fitness`  
**Target Version:** `3.0.0` (`versionCode = 5`)  
**Active Branch:** `feat/paceup-3.0.0` (`643a27d`)  
**Public Release Status:** **NOT PUBLISHED** (Release Candidate only)

---

## Verified Local Build & Automated Checks
- **Unit & Migration Tests (`.\gradlew.bat testDebugUnitTest`):** **66 tests, 0 failures, 0 skipped** (`0.721s`)
- **Debug Lint (`.\gradlew.bat lintDebug`):** Passed (0 fatal errors)
- **Release Vital Lint (`.\gradlew.bat lintVitalRelease`):** Passed (0 fatal errors)
- **Signed Release APK (`.\gradlew.bat assembleRelease`):**
  - Artifact: `D:\FITNESS\PACEUP-3.0.0-release.apk` (**2,220,811 bytes**)
  - SHA-256: `081ADB6AD1F7FCCD1EA14AB4D514C113DE96AA21EB20FA8118A3DA11C4FBB383`
  - Package / Version (`aapt2`): `com.jd.fitness`, `versionCode='5'`, `versionName='3.0.0'`, `application-label='PACEUP'`
  - Signing Certificate (`apksigner`): `0057ce1587080d1466227d97389d09b42711eb240ae82aa112deadabc71408b7` (matches `v1.2.0`, `v2.0.0`, `2.1.0`)
- **GitHub Actions CI:** Run `47830947347` on `feat/paceup-3.0.0` completed with `success`.

## Pending Before Public `v3.0.0` Release
1. Connect POCO X7 Pro via USB Debugging and re-run pre-installation check.
2. Export an in-app JSON backup on the device.
3. Perform approved in-place upgrade (`adb install -r PACEUP-3.0.0-release.apk`) and verify all records, themes, splash, launcher icon, and Home Screen Widget.
4. Approve merging `feat/paceup-3.0.0` → `main` and publishing `v3.0.0` using `release_notes_v3.0.0.md`.
