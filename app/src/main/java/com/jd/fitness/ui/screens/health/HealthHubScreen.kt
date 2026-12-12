package com.jd.fitness.ui.screens.health

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jd.fitness.data.health.HealthConnectManager
import com.jd.fitness.data.intelligence.PaceUpRecoveryIntelligence
import com.jd.fitness.data.intelligence.PaceUpUserContext
import com.jd.fitness.ui.components.PaceUpMetricTile
import com.jd.fitness.ui.components.PaceUpProgressBar
import com.jd.fitness.ui.components.PaceUpSectionHeader
import com.jd.fitness.ui.components.PaceUpSpacing
import com.jd.fitness.ui.components.PaceUpStatusBadge
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.components.PaceUpTopBar
import com.jd.fitness.ui.navigation.Screen
import com.jd.fitness.ui.screens.dashboard.DashboardViewModel
import com.jd.fitness.ui.theme.LocalCadenceColors

@Composable
fun HealthHubScreen(
    dashboardViewModel: DashboardViewModel,
    healthConnectManager: HealthConnectManager,
    onNavigate: (String) -> Unit
) {
    val state by dashboardViewModel.uiState.collectAsState()
    val extra = LocalCadenceColors.current

    val stepGoal = state.preferences.stepGoal.coerceAtLeast(1)
    val stepProgress = (state.todaySteps.toFloat() / stepGoal.toFloat()).coerceIn(0f, 1f)
    val unitLabel = state.preferences.unitSystem.weightUnit

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PaceUpTopBar(
            title = "Health",
            subtitle = "Biometrics, activity & recovery"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = PaceUpSpacing.lg,
                end = PaceUpSpacing.lg,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(PaceUpSpacing.md)
        ) {
            item {
                PaceUpSurface(
                    onClick = { onNavigate(Screen.Steps.route) },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Sync,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Health Connect",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tap to configure & sync steps",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extra.textMuted
                                )
                            }
                        }
                        PaceUpStatusBadge(
                            text = "SYNC",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PaceUpSpacing.md)
                ) {
                    PaceUpMetricTile(
                        label = "Steps Today",
                        value = "${state.todaySteps}",
                        unit = "/ $stepGoal",
                        icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                        accentColor = MaterialTheme.colorScheme.primary,
                        subtitle = "${(stepProgress * 100).toInt()}% of goal",
                        onClick = { onNavigate(Screen.Steps.route) },
                        modifier = Modifier.weight(1f)
                    )
                    PaceUpMetricTile(
                        label = "Current Weight",
                        value = state.latestWeight?.let { String.format("%.1f", it.weightKg) } ?: "--",
                        unit = unitLabel,
                        icon = Icons.Default.MonitorWeight,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        subtitle = if (state.latestWeight != null) "Recorded" else "Tap to log",
                        onClick = { onNavigate(Screen.Weight.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                PaceUpSurface(onClick = { onNavigate(Screen.Steps.route) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Movement",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        PaceUpStatusBadge(
                            text = if (state.todaySteps > 0) "RECORDED" else "NO DATA",
                            color = if (state.todaySteps > 0) extra.info else extra.textSubtle
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    PaceUpProgressBar(
                        progress = stepProgress,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${state.todaySteps} of $stepGoal steps",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textMuted
                    )
                }
            }

            item {
                val progressSummary = PaceUpRecoveryIntelligence.buildProgressAndRecovery(
                    PaceUpUserContext(
                        todaySteps = state.todaySteps,
                        stepGoal = stepGoal,
                        caloriesConsumed = 0,
                        calorieGoal = 2000,
                        proteinG = 0f,
                        waterMl = 0,
                        completedHabits = state.habits.count { it.second },
                        totalHabits = state.habits.size,
                        workoutsLast7Days = 0,
                        recoveryScore = if (state.todayRecovery != null) 75 else null
                    )
                )
                PaceUpSurface {
                    Text("Recovery & Progress Intelligence", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${progressSummary.consistencyLabel} • ${progressSummary.trendSummary}", style = MaterialTheme.typography.bodyMedium, color = extra.textMuted)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(progressSummary.recoveryGuidance, style = MaterialTheme.typography.bodySmall, color = extra.textSubtle)
                }
            }

            item {
                PaceUpSectionHeader(title = "Health Modules")
            }

            item {
                HealthModuleRow(
                    title = "Step Tracking & History",
                    subtitle = "Daily steps, distance, and active calories",
                    icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = { onNavigate(Screen.Steps.route) }
                )
            }

            item {
                HealthModuleRow(
                    title = "Weight & Body Composition",
                    subtitle = "Weight trend, BMI, and target tracking",
                    icon = Icons.Default.MonitorWeight,
                    accent = MaterialTheme.colorScheme.secondary,
                    onClick = { onNavigate(Screen.Weight.route) }
                )
            }

            item {
                HealthModuleRow(
                    title = "Recovery & Readiness",
                    subtitle = if (state.todayRecovery != null) "Today's check-in recorded" else "Log sleep, soreness & readiness",
                    icon = Icons.Default.SelfImprovement,
                    accent = extra.success,
                    onClick = { onNavigate(Screen.Recovery.route) }
                )
            }

            item {
                PaceUpSurface(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = extra.textSubtle,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "PACEUP tracks wellness metrics for personal fitness insight and is not a medical diagnostic tool.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.textSubtle
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthModuleRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    val extra = LocalCadenceColors.current
    PaceUpSurface(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textMuted
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open $title",
                tint = extra.textSubtle,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
