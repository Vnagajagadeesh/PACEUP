package com.jd.fitness.ui.screens.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jd.fitness.data.local.FitnessDatabase
import com.jd.fitness.data.local.entity.ExerciseEntity
import com.jd.fitness.data.local.entity.WorkoutRoutineEntity
import com.jd.fitness.data.local.entity.WorkoutRoutineExerciseEntity
import com.jd.fitness.data.local.entity.WorkoutSessionEntity
import com.jd.fitness.data.local.entity.WorkoutSetEntity
import com.jd.fitness.data.preferences.UnitSystem
import com.jd.fitness.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

data class WorkoutUiState(
    val exercises: List<ExerciseEntity> = emptyList(),
    val routines: List<WorkoutRoutineEntity> = emptyList(),
    val sessions: List<WorkoutSessionEntity> = emptyList(),
    val selectedTab: Int = 0, // 0 = Active/Log, 1 = Routines, 2 = Exercises, 3 = History
    val activeTitle: String = "",
    val activeStartTime: Long? = null,
    val activeSets: List<WorkoutSetEntity> = emptyList(),
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val selectedMuscleFilter: String = "All",
    val searchQuery: String = "",
    val experienceLevel: String = "Beginner",
    val selectedExerciseName: String? = null,
    val selectedExerciseStats: ExerciseStats? = null,
    val selectedExerciseProgression: ProgressionRecommendation? = null,
    val statusMessage: String? = null
)

class WorkoutViewModel(
    private val database: FitnessDatabase,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkoutUiState())
    val uiState: StateFlow<WorkoutUiState> = _uiState.asStateFlow()

    // Isolated rest timer state so ticking does not recompose outer screens
    private val _restSecondsLeft = MutableStateFlow(0)
    val restSecondsLeft: StateFlow<Int> = _restSecondsLeft.asStateFlow()
    private var restTimerJob: Job? = null

    init {
        viewModelScope.launch {
            database.workoutDao().getAllExercises().collect { list ->
                _uiState.value = _uiState.value.copy(exercises = list)
            }
        }
        viewModelScope.launch {
            database.workoutDao().getAllRoutines().collect { list ->
                _uiState.value = _uiState.value.copy(routines = list)
            }
        }
        viewModelScope.launch {
            database.workoutDao().getAllSessions().collect { list ->
                _uiState.value = _uiState.value.copy(sessions = list)
            }
        }
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                _uiState.value = _uiState.value.copy(
                    unitSystem = prefs.unitSystem,
                    experienceLevel = prefs.experienceLevel
                )
            }
        }
    }

    fun selectTab(tab: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun setMuscleFilter(muscle: String) {
        _uiState.value = _uiState.value.copy(selectedMuscleFilter = muscle)
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun inspectExerciseIntelligence(exercise: ExerciseEntity) {
        viewModelScope.launch {
            val allSets = database.workoutDao().getAllSetsOnce()
            val exerciseSets = allSets.filter { it.exerciseId == exercise.id }
            val stats = TrainingIntelligenceEngine.calculateExerciseStats(exerciseSets)
            val progression = TrainingIntelligenceEngine.suggestProgression(
                exerciseName = exercise.name,
                recentSets = exerciseSets,
                experienceLevel = _uiState.value.experienceLevel
            )
            _uiState.value = _uiState.value.copy(
                selectedExerciseName = exercise.name,
                selectedExerciseStats = stats,
                selectedExerciseProgression = progression
            )
        }
    }

    fun clearExerciseIntelligence() {
        _uiState.value = _uiState.value.copy(
            selectedExerciseName = null,
            selectedExerciseStats = null,
            selectedExerciseProgression = null
        )
    }

    fun startWorkout(title: String = "Workout Session") {
        _uiState.value = _uiState.value.copy(
            activeTitle = title.ifBlank { "Workout Session" },
            activeStartTime = System.currentTimeMillis(),
            activeSets = emptyList(),
            selectedTab = 0
        )
    }

    fun addSetToActiveSession(exercise: ExerciseEntity, reps: Int, displayWeight: Double, restSeconds: Int = 90) {
        if (reps <= 0) return
        if (_uiState.value.activeStartTime == null) {
            startWorkout("Workout Session")
        }
        val currentSets = _uiState.value.activeSets
        val setNumber = currentSets.count { it.exerciseId == exercise.id } + 1
        val canonicalKg = WorkoutCalculator.toCanonicalKg(displayWeight.coerceAtLeast(0.0), _uiState.value.unitSystem)
        val newSet = WorkoutSetEntity(
            sessionId = 0L,
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            setNumber = setNumber,
            reps = reps,
            weightKg = canonicalKg,
            restSeconds = restSeconds
        )
        _uiState.value = _uiState.value.copy(activeSets = currentSets + newSet)
        startRestTimer(restSeconds)
    }

    fun removeActiveSet(index: Int) {
        val list = _uiState.value.activeSets.toMutableList()
        if (index in list.indices) {
            list.removeAt(index)
            _uiState.value = _uiState.value.copy(activeSets = list)
        }
    }

    fun finishAndSaveWorkout(notes: String = "") {
        val start = _uiState.value.activeStartTime ?: return
        val sets = _uiState.value.activeSets
        val title = _uiState.value.activeTitle.ifBlank { "Workout Session" }
        val end = System.currentTimeMillis()
        viewModelScope.launch {
            val session = WorkoutSessionEntity(
                title = title,
                date = LocalDate.now().toString(),
                startTime = start,
                endTime = end,
                notes = notes.trim()
            )
            database.workoutDao().saveSessionWithSets(session, sets)
            stopRestTimer()
            _uiState.value = _uiState.value.copy(
                activeTitle = "",
                activeStartTime = null,
                activeSets = emptyList(),
                statusMessage = "Workout saved (${sets.size} sets).",
                selectedTab = 3
            )
        }
    }

    fun discardActiveWorkout() {
        stopRestTimer()
        _uiState.value = _uiState.value.copy(
            activeTitle = "",
            activeStartTime = null,
            activeSets = emptyList()
        )
    }

    fun createCustomExercise(name: String, muscleGroup: String, equipment: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            database.workoutDao().insertExercise(
                ExerciseEntity(
                    name = name.trim(),
                    muscleGroup = muscleGroup.ifBlank { "Full Body" },
                    equipment = equipment.ifBlank { "Bodyweight" },
                    isCustom = true
                )
            )
            _uiState.value = _uiState.value.copy(statusMessage = "Exercise '${name.trim()}' added.")
        }
    }

    fun createRoutine(name: String, description: String, exerciseIds: List<Long>) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val routineId = database.workoutDao().insertRoutine(
                WorkoutRoutineEntity(name = name.trim(), description = description.trim())
            )
            val links = exerciseIds.mapIndexed { idx, exId ->
                WorkoutRoutineExerciseEntity(routineId = routineId, exerciseId = exId, orderIndex = idx)
            }
            if (links.isNotEmpty()) {
                database.workoutDao().insertRoutineExercises(links)
            }
            _uiState.value = _uiState.value.copy(statusMessage = "Routine '${name.trim()}' saved.")
        }
    }

    fun deleteRoutine(id: Long) {
        viewModelScope.launch {
            database.workoutDao().softDeleteRoutine(id)
        }
    }

    fun deleteSession(id: Long) {
        viewModelScope.launch {
            database.workoutDao().softDeleteSession(id)
        }
    }

    fun startRestTimer(seconds: Int) {
        restTimerJob?.cancel()
        _restSecondsLeft.value = seconds.coerceAtLeast(0)
        restTimerJob = viewModelScope.launch {
            while (_restSecondsLeft.value > 0) {
                delay(1000L)
                _restSecondsLeft.value = (_restSecondsLeft.value - 1).coerceAtLeast(0)
            }
        }
    }

    fun stopRestTimer() {
        restTimerJob?.cancel()
        _restSecondsLeft.value = 0
    }

    fun clearStatusMessage() {
        _uiState.value = _uiState.value.copy(statusMessage = null)
    }
}
