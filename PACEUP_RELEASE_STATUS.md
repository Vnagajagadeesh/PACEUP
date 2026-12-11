# PACEUP 3.0.0 — Release Status

**Product:** PACEUP — *Your pace. Your progress.*  
**Application ID:** `com.jd.fitness`  
**Released Version:** `3.0.0` (`versionCode = 5`)  
**Release Tag:** `v3.0.0` → commit `6c78ed89aee573facf4f695794e7ee88ac8645d0` (`main`)  
**Public Release Status:** **PUBLISHED** (Latest Public Release, `isDraft = false`, `isPrerelease = false`)  
**Release URL:** https://github.com/Vnagajagadeesh/PACEUP/releases/tag/v3.0.0  
**APK Download URL:** https://github.com/Vnagajagadeesh/PACEUP/releases/download/v3.0.0/PACEUP-3.0.0-release.apk  

---

## Verified Build, Device & Release Checks
- **Physical-Device Upgrade Validation:** Completed on **POCO X7 Pro** (user-confirmed in-place upgrade succeeded; previous steps, sleep, weight, and historical records preserved; weight and core features working smoothly).
- **Unit & Migration Tests (`.\gradlew.bat testDebugUnitTest`):** **66 tests, 0 failures, 0 skipped** (`0.721s`)
- **Debug & Vital Lint (`lintDebug` & `lintVitalRelease`):** Passed (0 fatal errors)
- **Signed Release APK (`PACEUP-3.0.0-release.apk`):**
  - Size: **2,220,811 bytes**
  - SHA-256: `081ADB6AD1F7FCCD1EA14AB4D514C113DE96AA21EB20FA8118A3DA11C4FBB383` (verified against downloaded GitHub release asset)
  - Package / Version (`aapt2`): `com.jd.fitness`, `versionCode='5'`, `versionName='3.0.0'`, `application-label='PACEUP'`
  - Signing Certificate (`apksigner`): `0057ce1587080d1466227d97389d09b42711eb240ae82aa112deadabc71408b7`
- **GitHub Actions CI (`main` @ `6c78ed8`):** `Android CI — Build, Test, Lint & Security` (`47835640542`) and `FITNESS 1.0 Android CI` (`47835640529`) both passed (`success`).
