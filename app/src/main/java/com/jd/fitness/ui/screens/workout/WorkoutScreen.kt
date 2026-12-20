package com.jd.fitness.ui.screens.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.jd.fitness.data.intelligence.PaceUpAdventureWorld
import com.jd.fitness.ui.components.PaceUpWorldHeader
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jd.fitness.data.intelligence.PaceUpCoachEngine
import com.jd.fitness.data.intelligence.PaceUpExperienceLevel
import com.jd.fitness.data.intelligence.PaceUpTrainingIntelligence
import com.jd.fitness.data.intelligence.PaceUpUserContext
import com.jd.fitness.data.local.entity.ExerciseEntity
import com.jd.fitness.ui.components.HolographicButton
import com.jd.fitness.ui.components.HolographicStatBadge
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.components.PaceUpTopBar
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel,
    onBack: () -> Unit = {},
    onHome: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    var showAddSetDialog by remember { mutableStateOf(false) }
    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var showAddRoutineDialog by remember { mutableStateOf(false) }
    var selectedExerciseForSet by remember { mutableStateOf<ExerciseEntity?>(null) }
    var sessionNotes by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf(PaceUpExperienceLevel.BEGINNER) }

    val unitLabel = state.unitSystem.weightUnit

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PaceUpWorldHeader(PaceUpAdventureWorld.TRAINING_WORLD)
        }
        item {
            PaceUpTopBar(
                title = "Train",
                subtitle = "Routines, exercise library & live tracking",
                onBack = onBack,
                onHome = onHome
            )
        }

        if (state.statusMessage != null) {
            item {
                PaceUpSurface(borderColor = MaterialTheme.colorScheme.primary) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(state.statusMessage!!, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                        TextButton(onClick = { viewModel.clearStatusMessage() }) {
                            Text("OK")
                        }
                    }
                }
            }
        }

        item {
            val tabs = listOf("Active", "Routines", "Exercises", "History")
            TabRow(
                selectedTabIndex = state.selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = state.selectedTab == idx,
                        onClick = { viewModel.selectTab(idx) },
                        text = { Text(label, fontSize = 12.sp) }
                    )
                }
            }
        }

        when (state.selectedTab) {
            // TAB 0: ACTIVE WORKOUT RUNNER
            0 -> {
                item {
                    val trainRec = remember(state.sessions.size) {
                        PaceUpTrainingIntelligence.recommend(
                            PaceUpUserContext(
                                todaySteps = 0,
                                stepGoal = 10000,
                                caloriesConsumed = 0,
                                calorieGoal = 2000,
                                proteinG = 0f,
                                waterMl = 0,
                                completedHabits = 0,
                                totalHabits = 0,
                                workoutsLast7Days = state.sessions.size
                            )
                        )
                    }
                    PaceUpSurface {
                        Text(trainRec.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${trainRec.explanation} (${trainRec.reasoning})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PaceUpExperienceLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = selectedLevel == level,
                                    onClick = { selectedLevel = level },
                                    label = { Text(level.name.lowercase().replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = PaceUpCoachEngine.buildWeeklyTrainingPlan(selectedLevel, state.sessions.size, null),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                item {
                    RestTimerBanner(
                        restSecondsFlow = viewModel.restSecondsLeft,
                        onStop = { viewModel.stopRestTimer() }
                    )
                }

                if (state.activeStartTime == null) {
                    item {
                        PaceUpSurface {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Ready to Train", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(
                                    "Start a blank session or pick a saved routine from the Routines tab.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                HolographicButton(
                                    text = "Start Workout Session",
                                    icon = Icons.Default.PlayArrow,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    viewModel.startWorkout("Workout Session")
                                }
                            }
                        }
                    }
                } else {
                    item {
                        val totalVol = WorkoutCalculator.toDisplayWeight(
                            WorkoutCalculator.calculateTotalVolumeKg(state.activeSets),
                            state.unitSystem
                        )
                        PaceUpSurface {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(state.activeTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        "${state.activeSets.size} sets • ${String.format(Locale.US, "%.0f", totalVol)} $unitLabel volume",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                OutlinedButton(onClick = { showAddSetDialog = true }) {
                                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Set")
                                }
                            }
                        }
                    }

                    itemsIndexed(state.activeSets) { idx, s ->
                        val dispW = WorkoutCalculator.toDisplayWeight(s.weightKg, state.unitSystem)
                        PaceUpSurface {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${s.exerciseName} • Set ${s.setNumber}", fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${s.reps} reps @ ${String.format(Locale.US, "%.1f", dispW)} $unitLabel",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { viewModel.removeActiveSet(idx) }) {
                                    Icon(Icons.Default.Delete, "Remove set")
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = sessionNotes,
                            onValueChange = { sessionNotes = it },
                            label = { Text("Session Notes (Optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { viewModel.discardActiveWorkout() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Discard")
                            }
                            HolographicButton(
                                text = "Finish & Save",
                                icon = Icons.Default.Check,
                                modifier = Modifier.weight(2f)
                            ) {
                                viewModel.finishAndSaveWorkout(sessionNotes)
                                sessionNotes = ""
                            }
                        }
                    }
                }
            }

            // TAB 1: ROUTINES
            1 -> {
                item {
                    HolographicButton(
                        text = "Create Routine",
                        icon = Icons.Default.Add,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        showAddRoutineDialog = true
                    }
                }

                if (state.routines.isEmpty()) {
                    item {
                        PaceUpSurface {
                            Text(
                                "No custom routines yet. Tap Create Routine to build one.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(state.routines, key = { it.id }) { routine ->
                        PaceUpSurface {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(routine.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    if (routine.description.isNotBlank()) {
                                        Text(routine.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row {
                                    IconButton(onClick = { viewModel.startWorkout(routine.name) }) {
                                        Icon(Icons.Default.PlayArrow, "Start routine", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { viewModel.deleteRoutine(routine.id) }) {
                                        Icon(Icons.Default.Delete, "Delete routine")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 2: EXERCISE LIBRARY
            2 -> {
                item {
                    HolographicButton(
                        text = "Add Custom Exercise",
                        icon = Icons.Default.Add,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        showAddExerciseDialog = true
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        label = { Text("Search exercises or equipment") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val groups = listOf("All", "Chest", "Back", "Legs", "Shoulders", "Arms", "Core", "Cardio")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(groups) { g ->
                            FilterChip(
                                selected = state.selectedMuscleFilter == g,
                                onClick = { viewModel.setMuscleFilter(g) },
                                label = { Text(g, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                val filtered = TrainingIntelligenceEngine.filterExercises(
                    exercises = state.exercises,
                    query = state.searchQuery,
                    muscleGroup = if (state.selectedMuscleFilter == "All") null else state.selectedMuscleFilter
                )
                if (state.selectedExerciseName != null && state.selectedExerciseStats != null && state.selectedExerciseProgression != null) {
                    item {
                        val stats = state.selectedExerciseStats!!
                        val prog = state.selectedExerciseProgression!!
                        PaceUpSurface {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${state.selectedExerciseName} • Intelligence", fontWeight = FontWeight.Bold)
                                TextButton(onClick = { viewModel.clearExerciseIntelligence() }) {
                                    Text("Close", fontSize = 12.sp)
                                }
                            }
                            Text(
                                "Sets: ${stats.totalSets} • Volume: ${stats.totalVolumeKg.toInt()} kg • Max: ${stats.maxWeightKg} kg (${stats.maxReps} reps)",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "${prog.action.name}: ${prog.reason}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                items(filtered, key = { it.id }) { ex ->
                    PaceUpSurface(onClick = {
                        viewModel.inspectExerciseIntelligence(ex)
                        selectedExerciseForSet = ex
                        showAddSetDialog = true
                    }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(ex.name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${ex.muscleGroup} • ${ex.equipment}${if (ex.isCustom) " • Custom" else ""}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.Default.FitnessCenter, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // TAB 3: HISTORY
            else -> {
                if (state.sessions.isEmpty()) {
                    item {
                        PaceUpSurface {
                            Text(
                                "No saved workout sessions yet.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(state.sessions, key = { it.id }) { session ->
                        val dispVol = WorkoutCalculator.toDisplayWeight(session.totalVolumeKg, state.unitSystem)
                        PaceUpSurface {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(session.title, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${session.date} • ${session.totalSets} sets",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (session.notes.isNotBlank()) {
                                        Text(session.notes, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    HolographicStatBadge(
                                        label = "VOLUME",
                                        value = "${String.format(Locale.US, "%.0f", dispVol)} $unitLabel"
                                    )
                                    IconButton(onClick = { viewModel.deleteSession(session.id) }) {
                                        Icon(Icons.Default.Delete, "Delete session")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    // --- ADD SET DIALOG ---
    if (showAddSetDialog) {
        val chosen = selectedExerciseForSet ?: state.exercises.firstOrNull()
        var exSelection by remember(chosen) { mutableStateOf(chosen) }
        var repsInput by remember { mutableStateOf("10") }
        var weightInput by remember { mutableStateOf("0") }

        AlertDialog(
            onDismissRequest = { showAddSetDialog = false },
            title = { Text("Log Workout Set") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select Exercise", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.exercises.take(10).forEach { ex ->
                            FilterChip(
                                selected = exSelection?.id == ex.id,
                                onClick = { exSelection = ex },
                                label = { Text(ex.name, fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = repsInput,
                        onValueChange = { repsInput = it },
                        label = { Text("Repetitions") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("Weight ($unitLabel)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val ex = exSelection
                    val reps = repsInput.toIntOrNull() ?: 0
                    val w = weightInput.toDoubleOrNull() ?: 0.0
                    if (ex != null && reps > 0) {
                        viewModel.addSetToActiveSession(ex, reps, w)
                    }
                    selectedExerciseForSet = null
                    showAddSetDialog = false
                }) { Text("Add Set") }
            },
            dismissButton = {
                TextButton(onClick = {
                    selectedExerciseForSet = null
                    showAddSetDialog = false
                }) { Text("Cancel") }
            }
        )
    }

    // --- ADD CUSTOM EXERCISE DIALOG ---
    if (showAddExerciseDialog) {
        var name by remember { mutableStateOf("") }
        var group by remember { mutableStateOf("Full Body") }
        var equipment by remember { mutableStateOf("Bodyweight") }

        AlertDialog(
            onDismissRequest = { showAddExerciseDialog = false },
            title = { Text("New Custom Exercise") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Exercise Name") }, singleLine = true)
                    OutlinedTextField(value = group, onValueChange = { group = it }, label = { Text("Muscle Group") }, singleLine = true)
                    OutlinedTextField(value = equipment, onValueChange = { equipment = it }, label = { Text("Equipment") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.createCustomExercise(name, group, equipment)
                    showAddExerciseDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddExerciseDialog = false }) { Text("Cancel") }
            }
        )
    }

    // --- ADD ROUTINE DIALOG ---
    if (showAddRoutineDialog) {
        var rName by remember { mutableStateOf("") }
        var rDesc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddRoutineDialog = false },
            title = { Text("Create Workout Routine") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = rName, onValueChange = { rName = it }, label = { Text("Routine Name (e.g. Push Day)") }, singleLine = true)
                    OutlinedTextField(value = rDesc, onValueChange = { rDesc = it }, label = { Text("Description (Optional)") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.createRoutine(rName, rDesc, emptyList())
                    showAddRoutineDialog = false
                }) { Text("Save Routine") }
            },
            dismissButton = {
                TextButton(onClick = { showAddRoutineDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun RestTimerBanner(
    restSecondsFlow: StateFlow<Int>,
    onStop: () -> Unit
) {
    val secondsLeft by restSecondsFlow.collectAsState()
    if (secondsLeft > 0) {
        PaceUpSurface(borderColor = MaterialTheme.colorScheme.primary) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Rest Timer: ${WorkoutCalculator.formatRestSeconds(secondsLeft)}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                TextButton(onClick = onStop) { Text("Skip") }
            }
        }
    }
}
