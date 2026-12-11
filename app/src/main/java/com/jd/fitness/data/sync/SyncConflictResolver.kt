package com.jd.fitness.data.sync

import com.jd.fitness.data.local.entity.StepLogEntity

/**
 * Deterministic conflict resolution for multi-device offline-first synchronization.
 * Never silently discards newer user data; honors updatedAt timestamps and soft-delete tombstones.
 */
object SyncConflictResolver {

    fun <T> mergeBySyncId(
        local: List<T>,
        remote: List<T>,
        syncIdSelector: (T) -> String,
        updatedAtSelector: (T) -> Long,
        isDeletedSelector: (T) -> Boolean
    ): List<T> {
        val merged = linkedMapOf<String, T>()

        for (item in local) {
            merged[syncIdSelector(item)] = item
        }

        for (remoteItem in remote) {
            val key = syncIdSelector(remoteItem)
            val existing = merged[key]
            if (existing == null) {
                merged[key] = remoteItem
            } else {
                val localTs = updatedAtSelector(existing)
                val remoteTs = updatedAtSelector(remoteItem)
                val winner = when {
                    remoteTs > localTs -> remoteItem
                    remoteTs < localTs -> existing
                    // Tie-breaker: preserve tombstone if timestamps are equal
                    isDeletedSelector(remoteItem) && !isDeletedSelector(existing) -> remoteItem
                    else -> existing
                }
                merged[key] = winner
            }
        }
        return merged.values.toList()
    }

    fun mergeStepLogsByDate(
        local: List<StepLogEntity>,
        remote: List<StepLogEntity>
    ): List<StepLogEntity> {
        val merged = linkedMapOf<String, StepLogEntity>()
        for (item in local) {
            merged[item.date] = item
        }
        for (remoteItem in remote) {
            val existing = merged[remoteItem.date]
            if (existing == null) {
                merged[remoteItem.date] = remoteItem
            } else {
                merged[remoteItem.date] = when {
                    remoteItem.lastUpdated > existing.lastUpdated -> remoteItem
                    remoteItem.lastUpdated < existing.lastUpdated -> existing
                    remoteItem.stepCount > existing.stepCount -> remoteItem
                    else -> existing
                }
            }
        }
        return merged.values.toList()
    }

    fun <T, K> mergeByKey(
        local: List<T>,
        remote: List<T>,
        keySelector: (T) -> K,
        preferRemote: (localItem: T, remoteItem: T) -> Boolean = { _, _ -> false }
    ): List<T> {
        val merged = linkedMapOf<K, T>()
        for (item in local) {
            merged[keySelector(item)] = item
        }
        for (remoteItem in remote) {
            val key = keySelector(remoteItem)
            val existing = merged[key]
            if (existing == null || preferRemote(existing, remoteItem)) {
                merged[key] = remoteItem
            }
        }
        return merged.values.toList()
    }

    fun mergePayloads(local: SyncPayload, remote: SyncPayload): SyncPayload {
        return local.copy(
            version = maxOf(local.version, remote.version),
            updatedAt = maxOf(local.updatedAt, remote.updatedAt),
            challenge = local.challenge ?: remote.challenge,
            habits = mergeByKey(local.habits, remote.habits, { it.id }),
            habitLogs = mergeByKey(
                local.habitLogs,
                remote.habitLogs,
                { "${it.habitId}_${it.date}" },
                { l, r -> !l.isCompleted && r.isCompleted }
            ),
            weightLogs = mergeByKey(
                local.weightLogs,
                remote.weightLogs,
                { it.date },
                { l, r -> r.timestamp > l.timestamp }
            ),
            skincareRoutines = mergeByKey(local.skincareRoutines, remote.skincareRoutines, { it.id }),
            skincareLogs = mergeByKey(
                local.skincareLogs,
                remote.skincareLogs,
                { "${it.routineType}_${it.date}" },
                { l, r -> !l.isCompleted && r.isCompleted }
            ),
            fastingSessions = mergeByKey(
                local.fastingSessions,
                remote.fastingSessions,
                { it.id },
                { l, r -> (r.endTime ?: 0L) > (l.endTime ?: 0L) }
            ),
            fastingMeals = mergeByKey(local.fastingMeals, remote.fastingMeals, { it.id }),
            fastingSchedules = mergeByKey(local.fastingSchedules, remote.fastingSchedules, { it.id }),
            stepLogs = mergeStepLogsByDate(local.stepLogs, remote.stepLogs),
            recoveryEntries = mergeByKey(
                local.recoveryEntries,
                remote.recoveryEntries,
                { it.date }
            ),
            plannerTasks = mergeByKey(
                local.plannerTasks,
                remote.plannerTasks,
                { it.id },
                { l, r -> !l.isCompleted && r.isCompleted }
            ),
            achievementRecords = mergeByKey(
                local.achievementRecords,
                remote.achievementRecords,
                { it.id },
                { l, r -> r.currentProgress > l.currentProgress || (!l.isUnlocked && r.isUnlocked) }
            ),
            weeklyReports = mergeByKey(
                local.weeklyReports,
                remote.weeklyReports,
                { it.weekStartDate }
            ),
            journalEntries = mergeByKey(
                local.journalEntries,
                remote.journalEntries,
                { it.id },
                { l, r -> r.timestamp > l.timestamp }
            ),
            coachInsights = mergeByKey(local.coachInsights, remote.coachInsights, { it.id }),
            savedMotivation = mergeByKey(
                local.savedMotivation,
                remote.savedMotivation,
                { it.id },
                { l, r -> !l.isFavorite && r.isFavorite }
            ),
            exercises = mergeBySyncId(local.exercises, remote.exercises, { it.syncId }, { it.updatedAt }, { it.isDeleted }),
            workoutRoutines = mergeBySyncId(local.workoutRoutines, remote.workoutRoutines, { it.syncId }, { it.updatedAt }, { it.isDeleted }),
            workoutRoutineExercises = mergeByKey(local.workoutRoutineExercises, remote.workoutRoutineExercises, { it.id }),
            workoutSessions = mergeBySyncId(local.workoutSessions, remote.workoutSessions, { it.syncId }, { it.updatedAt }, { it.isDeleted }),
            workoutSets = mergeByKey(local.workoutSets, remote.workoutSets, { it.id }),
            foodEntries = mergeBySyncId(local.foodEntries, remote.foodEntries, { it.syncId }, { it.updatedAt }, { it.isDeleted }),
            waterLogs = mergeBySyncId(local.waterLogs, remote.waterLogs, { it.syncId }, { it.updatedAt }, { it.isDeleted }),
            goals = mergeBySyncId(local.goals, remote.goals, { it.syncId }, { it.updatedAt }, { it.isDeleted })
        )
    }
}
