# PACEUP — Fitness, Health & Lifestyle Ecosystem

**Current Release:** `10.0.0` (`versionCode: 43`)  
**Package ID:** `com.jd.fitness`  
**Repository:** https://github.com/Vnagajagadeesh/PACEUP

PACEUP is an offline-first Android fitness, nutrition, health, and lifestyle application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **DataStore**, **WorkManager**, **Health Connect**, and **Supabase**.

## Key Features
- **Unified Personal Health & Fitness Ecosystem (7.0.0)**: `PaceUpIntelligenceEngine.buildEcosystemSnapshot(...)` unifies daily activity, nutrition, hydration, habit consistency, weekly training plans, and coaching priorities while distinguishing unrecorded data from zero values.
- **Six-Pillar Navigation**: **Home**, **Train**, **Nutrition**, **Health**, **Lifestyle**, and **Insights**.
- **Seven Themes**: Minimalistic, Dark Premium, Light Modern, AMOLED Black, Nature & Wellness, Vibrant Fitness, and Elegant Premium.
- **Food Intelligence 2.0**: Offline Indian & South Indian food database (Idli, Masala Dosa, Sambar, Kanda Poha, Aloo Paratha, Rajma Chawal, Buttermilk/Chaas, etc.) with serving-size scaling and an AI Food Scanner sheet (Camera/Gallery + confirmation workflow).
- **Cloud Sync 2.0**: `SyncConflictPolicy` (timestamp-based conflict resolution that preserves newer local records) and `validateBackupPayload` integrity checks before restore.
- **Seven Home-Screen Widgets**: Daily Steps, Daily Calories, Calories Remaining, Hydration, Daily Fitness, Combined Health, and Weekly Progress.
- **Automatic Step Tracking**: `StepCounterEngine` for `TYPE_STEP_COUNTER` delta calculation, daily reset, and Health Connect reconciliation.

## Build & Test
```bash
# Run unit tests
.\gradlew.bat testDebugUnitTest

# Build debug & release APKs / AAB
.\gradlew.bat assembleDebug assembleRelease bundleRelease
```

## External Configuration (Optional Cloud Features)
- **AI Food Scanner**: Deploy `supabase/functions/food-analyze` and set `AI_VISION_API_KEY` in Supabase secrets.
- **Google OAuth & Account Deletion**: Enable Google provider in Supabase Auth and deploy `supabase/functions/delete-account`.
- **On-Device Vision**: Bundle a licensed `.tflite` food-classification model in `app/src/main/assets/`.
