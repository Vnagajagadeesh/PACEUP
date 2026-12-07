package com.jd.fitness.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.jd.fitness.data.local.entity.FoodEntryEntity
import com.jd.fitness.data.local.entity.WaterLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NutritionDao {
    // --- Food Entries ---
    @Query("SELECT * FROM food_entries WHERE isDeleted = 0 AND date = :date ORDER BY timestamp DESC")
    fun getFoodEntriesForDate(date: String): Flow<List<FoodEntryEntity>>

    @Query("SELECT * FROM food_entries WHERE isDeleted = 0 AND date >= :startDate AND date <= :endDate ORDER BY date DESC, timestamp DESC")
    fun getFoodEntriesBetween(startDate: String, endDate: String): Flow<List<FoodEntryEntity>>

    @Query("SELECT * FROM food_entries ORDER BY id ASC")
    suspend fun getAllFoodEntriesRawOnce(): List<FoodEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodEntry(entry: FoodEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodEntries(entries: List<FoodEntryEntity>)

    @Update
    suspend fun updateFoodEntry(entry: FoodEntryEntity)

    @Query("UPDATE food_entries SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun softDeleteFoodEntry(id: Long, updatedAt: Long = System.currentTimeMillis())

    // --- Water Logs ---
    @Query("SELECT * FROM water_logs WHERE isDeleted = 0 AND date = :date ORDER BY timestamp DESC")
    fun getWaterLogsForDate(date: String): Flow<List<WaterLogEntity>>

    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_logs WHERE isDeleted = 0 AND date = :date")
    suspend fun getTotalWaterForDateOnce(date: String): Int

    @Query("SELECT * FROM water_logs WHERE isDeleted = 0 AND date >= :startDate AND date <= :endDate ORDER BY date DESC, timestamp DESC")
    fun getWaterLogsBetween(startDate: String, endDate: String): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs ORDER BY id ASC")
    suspend fun getAllWaterLogsRawOnce(): List<WaterLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(log: WaterLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLogs(logs: List<WaterLogEntity>)

    @Query("UPDATE water_logs SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun softDeleteWaterLog(id: Long, updatedAt: Long = System.currentTimeMillis())
}
