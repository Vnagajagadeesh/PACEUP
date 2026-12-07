package com.jd.fitness.ui.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jd.fitness.data.local.FitnessDatabase
import com.jd.fitness.data.local.entity.GoalEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GoalsUiState(
    val activeGoals: List<GoalEntity> = emptyList(),
    val archivedGoals: List<GoalEntity> = emptyList(),
    val showArchived: Boolean = false,
    val showGoalDialog: Boolean = false,
    val editingGoal: GoalEntity? = null
)

class GoalViewModel(
    private val database: FitnessDatabase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalsUiState())
    val uiState: StateFlow<GoalsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            database.goalDao().getActiveGoals().collect { list ->
                _uiState.value = _uiState.value.copy(activeGoals = list)
            }
        }
        viewModelScope.launch {
            database.goalDao().getArchivedGoals().collect { list ->
                _uiState.value = _uiState.value.copy(archivedGoals = list)
            }
        }
    }

    fun toggleShowArchived(show: Boolean) {
        _uiState.value = _uiState.value.copy(showArchived = show)
    }

    fun openGoalDialog(goal: GoalEntity? = null) {
        _uiState.value = _uiState.value.copy(showGoalDialog = true, editingGoal = goal)
    }

    fun closeGoalDialog() {
        _uiState.value = _uiState.value.copy(showGoalDialog = false, editingGoal = null)
    }

    fun saveGoal(
        title: String,
        description: String,
        category: String,
        targetValue: Int,
        unitLabel: String,
        milestonesCount: Int,
        targetDate: String
    ) {
        if (title.isBlank() || targetValue <= 0) return
        viewModelScope.launch {
            val existing = _uiState.value.editingGoal
            if (existing == null) {
                database.goalDao().insertGoal(
                    GoalEntity(
                        title = title.trim(),
                        description = description.trim(),
                        category = category.ifBlank { "Wellness" },
                        targetValue = targetValue,
                        unitLabel = unitLabel.ifBlank { "units" },
                        milestonesCount = milestonesCount.coerceIn(1, 20),
                        targetDate = targetDate.trim()
                    )
                )
            } else {
                val updated = GoalCalculator.applyGoalEdit(
                    existing = existing,
                    title = title,
                    description = description,
                    category = category,
                    targetValue = targetValue,
                    unitLabel = unitLabel,
                    milestonesCount = milestonesCount,
                    targetDate = targetDate
                )
                database.goalDao().updateGoal(updated)
            }
            closeGoalDialog()
        }
    }

    fun incrementProgress(goal: GoalEntity, delta: Int) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val newVal = (goal.currentValue + delta).coerceAtLeast(0)
            val completed = newVal >= goal.targetValue
            database.goalDao().updateGoal(
                goal.copy(
                    currentValue = newVal,
                    isCompleted = completed,
                    completedAt = if (completed) (goal.completedAt ?: now) else null,
                    updatedAt = now
                )
            )
        }
    }

    fun setArchived(goalId: Long, archived: Boolean) {
        viewModelScope.launch {
            database.goalDao().setArchived(goalId, archived)
        }
    }

    fun deleteGoal(goalId: Long) {
        viewModelScope.launch {
            database.goalDao().softDeleteGoal(goalId)
        }
    }
}
