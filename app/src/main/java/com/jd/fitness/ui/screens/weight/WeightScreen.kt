package com.jd.fitness.ui.screens.weight

import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import com.jd.fitness.data.local.entity.WeightEntity
import com.jd.fitness.data.preferences.UnitSystem
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.components.HolographicButton
import com.jd.fitness.ui.components.HolographicStatBadge
import com.jd.fitness.ui.components.WeightLineChart
import com.jd.fitness.ui.theme.NeonCyan
import com.jd.fitness.ui.theme.NeonElectricBlue
import com.jd.fitness.ui.theme.NeonMagenta
import com.jd.fitness.ui.theme.NeonPurple
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

import com.jd.fitness.ui.components.PaceUpTopBar

@Composable
fun WeightScreen(
    viewModel: WeightViewModel,
    onBack: () -> Unit = {},
    onHome: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val isImperial = state.unitSystem == UnitSystem.IMPERIAL
    val unitLabel = state.unitSystem.weightUnit
    fun convertDisplay(kg: Double): Double = if (isImperial) kg * 2.20462 else kg
    fun formatWeight(kg: Double): String = "${String.format(Locale.US, "%.1f", convertDisplay(kg))} $unitLabel"

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openAddDialog() },
                containerColor = NeonPurple,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = 60.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Log Weight")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                PaceUpTopBar(
                    title = "BODY WEIGHT TRACKER",
                    subtitle = if (isImperial) "Precision pound tracking and body composition trend" else "Precision kilogram tracking and body composition trend",
                    onBack = onBack,
                    onHome = onHome
                )
            }

            // Latest Weight Hero Card
            item {
                val latest = state.latestWeight
                PaceUpSurface(borderColor = NeonPurple.copy(alpha = 0.5f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CURRENT WEIGHT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonPurple,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (latest != null) formatWeight(latest.weightKg) else "-- $unitLabel",
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (latest != null) "Logged on ${latest.date} at ${timeFormat.format(Date(latest.timestamp))}" else "No entries recorded yet",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        HolographicButton(
                            text = "+ Log",
                            onClick = { viewModel.openAddDialog() }
                        )
                    }
                }
            }

            // Averages Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HolographicStatBadge(
                        label = "WEEKLY AVG",
                        value = state.weeklyAverage?.let { formatWeight(it) } ?: "—",
                        accentColor = NeonCyan,
                        modifier = Modifier.weight(1f)
                    )
                    HolographicStatBadge(
                        label = "MONTHLY AVG",
                        value = state.monthlyAverage?.let { formatWeight(it) } ?: "—",
                        accentColor = NeonElectricBlue,
                        modifier = Modifier.weight(1f)
                    )
                    HolographicStatBadge(
                        label = "ALL-TIME AVG",
                        value = state.allTimeAverage?.let { formatWeight(it) } ?: "—",
                        accentColor = NeonPurple,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Interactive Line Chart
            item {
                PaceUpSurface {
                    Text(
                        text = "WEIGHT PROGRESS TREND",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    WeightLineChart(
                        dataPoints = state.chartDataPoints.map { it.first to convertDisplay(it.second) }
                    )
                }
            }

            // Log Entries Header
            item {
                Text(
                    text = "ENTRY HISTORY (${state.allLogs.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
            }

            // List of Weight entries
            items(state.allLogs, key = { it.id }) { entry ->
                PaceUpSurface(contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = formatWeight(entry.weightKg),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = timeFormat.format(Date(entry.timestamp)),
                                    fontSize = 11.sp,
                                    color = NeonCyan
                                )
                            }
                            Text(
                                text = entry.date,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (entry.notes.isNotBlank()) {
                                Text(
                                    text = entry.notes,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row {
                            IconButton(onClick = { viewModel.openEditDialog(entry) }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }

    if (state.showAddDialog) {
        AddEditWeightDialog(
            initialEntry = state.editingWeight,
            unitSystem = state.unitSystem,
            onDismiss = { viewModel.closeDialog() },
            onSave = { displayVal, notes, date -> viewModel.saveWeight(displayVal, notes, date) },
            onDelete = { viewModel.deleteWeight(it) }
        )
    }
}

@Composable
private fun AddEditWeightDialog(
    initialEntry: WeightEntity?,
    unitSystem: UnitSystem,
    onDismiss: () -> Unit,
    onSave: (displayVal: Double, notes: String, date: String) -> Unit,
    onDelete: (WeightEntity) -> Unit
) {
    val isImperial = unitSystem == UnitSystem.IMPERIAL
    val initialDisplay = initialEntry?.weightKg?.let { kg ->
        String.format(Locale.US, "%.1f", if (isImperial) kg * 2.20462 else kg)
    } ?: ""
    var weightText by remember { mutableStateOf(initialDisplay) }
    var notesText by remember { mutableStateOf(initialEntry?.notes ?: "") }
    var dateText by remember { mutableStateOf(initialEntry?.date ?: LocalDate.now().toString()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm && initialEntry != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Delete Weight Entry?", color = MaterialTheme.colorScheme.onSurface) },
            text = { Text("Are you sure you want to delete this weight log of ${String.format(Locale.US, "%.1f", if (isImperial) initialEntry.weightKg * 2.20462 else initialEntry.weightKg)} ${unitSystem.weightUnit} on ${initialEntry.date}?", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = { onDelete(initialEntry); showDeleteConfirm = false }) {
                    Text("Delete", color = NeonMagenta)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = if (initialEntry == null) "Log Body Weight" else "Edit Weight Entry",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Weight (in ${unitSystem.weightUnit})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Notes (e.g. Morning fasted, post-workout)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (initialEntry != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(
                        onClick = { showDeleteConfirm = true },
                        colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = NeonMagenta)
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                        Text("Delete Entry")
                    }
                }
            }
        },
        confirmButton = {
            HolographicButton(
                text = "Save",
                enabled = (weightText.toDoubleOrNull() ?: 0.0) > 0.0,
                onClick = {
                    val kg = weightText.toDoubleOrNull() ?: return@HolographicButton
                    onSave(kg, notesText.trim(), dateText.trim())
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

