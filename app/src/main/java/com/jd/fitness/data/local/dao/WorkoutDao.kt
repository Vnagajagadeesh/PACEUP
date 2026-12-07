package com.jd.fitness.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.jd.fitness.data.local.entity.ExerciseEntity
import com.jd.fitness.data.local.entity.WorkoutRoutineEntity
import com.jd.fitness.data.local.entity.WorkoutRoutineExerciseEntity
import com.jd.fitness.data.local.entity.WorkoutSessionEntity
import com.jd.fitness.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    // --- Exercises ---
    @Query("SELECT * FROM exercises WHERE isDeleted = 0 ORDER BY isCustom ASC, name ASC")
    fun getAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises ORDER BY id ASC")
    suspend fun getAllExercisesRawOnce(): List<ExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>): List<Long>

    @Query("SELECT COUNT(*) FROM exercises WHERE isDeleted = 0")
    suspend fun countActiveExercises(): Int

    // --- Routines ---
    @Query("SELECT * FROM workout_routines WHERE isDeleted = 0 ORDER BY updatedAt DESC")
    fun getAllRoutines(): Flow<List<WorkoutRoutineEntity>>

    @Query("SELECT * FROM workout_routines ORDER BY id ASC")
    suspend fun getAllRoutinesRawOnce(): List<WorkoutRoutineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: WorkoutRoutineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutines(routines: List<WorkoutRoutineEntity>): List<Long>

    @Query("UPDATE workout_routines SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun softDeleteRoutine(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM workout_routine_exercises WHERE routineId = :routineId ORDER BY orderIndex ASC")
    fun getRoutineExercises(routineId: Long): Flow<List<WorkoutRoutineExerciseEntity>>

    @Query("SELECT * FROM workout_routine_exercises ORDER BY id ASC")
    suspend fun getAllRoutineExercisesOnce(): List<WorkoutRoutineExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercise(item: WorkoutRoutineExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercises(items: List<WorkoutRoutineExerciseEntity>)

    @Query("DELETE FROM workout_routine_exercises WHERE id = :id")
    suspend fun deleteRoutineExerciseById(id: Long)

    // --- Sessions & Sets ---
    @Query("SELECT * FROM workout_sessions WHERE isDeleted = 0 ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE isDeleted = 0 AND date = :date ORDER BY startTime DESC")
    fun getSessionsForDate(date: String): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE isDeleted = 0 AND date = :date ORDER BY startTime DESC")
    suspend fun getSessionsForDateOnce(date: String): List<WorkoutSessionEntity>

    @Query("SELECT * FROM workout_sessions ORDER BY id ASC")
    suspend fun getAllSessionsRawOnce(): List<WorkoutSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<WorkoutSessionEntity>)

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Query("UPDATE workout_sessions SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun softDeleteSession(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY id ASC")
    fun getSetsForSession(sessionId: Long): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY id ASC")
    suspend fun getSetsForSessionOnce(sessionId: Long): List<WorkoutSetEntity>

    @Query("SELECT * FROM workout_sets ORDER BY id ASC")
    suspend fun getAllSetsOnce(): List<WorkoutSetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSet(set: WorkoutSetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSets(sets: List<WorkoutSetEntity>)

    @Query("DELETE FROM workout_sets WHERE id = :id")
    suspend fun deleteSetById(id: Long)

    @Transaction
    suspend fun saveSessionWithSets(session: WorkoutSessionEntity, sets: List<WorkoutSetEntity>): Long {
        val totalVol = sets.sumOf { it.weightKg * it.reps }
        val sessionId = insertSession(
            session.copy(
                totalVolumeKg = totalVol,
                totalSets = sets.size,
                updatedAt = System.currentTimeMillis()
            )
        )
        if (sets.isNotEmpty()) {
            insertSets(sets.map { it.copy(sessionId = sessionId) })
        }
        return sessionId
    }
}
