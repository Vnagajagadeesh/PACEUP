package com.jd.fitness.ui.screens.fasting

import androidx.compose.material3.MaterialTheme
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jd.fitness.data.local.entity.FastingEntity
import com.jd.fitness.data.local.entity.FastingScheduleEntity
import com.jd.fitness.data.local.entity.FastingState
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.components.HolographicButton
import com.jd.fitness.ui.components.HolographicStatBadge
import com.jd.fitness.ui.components.NeonProgressBar
import com.jd.fitness.ui.components.PaceUpTopBar
import com.jd.fitness.ui.theme.NeonAmber
import com.jd.fitness.ui.theme.NeonCyan
import com.jd.fitness.ui.theme.NeonElectricBlue
import com.jd.fitness.ui.theme.NeonGreen
import com.jd.fitness.ui.theme.NeonMagenta
import com.jd.fitness.ui.theme.NeonPurple
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun FastingScreen(
    viewModel: FastingViewModel,
    onBack: () -> Unit = {},
    onHome: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val activeSession = state.activeSession
    val context = LocalContext.current

    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.US) }
    val dateFormatter = remember { SimpleDateFormat("EEE, d MMM yyyy", Locale.US) }

    var showStartNotesDialog by remember { mutableStateOf(false) }
    var showEndNotesDialog by remember { mutableStateOf(false) }
    var notesInput by remember { mutableStateOf("") }
    var sessionToDelete by remember { mutableStateOf<FastingEntity?>(null) }
    var showSaveScheduleDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.lastDeletedSession) {
        if (state.lastDeletedSession != null) {
            val result = snackbarHostState.showSnackbar(
                message = "Fasting session deleted",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoDeleteSession()
            } else {
                viewModel.clearLastDeleted()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            PaceUpTopBar(
                title = "FASTING TRACKER",
                subtitle = "Metabolic regulation & disciplined schedule tracking",
                onBack = onBack,
                onHome = onHome
            )
        }

        // --- ACTIVE SESSION STATUS BANNER ---
        item {
            val isActive = state.activeSession != null
            PaceUpSurface(borderColor = if (isActive) NeonCyan.copy(alpha = 0.6f) else NeonPurple.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isActive) "FASTING ACTIVE" else "EATING WINDOW / INACTIVE",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) NeonCyan else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isActive) "Session in progress" else "Ready to start a fasting window",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // --- HEALTH & SAFETY NOTICE ---
        item {
            PaceUpSurface(borderColor = NeonAmber.copy(alpha = 0.4f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Health notice",
                        tint = NeonAmber,
                        modifier = Modifier
                            .padding(top = 2.dp, end = 10.dp)
                            .size(20.dp)
                    )
                    Column {
                        Text(
                            text = "HEALTH & SAFETY NOTICE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonAmber
                        )
                        Text(
                            text = "Fasting is entirely optional and not mandatory for fitness or health. Stages shown are approximate educational descriptions, not exact biological milestones. Stop or break your fast at any time if you feel unwell.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // --- HERO ACTIVE FASTING TIMER ---
        item {
            PaceUpSurface(
                borderColor = if (activeSession != null) NeonCyan.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (activeSession != null) {
                                if (activeSession.isOMAD) "ACTIVE OMAD FAST" else "ACTIVE FAST (${activeSession.targetHours}h)"
                            } else {
                                "FASTING READY"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeSession != null) NeonCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        HolographicStatBadge(
                            label = "TARGET",
                            value = "${state.targetHours}h",
                            accentColor = if (state.isOMAD) NeonMagenta else NeonElectricBlue
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Isolated Live Timer (Recomposes only inside this composable)
                    FastingLiveTimerWidget(
                        elapsedSecondsFlow = viewModel.elapsedSeconds,
                        targetHours = state.targetHours
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Start / Planned End Info
                    if (activeSession != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Started", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = timeFormatter.format(Date(activeSession.startTime)),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Planned End", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                val endMillis = activeSession.plannedEndTime ?: (activeSession.startTime + activeSession.targetHours * 3600L * 1000L)
                                Text(
                                    text = timeFormatter.format(Date(endMillis)),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NeonCyan
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Action Controls
                    if (activeSession == null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HolographicButton(
                                text = "Start Fasting",
                                icon = Icons.Default.PlayArrow,
                                modifier = Modifier.weight(1f)
                            ) {
                                notesInput = ""
                                showStartNotesDialog = true
                            }
                            HolographicButton(
                                text = "Custom Times",
                                icon = Icons.Default.Schedule,
                                gradient = listOf(NeonPurple, NeonElectricBlue),
                                modifier = Modifier.weight(1f)
                            ) {
                                viewModel.setShowCustomTimeDialog(true)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HolographicButton(
                                text = "Complete Fast",
                                icon = Icons.Default.Check,
                                gradient = listOf(NeonGreen, NeonCyan),
                                modifier = Modifier.weight(1f)
                            ) {
                                notesInput = activeSession.notes
                                showEndNotesDialog = true
                            }
                            HolographicButton(
                                text = "Cancel",
                                icon = Icons.Default.Close,
                                gradient = listOf(Color(0xFF882233), Color(0xFF441122)),
                                modifier = Modifier.weight(1f)
                            ) {
                                viewModel.cancelFast()
                            }
                        }
                    }
                }
            }
        }

        // --- FASTING SCHEDULE SELECTOR & SAVED SCHEDULES ---
        item {
            Text(
                text = "FASTING SCHEDULES",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Preset options
                val presets = listOf(
                    Triple("12:12 Circadian", 12, false),
                    Triple("14:10 Gentle", 14, false),
                    Triple("16:8 Standard", 16, false),
                    Triple("18:6 Deep", 18, false),
                    Triple("23:1 OMAD", 23, true)
                )

                items(presets) { (title, hours, omad) ->
                    val isSelected = state.targetHours == hours && state.isOMAD == omad
                    PaceUpSurface(
                        modifier = Modifier.width(135.dp),
                        borderColor = if (isSelected) NeonCyan else MaterialTheme.colorScheme.outline,
                        borderWidth = if (isSelected) 1.5.dp else 1.dp,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                        onClick = { viewModel.setSchedule(hours, omad) }
                    ) {
                        Text(
                            text = title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) NeonCyan else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${hours}h Fast / ${24 - hours}h Eat",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Custom saved schedules
                items(state.savedSchedules) { schedule ->
                    val isSelected = state.targetHours == schedule.fastingHours
                    PaceUpSurface(
                        modifier = Modifier.width(140.dp),
                        borderColor = if (isSelected) NeonPurple else MaterialTheme.colorScheme.outline,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                        onClick = { viewModel.setSchedule(schedule.fastingHours, schedule.fastingHours >= 23) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = schedule.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) NeonPurple else MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = { viewModel.deleteSchedule(schedule) },
                                modifier = Modifier.size(18.dp)
                            ) {
                                Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                            }
                        }
                        Text(
                            text = "${schedule.fastingHours}:${schedule.eatingHours}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Add custom schedule card
                item {
                    PaceUpSurface(
                        modifier = Modifier.width(120.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                        onClick = { showSaveScheduleDialog = true }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Add, "Add schedule", tint = NeonCyan, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Save Schedule", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        // --- EDUCATIONAL FASTING TIMELINE ---
        item {
            Text(
                text = "APPROXIMATE METABOLIC STAGES (EDUCATIONAL)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            EducationalStagesList(elapsedSecondsFlow = viewModel.elapsedSeconds)
        }

        // --- HISTORY & SUMMARIES ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FASTING HISTORY",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { viewModel.setShowManualEntryDialog(true) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Log Past", fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    HolographicStatBadge(label = "7-DAY", value = "${String.format(Locale.US, "%.1f", state.weeklyTotalHours)}h", accentColor = NeonCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    HolographicStatBadge(label = "30-DAY", value = "${String.format(Locale.US, "%.1f", state.monthlyTotalHours)}h", accentColor = NeonPurple)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search notes or date...", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filters = listOf("ALL" to "All", "COMPLETED" to "Completed", "CANCELLED" to "Cancelled", "MANUAL" to "Manual")
                items(filters) { (key, label) ->
                    FilterChip(
                        selected = state.historyFilter == key,
                        onClick = { viewModel.setHistoryFilter(key) },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }
        }

        val filteredHistory = state.pastSessions.filter { s ->
            val matchesFilter = when (state.historyFilter) {
                "COMPLETED" -> s.state == FastingState.COMPLETED
                "CANCELLED" -> s.state == FastingState.CANCELLED
                "MANUAL" -> s.isManualEntry
                else -> true
            }
            val q = state.searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                s.notes.contains(q, ignoreCase = true) ||
                FastingCalculator.formatInZone(s.startTime, s.timeZoneId, state.use24HourTime).contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }

        if (filteredHistory.isEmpty()) {
            item {
                PaceUpSurface {
                    Text(
                        text = if (state.pastSessions.isEmpty()) "No completed fasting sessions recorded yet." else "No matching fasting sessions.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filteredHistory.take(30), key = { it.id }) { session ->
                val durationMillis = if (session.endTime != null && session.endTime > session.startTime) {
                    FastingCalculator.calculateDurationMillis(session.startTime, session.endTime)
                } else {
                    0L
                }

                PaceUpSurface {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = FastingCalculator.formatInZone(session.startTime, session.timeZoneId, state.use24HourTime),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (session.isManualEntry) "MANUAL" else "TIMED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (session.isManualEntry) NeonPurple else NeonCyan,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background((if (session.isManualEntry) NeonPurple else NeonCyan).copy(alpha = 0.14f))
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "End: ${if (session.endTime != null) FastingCalculator.formatInZone(session.endTime, session.timeZoneId, state.use24HourTime) else "Stopped"} • ${session.timeZoneId}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HolographicStatBadge(
                                label = if (session.state == FastingState.COMPLETED) "DONE" else "STOPPED",
                                value = FastingCalculator.formatDurationSummary(durationMillis),
                                accentColor = if (session.state == FastingState.COMPLETED) NeonGreen else NeonAmber
                            )
                            IconButton(onClick = { viewModel.setEditingSession(session) }) {
                                Icon(Icons.Default.Edit, "Edit", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { sessionToDelete = session }) {
                                Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    if (session.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Notes: ${session.notes}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
    )
    }

    // --- START FAST NOTES DIALOG ---
    if (showStartNotesDialog) {
        AlertDialog(
            onDismissRequest = { showStartNotesDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Start Fasting Session", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column {
                    Text("Target: ${state.targetHours} Hours", color = NeonCyan, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Optional Notes") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonElectricBlue,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showStartNotesDialog = false
                    viewModel.startFast(notesInput)
                }) {
                    Text("Start", color = NeonCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartNotesDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // --- COMPLETE FAST NOTES DIALOG ---
    if (showEndNotesDialog) {
        AlertDialog(
            onDismissRequest = { showEndNotesDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Complete Fasting Session", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column {
                    Text("Great job on your discipline!", color = NeonGreen, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Session Notes / Reflections") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonElectricBlue,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showEndNotesDialog = false
                    viewModel.endFast(notesInput)
                }) {
                    Text("Save & Complete", color = NeonGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndNotesDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // --- DELETE CONFIRMATION DIALOG ---
    sessionToDelete?.let { session ->
        AlertDialog(
            onDismissRequest = { sessionToDelete = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Delete Fasting Entry", color = MaterialTheme.colorScheme.onSurface) },
            text = { Text("Are you sure you want to delete this recorded fasting session? This cannot be undone.", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePastSession(session)
                    sessionToDelete = null
                }) {
                    Text("Delete", color = Color(0xFFFF5555))
                }
            },
            dismissButton = {
                TextButton(onClick = { sessionToDelete = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // --- SAVE CUSTOM SCHEDULE DIALOG ---
    if (showSaveScheduleDialog) {
        var schedName by remember { mutableStateOf("") }
        var schedFastHours by remember { mutableStateOf("16") }
        var schedEatHours by remember { mutableStateOf("8") }

        AlertDialog(
            onDismissRequest = { showSaveScheduleDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Save Custom Schedule", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = schedName,
                        onValueChange = { schedName = it },
                        label = { Text("Schedule Name (e.g., Weekend Fast)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    OutlinedTextField(
                        value = schedFastHours,
                        onValueChange = { schedFastHours = it },
                        label = { Text("Fasting Hours") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    OutlinedTextField(
                        value = schedEatHours,
                        onValueChange = { schedEatHours = it },
                        label = { Text("Eating Window Hours") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val f = schedFastHours.toIntOrNull() ?: 16
                    val e = schedEatHours.toIntOrNull() ?: (24 - f).coerceAtLeast(0)
                    if (schedName.isNotBlank()) {
                        viewModel.saveSchedule(schedName, f, e, "20:00")
                    }
                    showSaveScheduleDialog = false
                }) {
                    Text("Save", color = NeonCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveScheduleDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // --- EDIT PAST SESSION DIALOG ---
    state.editingSession?.let { session ->
        var editStartMillis by remember(session.id) { mutableStateOf(session.startTime) }
        var editEndMillis by remember(session.id) { mutableStateOf(session.endTime ?: (session.startTime + session.targetHours * 3600000L)) }
        var editNotes by remember(session.id) { mutableStateOf(session.notes) }
        var editTargetHours by remember(session.id) { mutableStateOf(session.targetHours.toString()) }

        AlertDialog(
            onDismissRequest = {
                viewModel.clearValidationError()
                viewModel.setEditingSession(null)
            },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Edit Fasting Session", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaceUpSurface(onClick = {
                        val c = Calendar.getInstance().apply { timeInMillis = editStartMillis }
                        DatePickerDialog(context, { _, y, m, d ->
                            TimePickerDialog(context, { _, hh, mm ->
                                c.set(y, m, d, hh, mm, 0)
                                editStartMillis = c.timeInMillis
                                viewModel.clearValidationError()
                            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), state.use24HourTime).show()
                        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
                    }) {
                        Text("Start: ${dateFormatter.format(Date(editStartMillis))} ${timeFormatter.format(Date(editStartMillis))}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    PaceUpSurface(onClick = {
                        val c = Calendar.getInstance().apply { timeInMillis = editEndMillis }
                        DatePickerDialog(context, { _, y, m, d ->
                            TimePickerDialog(context, { _, hh, mm ->
                                c.set(y, m, d, hh, mm, 0)
                                editEndMillis = c.timeInMillis
                                viewModel.clearValidationError()
                            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), state.use24HourTime).show()
                        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
                    }) {
                        Text("End: ${dateFormatter.format(Date(editEndMillis))} ${timeFormatter.format(Date(editEndMillis))}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    OutlinedTextField(
                        value = editTargetHours,
                        onValueChange = { editTargetHours = it },
                        label = { Text("Planned Target Hours") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editNotes,
                        onValueChange = { editNotes = it },
                        label = { Text("Session Notes") }
                    )
                    state.validationError?.let { err ->
                        Text(err, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val updatedHours = editTargetHours.toIntOrNull() ?: session.targetHours
                    viewModel.updatePastSession(
                        session.copy(
                            startTime = editStartMillis,
                            endTime = editEndMillis,
                            targetHours = updatedHours,
                            notes = editNotes
                        )
                    )
                }) {
                    Text("Save Changes", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.clearValidationError()
                    viewModel.setEditingSession(null)
                }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // --- LOG MANUAL PAST FAST DIALOG ---
    if (state.showManualEntryDialog) {
        var manualEndMillis by remember { mutableStateOf(System.currentTimeMillis()) }
        var manualStartMillis by remember { mutableStateOf(System.currentTimeMillis() - 16 * 3600000L) }
        var manualNotes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { viewModel.setShowManualEntryDialog(false) },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Log Past Fasting Session", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter a completed fast from earlier. Marked as Manual Entry.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    PaceUpSurface(onClick = {
                        val c = Calendar.getInstance().apply { timeInMillis = manualStartMillis }
                        DatePickerDialog(context, { _, y, m, d ->
                            TimePickerDialog(context, { _, hh, mm ->
                                c.set(y, m, d, hh, mm, 0)
                                manualStartMillis = c.timeInMillis
                                viewModel.clearValidationError()
                            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), state.use24HourTime).show()
                        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
                    }) {
                        Text("Start: ${dateFormatter.format(Date(manualStartMillis))} ${timeFormatter.format(Date(manualStartMillis))}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    PaceUpSurface(onClick = {
                        val c = Calendar.getInstance().apply { timeInMillis = manualEndMillis }
                        DatePickerDialog(context, { _, y, m, d ->
                            TimePickerDialog(context, { _, hh, mm ->
                                c.set(y, m, d, hh, mm, 0)
                                manualEndMillis = c.timeInMillis
                                viewModel.clearValidationError()
                            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), state.use24HourTime).show()
                        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
                    }) {
                        Text("End: ${dateFormatter.format(Date(manualEndMillis))} ${timeFormatter.format(Date(manualEndMillis))}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    OutlinedTextField(
                        value = manualNotes,
                        onValueChange = { manualNotes = it },
                        label = { Text("Optional Notes") }
                    )
                    state.validationError?.let { err ->
                        Text(err, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.addManualSession(manualStartMillis, manualEndMillis, manualNotes)
                }) {
                    Text("Save Session", color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setShowManualEntryDialog(false) }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // --- CUSTOM DATE/TIME PICKER DIALOG ---
    if (state.showCustomTimeDialog) {
        var startMillis by remember { mutableStateOf(System.currentTimeMillis()) }
        var endMillis by remember { mutableStateOf(System.currentTimeMillis() + state.targetHours * 3600000L) }

        AlertDialog(
            onDismissRequest = { viewModel.setShowCustomTimeDialog(false) },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Configure Custom Times", color = MaterialTheme.colorScheme.onSurface) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select independent starting and ending timestamps for your fast.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)

                    // Start time picker trigger
                    PaceUpSurface(
                        onClick = {
                            val c = Calendar.getInstance().apply { timeInMillis = startMillis }
                            DatePickerDialog(context, { _, year, month, day ->
                                TimePickerDialog(context, { _, hour, min ->
                                    val picked = Calendar.getInstance().apply {
                                        set(year, month, day, hour, min, 0)
                                    }
                                    startMillis = picked.timeInMillis
                                }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false).show()
                            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
                        }
                    ) {
                        Text("Start Date & Time:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(SimpleDateFormat("MMM d, yyyy  hh:mm a", Locale.US).format(Date(startMillis)), fontSize = 13.sp, color = NeonCyan)
                    }

                    // End time picker trigger
                    PaceUpSurface(
                        onClick = {
                            val c = Calendar.getInstance().apply { timeInMillis = endMillis }
                            DatePickerDialog(context, { _, year, month, day ->
                                TimePickerDialog(context, { _, hour, min ->
                                    val picked = Calendar.getInstance().apply {
                                        set(year, month, day, hour, min, 0)
                                    }
                                    endMillis = picked.timeInMillis
                                }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false).show()
                            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
                        }
                    ) {
                        Text("Planned End Date & Time:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(SimpleDateFormat("MMM d, yyyy  hh:mm a", Locale.US).format(Date(endMillis)), fontSize = 13.sp, color = NeonElectricBlue)
                    }

                    val dur = ((endMillis - startMillis) / 3600000.0).toInt().coerceAtLeast(1)
                    Text("Calculated Duration: $dur Hours", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setCustomTimes(startMillis, endMillis)
                    viewModel.setShowCustomTimeDialog(false)
                }) {
                    Text("Apply Times", color = NeonCyan)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setShowCustomTimeDialog(false) }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

/**
 * Isolated Live Timer Widget: Recomposes on every second tick without
 * triggering recomposition of the outer LazyColumn or parent screen.
 */
@Composable
fun FastingLiveTimerWidget(
    elapsedSecondsFlow: StateFlow<Long>,
    targetHours: Int
) {
    val elapsedSeconds by elapsedSecondsFlow.collectAsState()

    val elapsedHours = elapsedSeconds / 3600
    val elapsedMinutes = (elapsedSeconds % 3600) / 60
    val elapsedSec = elapsedSeconds % 60
    val timerString = String.format(Locale.US, "%02d:%02d:%02d", elapsedHours, elapsedMinutes, elapsedSec)

    val targetSeconds = targetHours * 3600L
    val remainingSeconds = (targetSeconds - elapsedSeconds).coerceAtLeast(0)
    val remainingHours = remainingSeconds / 3600
    val remainingMinutes = (remainingSeconds % 3600) / 60

    val progress = (elapsedSeconds.toFloat() / targetSeconds.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progress, animationSpec = tween(500), label = "progress")

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(190.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                progress = { 1f },
                modifier = Modifier.size(190.dp),
                color = Color(0x2216203B),
                strokeWidth = 10.dp,
            )
            CircularProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.size(190.dp),
                color = if (progress >= 1f) NeonGreen else NeonCyan,
                strokeWidth = 10.dp,
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = timerString,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "${(progress * 100).toInt()}% COMPLETED",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (progress >= 1f) NeonGreen else NeonCyan
                )
                Text(
                    text = "${remainingHours}h ${remainingMinutes}m remaining",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Educational fasting stages timeline.
 */
@Composable
fun EducationalStagesList(
    elapsedSecondsFlow: StateFlow<Long>
) {
    val elapsedSeconds by elapsedSecondsFlow.collectAsState()
    val elapsedHours = elapsedSeconds / 3600.0

    val stages = listOf(
        FastingStageInfo(1, "0–4h", "Early Post-Meal Period", "Digestion and nutrient absorption occurring; blood glucose and insulin levels gradually stabilize.", elapsedHours in 0.0..<4.0, elapsedHours >= 4.0),
        FastingStageInfo(2, "4–8h", "Post-Absorptive Period", "Digestive activity completes; glycogen stored in liver is drawn upon for basal energy.", elapsedHours in 4.0..<8.0, elapsedHours >= 8.0),
        FastingStageInfo(3, "8–12h", "Nutrient Transition", "Glycogen depletion continues; baseline insulin levels allow gradual shift in energy pathways.", elapsedHours in 8.0..<12.0, elapsedHours >= 12.0),
        FastingStageInfo(4, "12–16h", "Increasing Stored Energy Use", "Gradual shift towards fatty acid mobilization as an ongoing energy substrate.", elapsedHours in 12.0..<16.0, elapsedHours >= 16.0),
        FastingStageInfo(5, "16–24h", "Further Metabolic Adaptation", "Extended transition with continued baseline insulin and cellular maintenance signaling.", elapsedHours >= 16.0, elapsedHours >= 24.0)
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        stages.forEach { stage ->
            val borderColor = when {
                stage.isCurrent -> NeonCyan
                stage.isCompleted -> NeonGreen.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.outline
            }

            PaceUpSurface(
                borderColor = borderColor,
                borderWidth = if (stage.isCurrent) 1.5.dp else 1.dp,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    stage.isCompleted -> Color(0x3300F59B)
                                    stage.isCurrent -> Color(0x3300E5FF)
                                    else -> Color(0x2216203B)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${stage.stageNumber}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                stage.isCompleted -> NeonGreen
                                stage.isCurrent -> NeonCyan
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${stage.rangeText}: ${stage.title}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (stage.isCurrent) NeonCyan else MaterialTheme.colorScheme.onSurface
                            )
                            if (stage.isCurrent) {
                                Text(
                                    text = "ACTIVE STAGE",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = NeonCyan
                                )
                            }
                        }
                        Text(
                            text = stage.description,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }
}
