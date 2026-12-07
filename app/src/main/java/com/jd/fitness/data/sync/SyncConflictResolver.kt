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

    fun mergePayloads(local: SyncPayload, remote: SyncPayload): SyncPayload {
        return local.copy(
            version = maxOf(local.version, remote.version),
            updatedAt = maxOf(local.updatedAt, remote.updatedAt),
            stepLogs = mergeStepLogsByDate(local.stepLogs, remote.stepLogs),
            exercises = mergeBySyncId(local.exercises, remote.exercises, { it.syncId }, { it.updatedAt }, { it.isDeleted }),
            workoutRoutines = mergeBySyncId(local.workoutRoutines, remote.workoutRoutines, { it.syncId }, { it.updatedAt }, { it.isDeleted }),
            workoutSessions = mergeBySyncId(local.workoutSessions, remote.workoutSessions, { it.syncId }, { it.updatedAt }, { it.isDeleted }),
            foodEntries = mergeBySyncId(local.foodEntries, remote.foodEntries, { it.syncId }, { it.updatedAt }, { it.isDeleted }),
            waterLogs = mergeBySyncId(local.waterLogs, remote.waterLogs, { it.syncId }, { it.updatedAt }, { it.isDeleted }),
            goals = mergeBySyncId(local.goals, remote.goals, { it.syncId }, { it.updatedAt }, { it.isDeleted })
        )
    }
}
