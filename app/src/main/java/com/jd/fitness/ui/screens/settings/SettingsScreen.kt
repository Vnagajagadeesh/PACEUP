package com.jd.fitness.ui.screens.settings

import androidx.compose.material3.MaterialTheme
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import com.jd.fitness.ui.components.PaceUpThemePalette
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jd.fitness.data.sync.SyncResult
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.components.HolographicButton
import com.jd.fitness.ui.components.PaceUpLogoMark
import com.jd.fitness.ui.theme.NeonAmber
import com.jd.fitness.ui.theme.NeonCyan
import com.jd.fitness.ui.theme.NeonElectricBlue
import com.jd.fitness.ui.theme.NeonGreen
import com.jd.fitness.ui.theme.NeonMagenta
import com.jd.fitness.ui.theme.NeonPurple
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import com.jd.fitness.data.preferences.AccentColor
import com.jd.fitness.data.preferences.ThemeMode
import com.jd.fitness.data.preferences.UnitSystem
import com.jd.fitness.ui.components.PaceUpTopBar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit = {},
    onHome: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var userNameInput by remember(state.preferences.userName) { mutableStateOf(state.preferences.userName) }
    var startDateInput by remember(state.challengeConfig.startDate) { mutableStateOf(state.challengeConfig.startDate) }
    var endDateInput by remember(state.challengeConfig.endDate) { mutableStateOf(state.challengeConfig.endDate) }
    var stepGoalInput by remember(state.preferences.stepGoal) { mutableStateOf(state.preferences.stepGoal.toString()) }

    var supabaseUrlInput by remember(state.preferences.supabaseUrl) { mutableStateOf(state.preferences.supabaseUrl) }
    var supabaseAnonKeyInput by remember(state.preferences.supabaseAnonKey) { mutableStateOf(state.preferences.supabaseAnonKey) }
    var supabaseEmailInput by remember { mutableStateOf("") }
    var supabasePasswordInput by remember { mutableStateOf("") }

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
                title = "SETTINGS & PRIVACY",
                subtitle = "PACEUP v3.0.0  •  Your pace. Your progress.",
                onBack = onBack,
                onHome = onHome
            )
        }

        // Status Banner
        if (state.statusMessage != null) {
            item {
                PaceUpSurface(
                    borderColor = NeonCyan,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = state.statusMessage!!, fontSize = 12.sp, color = NeonCyan)
                        TextButton(onClick = { viewModel.clearStatusMessage() }) {
                            Text("OK", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // --- BRANDING & PROFILE ---
        item {
            PaceUpSurface {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PaceUpLogoMark(size = 50.dp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PROFILE & IDENTITY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan
                        )
                        OutlinedTextField(
                            value = userNameInput,
                            onValueChange = {
                                userNameInput = it
                                viewModel.updateUserName(it.trim())
                            },
                            label = { Text("Display Name / Initials") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonElectricBlue,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // --- 90-DAY CHALLENGE CONFIGURATION ---
        item {
            PaceUpSurface {
                Text(
                    text = "90-DAY CHALLENGE DATES",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Adjust start and target dates without destroying historical daily logs.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = startDateInput,
                        onValueChange = { startDateInput = it },
                        label = { Text("Start Date") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonElectricBlue,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endDateInput,
                        onValueChange = { endDateInput = it },
                        label = { Text("End Date") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonElectricBlue,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                HolographicButton(
                    text = "Update Challenge Dates",
                    onClick = { viewModel.updateChallengeDates(startDateInput.trim(), endDateInput.trim()) }
                )
            }
        }

        // --- STEP GOAL ---
        item {
            PaceUpSurface {
                Text(
                    text = "DAILY STEP GOAL",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Health Connect sensor tracking target",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = stepGoalInput,
                    onValueChange = {
                        stepGoalInput = it
                        val g = it.toIntOrNull()
                        if (g != null && g > 0) viewModel.updateStepGoal(g)
                    },
                    label = { Text("Target Steps (Default: 10000)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // --- NOTIFICATIONS & ALARMS ---
        item {
            val isNotifEnabled = state.preferences.isNotificationsEnabled
            PaceUpSurface {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = NeonAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "DAILY DISCIPLINE REMINDERS", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = "Scheduled local reminders for habits", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Switch(
                        checked = isNotifEnabled,
                        onCheckedChange = { viewModel.toggleNotifications(it, context) },
                        colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan)
                    )
                }

                if (isNotifEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ReminderRow("Morning Skincare", state.preferences.morningSkincareReminder) {
                        viewModel.updateReminderTime("morning_skincare", it, context)
                    }
                    ReminderRow("Night Skincare", state.preferences.nightSkincareReminder) {
                        viewModel.updateReminderTime("night_skincare", it, context)
                    }
                    ReminderRow("Study (1 Hour)", state.preferences.studyReminder) {
                        viewModel.updateReminderTime("study", it, context)
                    }
                    ReminderRow("Home Workout", state.preferences.workoutReminder) {
                        viewModel.updateReminderTime("workout", it, context)
                    }
                    ReminderRow("Daily Habit Review", state.preferences.dailyReviewReminder) {
                        viewModel.updateReminderTime("daily_review", it, context)
                    }
                    ReminderRow("Morning Weigh-in", state.preferences.weightReminder) {
                        viewModel.updateReminderTime("weight", it, context)
                    }
                    ReminderRow("Step Goal Check", state.preferences.stepGoalReminder) {
                        viewModel.updateReminderTime("step_goal", it, context)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "NOTIFICATION INTELLIGENCE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                    Spacer(modifier = Modifier.height(4.dp))

                    ReminderRow("Morning Motivation (${if (state.preferences.isMorningMotivationEnabled) "On" else "Off"})", state.preferences.morningMotivationTime) {
                        viewModel.updateReminderTime("morning_motivation", it, context)
                    }
                    ReminderRow("Evening Motivation (${if (state.preferences.isEveningMotivationEnabled) "On" else "Off"})", state.preferences.eveningMotivationTime) {
                        viewModel.updateReminderTime("evening_motivation", it, context)
                    }
                    ReminderRow("Journal Reflection", state.preferences.journalReminderTime) {
                        viewModel.updateReminderTime("journal_reminder", it, context)
                    }
                    ReminderRow("Recovery Check-in", state.preferences.recoveryReminderTime) {
                        viewModel.updateReminderTime("recovery_reminder", it, context)
                    }
                    ReminderRow("Quiet Hours Start", state.preferences.quietHoursStart) {
                        viewModel.updateReminderTime("quiet_start", it, context)
                    }
                    ReminderRow("Quiet Hours End", state.preferences.quietHoursEnd) {
                        viewModel.updateReminderTime("quiet_end", it, context)
                    }
                }
            }
        }

        // --- SUPABASE CLOUD SYNC ---
        item {
            PaceUpSurface {
                Text(
                    text = "SUPABASE CLOUD SYNC",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Project: Fitness-season-1 • Table: season10_progress",
                    fontSize = 11.sp,
                    color = NeonCyan
                )
                Text(
                    text = "Zero service-role keys exposed. Connects securely via Supabase Anon REST API.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = supabaseUrlInput,
                    onValueChange = { supabaseUrlInput = it },
                    label = { Text("Supabase URL (https://xxxx.supabase.co)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonElectricBlue,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = supabaseAnonKeyInput,
                    onValueChange = { supabaseAnonKeyInput = it },
                    label = { Text("Supabase Public Anon Key") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonElectricBlue,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                HolographicButton(
                    text = "Save Cloud Credentials",
                    onClick = { viewModel.saveSupabaseConfig(supabaseUrlInput.trim(), supabaseAnonKeyInput.trim()) }
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = supabaseEmailInput,
                    onValueChange = { supabaseEmailInput = it },
                    label = { Text("Supabase Account Email") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonElectricBlue,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = supabasePasswordInput,
                    onValueChange = { supabasePasswordInput = it },
                    label = { Text("Supabase Account Password") },
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonElectricBlue,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HolographicButton(
                        text = "Sign In",
                        onClick = { viewModel.signInToSupabase(supabaseEmailInput, supabasePasswordInput) },
                        modifier = Modifier.weight(1f)
                    )
                    HolographicButton(
                        text = "Sign Up",
                        onClick = { viewModel.signUpToSupabase(supabaseEmailInput, supabasePasswordInput) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (state.preferences.supabaseAuthUserId.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Authenticated UID: ${state.preferences.supabaseAuthUserId}",
                        fontSize = 11.sp,
                        color = NeonElectricBlue
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HolographicButton(
                        text = "Cloud Backup",
                        icon = Icons.Default.CloudUpload,
                        onClick = { viewModel.syncBackupToCloud() },
                        modifier = Modifier.weight(1f)
                    )
                    HolographicButton(
                        text = "Cloud Restore",
                        icon = Icons.Default.CloudDownload,
                        onClick = { viewModel.syncRestoreFromCloud() },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (state.preferences.lastSyncTimestamp > 0) {
                    val dateStr = SimpleDateFormat("d MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(state.preferences.lastSyncTimestamp))
                    Text(
                        text = "Last synced: $dateStr",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        // --- BACKUP & LEGACY RESTORE ---
        item {
            PaceUpSurface {
                Text(
                    text = "DATA BACKUP & LEGACY IMPORT",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Export complete JSON backup or import legacy season10-data-v1 from your phone.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HolographicButton(
                        text = "Export Backup",
                        icon = Icons.Default.FileDownload,
                        onClick = { viewModel.exportBackup() },
                        modifier = Modifier.weight(1f)
                    )
                    HolographicButton(
                        text = "Import Backup",
                        icon = Icons.Default.FileUpload,
                        onClick = { viewModel.openImportDialog() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // --- DANGER ZONE: DATA RESET ---
        item {
            PaceUpSurface(borderColor = NeonMagenta.copy(alpha = 0.5f)) {
                Text(
                    text = "DANGER ZONE",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonMagenta
                )
                Text(
                    text = "Reset all stored habit check-ins, weight entries, and fasting sessions. Default habit definitions and challenge settings are preserved.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                TextButton(
                    onClick = { viewModel.promptResetData() },
                    colors = ButtonDefaults.textButtonColors(contentColor = NeonMagenta)
                ) {
                    Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset All Historical Data")
                }
            }
        }

        // --- ABOUT CARD ---
        item {
            PaceUpSurface {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = NeonCyan)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = "90-Day Discipline Challenge", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = "Version 1.0.0 (Release-Ready Native Architecture)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "Target Device: POCO X7 Pro (HyperOS / Android 14+)", fontSize = 11.sp, color = NeonCyan)
                    }
                }
            }
        }

        // --- APPEARANCE & THEME ---
        item {
            PaceUpSurface {
                Text(
                    text = "APPEARANCE & THEME",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Theme Mode", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemeMode.entries.filter { it.isSelectable }.forEach { mode ->
                        FilterChip(
                            selected = state.preferences.themeMode == mode,
                            onClick = { viewModel.updateThemeMode(mode) },
                            label = { Text(mode.label, fontSize = 12.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Accent Color", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AccentColor.entries.forEach { accent ->
                        FilterChip(
                            selected = state.preferences.accentColor == accent,
                            onClick = { viewModel.updateAccentColor(accent) },
                            label = { Text(accent.label, fontSize = 12.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Units & Time Format", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UnitSystem.entries.forEach { unit ->
                        FilterChip(
                            selected = state.preferences.unitSystem == unit,
                            onClick = { viewModel.updateUnitSystem(unit) },
                            label = { Text(unit.label, fontSize = 12.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Use 24-Hour Time", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    Switch(
                        checked = state.preferences.use24HourTime,
                        onCheckedChange = { viewModel.setUse24HourTime(it) }
                    )
                }
            }
        }

        // --- OPTIONAL MODULES & PRIVACY ---
        item {
            PaceUpSurface {
                Text(
                    text = "MODULES & PRIVACY",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text("Fasting Tracker", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text("Optional fasting window & history tracking", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = state.preferences.isFastingEnabled,
                        onCheckedChange = { viewModel.setFastingEnabled(it) }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text("Adaptive Local Coach", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text("On-device deterministic guidance from your logs", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = state.preferences.isAiCoachEnabled,
                        onCheckedChange = { viewModel.setAiCoachEnabled(it) }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Theme Palette", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PaceUpThemePalette.entries) { palette ->
                            FilterChip(
                                selected = state.preferences.themePalette.equals(palette.name, ignoreCase = true),
                                onClick = { viewModel.updateThemePalette(palette.name) },
                                label = { Text(palette.displayName, fontSize = 11.sp) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Coaching Style", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("BALANCED" to "Balanced", "ENCOURAGING" to "Encouraging", "DIRECT" to "Direct").forEach { (key, label) ->
                            FilterChip(
                                selected = state.preferences.coachingStyle.equals(key, ignoreCase = true),
                                onClick = { viewModel.updateCoachingStyle(key) },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text("Include Journal in Cloud Backup", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text("Private by default; disabled unless opted in", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = state.preferences.isJournalCloudSyncEnabled,
                        onCheckedChange = { viewModel.setJournalCloudSyncEnabled(it) }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // Export Dialog
    if (state.showExportDialog && state.exportedJson != null) {
        AlertDialog(
            onDismissRequest = { viewModel.closeExportDialog() },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Export Complete Backup", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Your complete PACEUP backup JSON is generated. You can copy it to your clipboard.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.exportedJson!!,
                        onValueChange = {},
                        readOnly = true,
                        maxLines = 6,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier.fillMaxWidth().height(140.dp)
                    )
                }
            },
            confirmButton = {
                HolographicButton(
                    text = "Copy to Clipboard",
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("PACEUP Backup", state.exportedJson))
                        Toast.makeText(context, "Backup copied to clipboard!", Toast.LENGTH_SHORT).show()
                        viewModel.closeExportDialog()
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { viewModel.closeExportDialog() }) { Text("Close", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        )
    }

    // Import Dialog
    if (state.showImportDialog) {
        BackupRestoreDialog(
            migrationSummary = state.migrationSummary,
            rawJsonToImport = state.rawJsonToImport,
            onDismiss = { viewModel.closeImportDialog() },
            onAnalyze = { viewModel.analyzeImportJson(it) },
            onConfirmImport = { json, splitSkincare -> viewModel.executeImport(json, splitSkincare) }
        )
    }

    // Reset Confirm Dialog
    if (state.showResetConfirm) {
        AlertDialog(
            onDismissRequest = { viewModel.cancelResetData() },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Are you absolutely sure?", color = NeonMagenta, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "This will permanently delete all daily habit check-ins, weight logs, skincare logs, fasting sessions, and step records from your phone's database. This action cannot be undone.",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.confirmResetData() },
                    colors = ButtonDefaults.textButtonColors(contentColor = NeonMagenta)
                ) {
                    Text("YES, DELETE EVERYTHING", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.cancelResetData() }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun ReminderRow(
    title: String,
    time: String,
    onTimeChanged: (String) -> Unit
) {
    var timeInput by remember(time) { mutableStateOf(time) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
        OutlinedTextField(
            value = timeInput,
            onValueChange = {
                timeInput = it
                if (it.length == 5 && it.contains(":")) {
                    onTimeChanged(it)
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonElectricBlue,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.widthIn(min = 96.dp, max = 132.dp)
        )
    }
}

