package com.jd.fitness.ui.screens.goals

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.jd.fitness.data.intelligence.PaceUpExperienceLevel
import com.jd.fitness.data.intelligence.PaceUpLifestyleIntelligence
import com.jd.fitness.data.intelligence.PaceUpUserContext
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.components.PaceUpProgressRing
import com.jd.fitness.ui.components.HolographicButton
import com.jd.fitness.ui.components.NeonProgressBar
import com.jd.fitness.ui.components.PaceUpTopBar
import com.jd.fitness.ui.theme.NeonGreen

@Composable
fun GoalsScreen(
    viewModel: GoalViewModel,
    onBack: () -> Unit = {},
    onHome: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val shownList = if (state.showArchived) state.archivedGoals else state.activeGoals

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            PaceUpTopBar(
                title = "LONG-TERM GOALS",
                subtitle = "Milestones, deadlines & persistent progress",
                onBack = onBack,
                onHome = onHome
            )
        }

        item {
            val suggestion = PaceUpLifestyleIntelligence.suggestNextGoal(
                PaceUpUserContext(0, 10000, 0, 2000, 0f, 0, 2500, 0, 0, 0),
                PaceUpExperienceLevel.BEGINNER
            )
            PaceUpSurface {
                Text("Suggested Goal: ${suggestion.title}", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text("${suggestion.targetValue} ${suggestion.unit} • ${suggestion.reason}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val preview = PaceUpLifestyleIntelligence.evaluateGoalProgress(0, suggestion.targetValue)
                Text("Status: ${preview.statusLabel} • Milestone: ${preview.milestoneReached}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        }

        item {
            val all = state.activeGoals + state.archivedGoals
            val total = all.size
            val done = state.archivedGoals.size
            val ratio = if (total > 0) done.toFloat() / total.toFloat() else 0f
            PaceUpSurface {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PaceUpProgressRing(
                        progress = ratio,
                        label = "Goals Completed",
                        valueText = "$done/$total"
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !state.showArchived,
                    onClick = { viewModel.toggleShowArchived(false) },
                    label = { Text("Active (${state.activeGoals.size})") }
                )
                FilterChip(
                    selected = state.showArchived,
                    onClick = { viewModel.toggleShowArchived(true) },
                    label = { Text("Archived (${state.archivedGoals.size})") }
                )
                Spacer(modifier = Modifier.weight(1f))
                HolographicButton(text = "+ Goal", onClick = { viewModel.openGoalDialog() })
            }
        }

        if (shownList.isEmpty()) {
            item {
                PaceUpSurface {
                    Text(
                        if (state.showArchived) "No archived goals." else "No active long-term goals yet. Tap + Goal to create one.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(shownList, key = { it.id }) { goal ->
                val frac = GoalCalculator.calculateProgressFraction(goal)
                val milestonesDone = GoalCalculator.calculateMilestonesReached(goal)
                PaceUpSurface {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${goal.category.uppercase()}${if (goal.targetDate.isNotBlank()) " • Due ${goal.targetDate}" else ""}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (goal.isCompleted) NeonGreen else MaterialTheme.colorScheme.primary
                            )
                            Text(goal.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            if (goal.description.isNotBlank()) {
                                Text(goal.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Row {
                            IconButton(onClick = { viewModel.openGoalDialog(goal) }) {
                                Icon(Icons.Default.Edit, "Edit goal")
                            }
                            IconButton(onClick = { viewModel.setArchived(goal.id, !goal.isArchived) }) {
                                Icon(if (goal.isArchived) Icons.Default.Unarchive else Icons.Default.Archive, "Archive toggle")
                            }
                            IconButton(onClick = { viewModel.deleteGoal(goal.id) }) {
                                Icon(Icons.Default.Delete, "Delete goal")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    NeonProgressBar(
                        progress = frac,
                        activeColor = if (goal.isCompleted) NeonGreen else null
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${goal.currentValue} / ${goal.targetValue} ${goal.unitLabel} • Milestones $milestonesDone/${goal.milestonesCount}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!goal.isArchived) {
                            OutlinedButton(onClick = { viewModel.incrementProgress(goal, 1) }) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.padding(end = 2.dp))
                                Text("+1")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    if (state.showGoalDialog) {
        val editing = state.editingGoal
        var title by remember(editing) { mutableStateOf(editing?.title ?: "") }
        var desc by remember(editing) { mutableStateOf(editing?.description ?: "") }
        var cat by remember(editing) { mutableStateOf(editing?.category ?: "Wellness") }
        var target by remember(editing) { mutableStateOf(editing?.targetValue?.toString() ?: "30") }
        var unit by remember(editing) { mutableStateOf(editing?.unitLabel ?: "sessions") }
        var milestones by remember(editing) { mutableStateOf(editing?.milestonesCount?.toString() ?: "4") }
        var targetDate by remember(editing) { mutableStateOf(editing?.targetDate ?: "") }

        AlertDialog(
            onDismissRequest = { viewModel.closeGoalDialog() },
            title = { Text(if (editing == null) "New Long-Term Goal" else "Edit Goal (Progress Preserved)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Goal Title") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description (Optional)") })
                    OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("Category") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Target") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = milestones, onValueChange = { milestones = it }, label = { Text("Milestones") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = targetDate, onValueChange = { targetDate = it }, label = { Text("Target YYYY-MM-DD") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveGoal(
                        title = title,
                        description = desc,
                        category = cat,
                        targetValue = target.toIntOrNull() ?: 1,
                        unitLabel = unit,
                        milestonesCount = milestones.toIntOrNull() ?: 4,
                        targetDate = targetDate
                    )
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.closeGoalDialog() }) { Text("Cancel") }
            }
        )
    }
}
