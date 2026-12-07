package com.jd.fitness.ui.screens.nutrition

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jd.fitness.data.local.FitnessDatabase
import com.jd.fitness.data.local.entity.FoodEntryEntity
import com.jd.fitness.data.local.entity.WaterLogEntity
import com.jd.fitness.data.preferences.UnitSystem
import com.jd.fitness.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class NutritionUiState(
    val todayDate: String = LocalDate.now().toString(),
    val foodEntries: List<FoodEntryEntity> = emptyList(),
    val waterLogs: List<WaterLogEntity> = emptyList(),
    val summary: NutritionDailySummary = NutritionDailySummary(0, 0f, 0f, 0f, 0, 0),
    val totalWaterMl: Int = 0,
    val weeklyWaterAvgMl: Int = 0,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val showAddFoodDialog: Boolean = false,
    val editingFood: FoodEntryEntity? = null
)

class NutritionViewModel(
    private val database: FitnessDatabase,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NutritionUiState())
    val uiState: StateFlow<NutritionUiState> = _uiState.asStateFlow()

    init {
        val today = LocalDate.now().toString()
        val weekAgo = LocalDate.now().minusDays(6).toString()

        viewModelScope.launch {
            database.nutritionDao().getFoodEntriesForDate(today).collect { list ->
                _uiState.value = _uiState.value.copy(
                    foodEntries = list,
                    summary = NutritionCalculator.summarizeDay(list)
                )
            }
        }
        viewModelScope.launch {
            database.nutritionDao().getWaterLogsForDate(today).collect { logs ->
                _uiState.value = _uiState.value.copy(
                    waterLogs = logs,
                    totalWaterMl = NutritionCalculator.summarizeWaterMl(logs)
                )
            }
        }
        viewModelScope.launch {
            database.nutritionDao().getWaterLogsBetween(weekAgo, today).collect { weekLogs ->
                val avg = NutritionCalculator.summarizeWaterMl(weekLogs) / 7
                _uiState.value = _uiState.value.copy(weeklyWaterAvgMl = avg)
            }
        }
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                _uiState.value = _uiState.value.copy(unitSystem = prefs.unitSystem)
            }
        }
    }

    fun addWater(amountMl: Int) {
        if (amountMl <= 0) return
        viewModelScope.launch {
            database.nutritionDao().insertWaterLog(
                WaterLogEntity(
                    date = LocalDate.now().toString(),
                    amountMl = amountMl
                )
            )
        }
    }

    fun deleteWaterLog(id: Long) {
        viewModelScope.launch {
            database.nutritionDao().softDeleteWaterLog(id)
        }
    }

    fun openAddFoodDialog(editing: FoodEntryEntity? = null) {
        _uiState.value = _uiState.value.copy(showAddFoodDialog = true, editingFood = editing)
    }

    fun closeFoodDialog() {
        _uiState.value = _uiState.value.copy(showAddFoodDialog = false, editingFood = null)
    }

    fun saveFoodEntry(
        name: String,
        mealType: String,
        servingSize: String,
        calories: Int,
        protein: Float,
        carbs: Float,
        fat: Float,
        isEstimated: Boolean
    ) {
        if (name.isBlank() || calories < 0) return
        viewModelScope.launch {
            val editing = _uiState.value.editingFood
            if (editing == null) {
                database.nutritionDao().insertFoodEntry(
                    FoodEntryEntity(
                        date = LocalDate.now().toString(),
                        mealType = mealType,
                        name = name.trim(),
                        servingSize = servingSize.ifBlank { "1 serving" },
                        calories = calories,
                        proteinGrams = protein.coerceAtLeast(0f),
                        carbsGrams = carbs.coerceAtLeast(0f),
                        fatGrams = fat.coerceAtLeast(0f),
                        isEstimated = isEstimated
                    )
                )
            } else {
                database.nutritionDao().updateFoodEntry(
                    editing.copy(
                        mealType = mealType,
                        name = name.trim(),
                        servingSize = servingSize.ifBlank { "1 serving" },
                        calories = calories,
                        proteinGrams = protein.coerceAtLeast(0f),
                        carbsGrams = carbs.coerceAtLeast(0f),
                        fatGrams = fat.coerceAtLeast(0f),
                        isEstimated = isEstimated,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
            closeFoodDialog()
        }
    }

    fun deleteFoodEntry(id: Long) {
        viewModelScope.launch {
            database.nutritionDao().softDeleteFoodEntry(id)
        }
    }
}
