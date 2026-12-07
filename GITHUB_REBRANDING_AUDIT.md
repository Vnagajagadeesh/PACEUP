# Phase 1 — GitHub Rebranding & Optimization Audit (`CADENCE` → `PACEUP 3.0.0`)

**Repository:** `https://github.com/Vnagajagadeesh/CADENCE`  
**Local Workspace:** `D:\FITNESS`  
**Active Branch:** `feat/cadence-3.0.0` (`6d3c375`)  
**Default Branch:** `main`  
**GitHub Pages:** Not configured (`404`)  

---

## 1. Branches, Tags & Remotes
- **Branches (local & remote):** `main`, `feat/public-release-v2`, `feat/cadence-2.1.0`, `feat/cadence-3.0.0` (HEAD `@ 6d3c375`).
- **Tags:** `v1.0.0`, `v1.2.0`, `v2.0.0`.
- **GitHub Releases:** `v2.0.0` (`Cadence 2.0.0`, Latest), `v1.2.0` (`FITNESS 1.2`), `v1.0.0` (`FITNESS 1.0`).
- **Remote:** `origin` → `https://github.com/Vnagajagadeesh/CADENCE.git`

---

## 2. GitHub Repository Metadata & Profile README
- **Repository Name:** `CADENCE` (target: `PACEUP` → `https://github.com/Vnagajagadeesh/PACEUP`)
- **Current Description:** `"Native Android personal fitness, fasting, recovery & habit-tracking OS built with Kotlin, Jetpack Compose, Material 3, Room, Health Connect & Supabase Auth."`
- **Current Topics:** `android`, `health-connect`, `jetpack-compose`, `kotlin`, `material3`, `room-database`, `supabase`
- **Homepage URL:** Empty (`""`)
- **Profile README (`Vnagajagadeesh/Vnagajagadeesh`):** Currently lists `fitness-1.0` (`https://github.com/Vnagajagadeesh/fitness-1.0`) with `"35/35 Gradle unit tests passing"` and `ci.yml` badge.

---

## 3. Workflows, Templates & Assets
- `.github/workflows/android-ci.yml`: Active CI (`main` and `feat/**`) running secret scan, `testDebugUnitTest`, `lintDebug`, and `assembleDebug`.
- `.github/workflows/ci.yml`: Legacy FITNESS 1.0 workflow (`main` only, references `tests/test_schema_security.py`).
- `.github/ISSUE_TEMPLATE/bug_report.md` & `feature_request.md`: Reference `Cadence` and `2.0.0`.
- `docs/images/`: `fitness-showcase-card.png`, `fitness-showcase-card.svg`, `screenshot-dashboard.jpg`, `screenshot-habits.jpg`, `screenshot-steps.jpg`.

---

## 4. Classification of Occurrences

### A. Branding That Must Become `PACEUP`
- GitHub repository name (`CADENCE` → `PACEUP`), description, and topics.
- `README.md` (complete PACEUP 3.0.0 redesign with accurate features, Room v4 schema/migration, Health Connect, sync/backup, 66 unit tests, build/install instructions, and roadmap).
- `.github/ISSUE_TEMPLATE/bug_report.md` & `feature_request.md` (`Cadence` → `PACEUP`, `3.0.0`).
- `Vnagajagadeesh/Vnagajagadeesh` profile README featured Android project row (`fitness-1.0` / `CADENCE` → `PACEUP`, updated link, `android-ci.yml` badge, `66/66` unit tests).
- Prepared (draft/unpublished) GitHub Release notes for `v3.0.0` (`PACEUP 3.0.0`).

### B. Historical References That Should Remain
- Published Git tags (`v1.0.0`, `v1.2.0`, `v2.0.0`) and published GitHub Releases.
- `main`, `feat/public-release-v2`, `feat/cadence-2.1.0` branches and all historical commits.
- Historical changelogs and milestone/audit reports (`CHANGELOG.md`, `CADENCE_3.0_FINAL_REPORT.md`, `CADENCE_3.0_IMPLEMENTATION_PLAN.md`, `RELEASE_REPORT.md`, `release_notes_v2.1.0.md`, `PACEUP_3.0_BRANDING_FINAL_REPORT.md`, `PACEUP_DEVICE_PREINSTALL_AUDIT.md`).
- Legacy migration notes explaining the `FITNESS 1.x` → `Cadence 2.x` → `PACEUP 3.0.0` in-place upgrade path.

### C. Technical Identifiers That MUST NOT Change
- `applicationId = com.jd.fitness`
- Signing keystore (`fitness-release-key.jks`) and certificate (`0057ce1587080d1466227d97389d09b42711eb240ae82aa112deadabc71408b7`)
- Room database name (`fitness_database.db`), v4 schema (`4.json`), and migrations (`MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_3_4`)
- `KeystoreHelper.KEY_ALIAS` (`cadence_prefs_aes_key`)
- `DailySyncWorker.WORK_NAME` (`cadence_daily_health_sync`)
- Notification channel ID (`fitness_reminders_channel`)
- Widget component/resource IDs (`CadenceSummaryWidgetProvider`, `cadence_summary_widget.xml`, `cadence_widget_info.xml`)
- Legacy backup import tags (`FITNESS`, `Cadence`, `PACEUP`)
