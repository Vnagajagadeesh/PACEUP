package com.jd.fitness.ui.screens.lifestyle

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
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WorkspacePremium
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
import com.jd.fitness.data.intelligence.PaceUpInsightsEngine
import com.jd.fitness.data.intelligence.PaceUpLifestyleIntelligence
import com.jd.fitness.data.intelligence.PaceUpUserContext
import com.jd.fitness.ui.components.PaceUpMetricTile
import com.jd.fitness.ui.components.PaceUpSectionHeader
import com.jd.fitness.ui.components.PaceUpSpacing
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.components.PaceUpTopBar
import com.jd.fitness.ui.navigation.Screen
import com.jd.fitness.ui.screens.dashboard.DashboardViewModel
import com.jd.fitness.ui.theme.LocalCadenceColors

@Composable
fun LifestyleHubScreen(
    dashboardViewModel: DashboardViewModel,
    onNavigate: (String) -> Unit
) {
    val state by dashboardViewModel.uiState.collectAsState()
    val extra = LocalCadenceColors.current

    val completedHabits = state.habits.count { it.second }
    val totalHabits = state.habits.size
    val isFastingActive = state.activeFastingSession != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PaceUpTopBar(
            title = "Lifestyle",
            subtitle = "Habits, routines, fasting & mindfulness"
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PaceUpSpacing.md)
                ) {
                    val consistencyPct = PaceUpLifestyleIntelligence.computeHabitConsistencyPct(completedHabits, totalHabits)
                    PaceUpMetricTile(
                        label = "Habits Today",
                        value = "$completedHabits/$totalHabits",
                        icon = Icons.Default.CheckCircleOutline,
                        accentColor = MaterialTheme.colorScheme.primary,
                        subtitle = if (totalHabits > 0) "$consistencyPct% consistency" else "Add habits",
                        onClick = { onNavigate(Screen.Habits.route) },
                        modifier = Modifier.weight(1f)
                    )
                    PaceUpMetricTile(
                        label = "Planner",
                        value = "${state.todayPlannerTasks.count { it.isCompleted }}/${state.todayPlannerTasks.size}",
                        icon = Icons.AutoMirrored.Filled.EventNote,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        subtitle = if (isFastingActive) "Fasting active" else "Fasting idle",
                        onClick = { onNavigate(Screen.Planner.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                val unified = PaceUpInsightsEngine.buildUnifiedDailySummary(
                    PaceUpUserContext(
                        todaySteps = state.todaySteps,
                        stepGoal = state.preferences.stepGoal.coerceAtLeast(1),
                        caloriesConsumed = 0,
                        calorieGoal = 2000,
                        proteinG = 0f,
                        waterMl = 0,
                        completedHabits = completedHabits,
                        totalHabits = totalHabits,
                        workoutsLast7Days = 0
                    )
                )
                PaceUpSurface {
                    Text("Daily Lifestyle Summary • Momentum ${unified.momentumScore}/100", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${unified.stepsSummary} • ${unified.habitSummary}", style = MaterialTheme.typography.bodyMedium, color = extra.textMuted)
                    Text("Priority: ${unified.topPriority}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }

            item {
                PaceUpSectionHeader(title = "Daily Practice")
            }

            item {
                LifestyleModuleRow(
                    title = "Habits & Streaks",
                    subtitle = "$completedHabits of $totalHabits completed today",
                    icon = Icons.Default.CheckCircleOutline,
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = { onNavigate(Screen.Habits.route) }
                )
            }

            item {
                LifestyleModuleRow(
                    title = "Goals & Targets",
                    subtitle = "Track personal fitness & lifestyle milestones",
                    icon = Icons.Default.Flag,
                    accent = MaterialTheme.colorScheme.secondary,
                    onClick = { onNavigate(Screen.Goals.route) }
                )
            }

            item {
                LifestyleModuleRow(
                    title = "Intermittent Fasting",
                    subtitle = if (isFastingActive) "Fasting timer running" else "Start or review fasting windows",
                    icon = Icons.Default.Timer,
                    accent = extra.warning,
                    onClick = { onNavigate(Screen.Fasting.route) }
                )
            }

            item {
                LifestyleModuleRow(
                    title = "Daily Planner",
                    subtitle = "Schedule blocks & daily priorities",
                    icon = Icons.AutoMirrored.Filled.EventNote,
                    accent = extra.info,
                    onClick = { onNavigate(Screen.Planner.route) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                PaceUpSectionHeader(title = "Wellness & Reflection")
            }

            item {
                LifestyleModuleRow(
                    title = "Skincare Routine",
                    subtitle = "AM & PM skincare steps and consistency",
                    icon = Icons.Default.Face,
                    accent = Color(0xFFEC4899),
                    onClick = { onNavigate(Screen.Skincare.route) }
                )
            }

            item {
                LifestyleModuleRow(
                    title = "Recovery & Mindfulness",
                    subtitle = "Readiness, sleep quality & stress check-in",
                    icon = Icons.Default.SelfImprovement,
                    accent = extra.success,
                    onClick = { onNavigate(Screen.Recovery.route) }
                )
            }

            item {
                LifestyleModuleRow(
                    title = "Journal",
                    subtitle = "Daily reflections, gratitude & notes",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    accent = Color(0xFF8B5CF6),
                    onClick = { onNavigate(Screen.Journal.route) }
                )
            }

            item {
                LifestyleModuleRow(
                    title = "90-Day Challenge",
                    subtitle = "Long-term transformation & daily check-ins",
                    icon = Icons.Default.WorkspacePremium,
                    accent = extra.warning,
                    onClick = { onNavigate(Screen.Challenge.route) }
                )
            }
        }
    }
}

@Composable
private fun LifestyleModuleRow(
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
