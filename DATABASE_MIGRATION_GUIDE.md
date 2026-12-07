# Database & Migration Audit & Guide

**Database File:** `fitness_database.db` (Room SQLite)  
**Current Schema Version:** `3`  
**Migration Policy:** Strict non-destructive migrations (`addMigrations(...)`). `fallbackToDestructiveMigration()` is **never** used.

---

## 1. Current Schema Audit (Version 3 — 17 Tables)

### Legacy V1 Tables (Preserved across all upgrades)
1. `challenges`
2. `habits`
3. `habit_logs`
4. `weight_logs`
5. `skincare_routines`
6. `skincare_logs`
7. `fasting_sessions` *(altered in v2 and v3)*
8. `fasting_meals`
9. `step_logs`

### V2 Tables (`MIGRATION_1_2`)
10. `fasting_schedules`
11. `recovery_entries`
12. `planner_tasks`
13. `achievement_records`
14. `weekly_reports`
15. `journal_entries`
16. `coach_insights`
17. `saved_motivation`

---

## 2. Implemented Migrations

### `MIGRATION_1_2` (FITNESS 1.0 -> 1.2)
- Altered `fasting_sessions` (`plannedStartTime`, `plannedEndTime`).
- Created tables 10–17 with `CREATE TABLE IF NOT EXISTS` and required indices.

### `MIGRATION_2_3` (FITNESS 1.2 -> Cadence 2.0.0)
- Altered `fasting_sessions`: added `timeZoneId TEXT NOT NULL DEFAULT 'UTC'`, `isManualEntry INTEGER NOT NULL DEFAULT 0`, `createdAt INTEGER NOT NULL DEFAULT 0`, `updatedAt INTEGER NOT NULL DEFAULT 0`, and backfilled `createdAt`/`updatedAt` from existing `startTime`/`endTime`.
- Safely removed default alcohol and smoking habits and their logs (`WHERE isDefault = 1 AND (LOWER(title) LIKE '%alcohol%' OR LOWER(title) LIKE '%smoking%')`), preserving all custom habits and unrelated logs.

---

## 3. Audit Gaps & Planned `MIGRATION_3_4` (Cadence 3.0)

### Current Audit Gaps
1. **`exportSchema = false`:** Currently disabled in `FitnessDatabase.kt`. For Cadence 3.0, set `exportSchema = true` and configure `ksp { arg("room.schemaLocation", "$projectDir/schemas") }` in `app/build.gradle.kts` so Room exports JSON schemas and supports automated `MigrationTestHelper` tests.
2. **Sync Conflict Metadata:** Existing tables lack `syncId` (UUID) and `isDeleted` soft-delete tombstones, which are needed for reliable multi-device conflict resolution.

### Planned `MIGRATION_3_4` Tables (Phase 4 & 5)
- `exercises` (seeded library + custom exercises)
- `workout_routines` & `workout_routine_exercises`
- `workout_sessions` & `workout_sets`
- `food_entries` (calories, protein, carbs, fat, servingSize, `isVerifiedSource`)
- `water_logs` (date, amountMl, timestamp)
- `goals` (title, targetDate, category, progress, milestones)

All new tables will be created with `CREATE TABLE IF NOT EXISTS` without modifying or dropping any existing v1–v3 user data.
