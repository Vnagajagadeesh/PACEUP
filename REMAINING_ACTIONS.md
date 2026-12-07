# Remaining Actions Requiring User Approval or Hardware

1. **Physical-Device In-Place Upgrade Validation (Hardware Required):**
   - Connect POCO X7 Pro with USB Debugging enabled (`adb devices -l`).
   - Export an in-app JSON backup in Settings.
   - Approve and run `adb install -r PACEUP-3.0.0-release.apk`.
   - Verify launcher icon, splash screen, Light/Dark/AMOLED themes, Home Screen Widget, and preserved user records.
2. **GitHub Merge & Public Release Publication (Approval Required):**
   - Approve merging `feat/paceup-3.0.0` into `main`.
   - Approve publishing the `v3.0.0` GitHub Release using `release_notes_v3.0.0.md` and attaching `PACEUP-3.0.0-release.apk`.
3. **LinkedIn Minor Follow-Ups (Approval / Retry):**
   - **About Section:** Existing 1,635-char About section still references `Fitness 1.0`; approve updating that reference to `PACEUP (v3.0.0)`.
   - **Project & Featured Link Preview:** Retry replacing the old `fitness-1.0` media link in LinkedIn Project & Featured with `https://github.com/Vnagajagadeesh/PACEUP` once LinkedIn's link-preview cache refreshes.
   - **Honors & Awards (`AVIRBHAV 2026`):** Confirm exact date, organizer/issuer, and description if you want `AVIRBHAV 2026 Finalist (Team of four, Final Round — ENDGAME)` added to LinkedIn.
4. **GitHub Pinned Repositories Check:**
   - Confirm on `https://github.com/Vnagajagadeesh` that `PACEUP` is pinned on your profile.
