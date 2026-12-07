package com.jd.fitness.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(
    tableName = "goals",
    indices = [Index(value = ["isArchived"]), Index(value = ["syncId"], unique = true)]
)
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "Wellness", // Fitness, Study, Habits, Nutrition, Wellness
    val targetValue: Int = 100,
    val currentValue: Int = 0,
    val unitLabel: String = "units",
    val milestonesCount: Int = 4,
    val targetDate: String = "", // YYYY-MM-DD optional
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val syncId: String = UUID.randomUUID().toString(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
