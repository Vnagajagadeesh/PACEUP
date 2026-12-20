package com.jd.fitness.ui.screens.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.filled.Close
import com.jd.fitness.data.intelligence.PaceUpCoachEngine
import com.jd.fitness.data.intelligence.PaceUpCoachingStyle
import com.jd.fitness.data.intelligence.PaceUpAdventureEngine
import com.jd.fitness.data.intelligence.PaceUpInsightsEngine
import com.jd.fitness.data.intelligence.PaceUpIntelligenceEngine
import com.jd.fitness.data.intelligence.PaceUpUserContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.jd.fitness.R
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jd.fitness.ui.components.PaceUpEmptyState
import com.jd.fitness.ui.components.PaceUpMetricTile
import com.jd.fitness.ui.components.PaceUpProgressBar
import com.jd.fitness.ui.components.PaceUpRingGauge
import com.jd.fitness.ui.components.PaceUpSectionHeader
import com.jd.fitness.ui.components.PaceUpSpacing
import com.jd.fitness.ui.components.PaceUpStatusBadge
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.components.PaceUpWordmark
import com.jd.fitness.ui.navigation.Screen
import com.jd.fitness.ui.theme.LocalCadenceColors
import java.time.LocalTime

private data class QuickActionItem(
    val label: String,
    val icon: ImageVector,
    val route: String,
    val accent: Color
)

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val extra = LocalCadenceColors.current
    var dismissedRecIds by remember { mutableStateOf(setOf<String>()) }

    val intelligenceCtx = remember(state) {
        PaceUpUserContext(
            todaySteps = state.todaySteps,
            stepGoal = state.preferences.stepGoal.coerceAtLeast(1),
            caloriesConsumed = 0,
            calorieGoal = 2000,
            proteinG = 0f,
            waterMl = 0,
            completedHabits = state.habits.count { it.second },
            totalHabits = state.habits.size,
            workoutsLast7Days = 0,
            recoveryScore = if (state.todayRecovery != null) 75 else null
        )
    }
    val ecosystemSnapshot = remember(state) { state.buildEcosystemSnapshot() }
    val (intelSummary, intelRecs) = remember(intelligenceCtx) {
        PaceUpIntelligenceEngine.evaluate(intelligenceCtx)
    }
    val visibleRecs = intelRecs.filterNot { it.id in dismissedRecIds }

    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Late night focus"
    }

    val completedHabits = state.habits.count { it.second }
    val totalHabits = state.habits.size
    val habitProgress = if (totalHabits > 0) completedHabits.toFloat() / totalHabits.toFloat() else 0f

    val quickActions = listOf(
        QuickActionItem("Train", Icons.Default.FitnessCenter, Screen.Workout.route, MaterialTheme.colorScheme.primary),
        QuickActionItem("Log Meal", Icons.Default.Restaurant, Screen.Nutrition.route, extra.success),
        QuickActionItem("Steps", Icons.AutoMirrored.Filled.DirectionsWalk, Screen.Steps.route, extra.info),
        QuickActionItem("Fasting", Icons.Default.Timer, Screen.Fasting.route, extra.warning),
        QuickActionItem("Coach", Icons.Default.Psychology, Screen.Coach.route, MaterialTheme.colorScheme.secondary)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = PaceUpSpacing.lg,
            end = PaceUpSpacing.lg,
            top = PaceUpSpacing.md,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(PaceUpSpacing.lg)
    ) {
        // 1. Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PaceUpWordmark()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.streakInfo.currentStreak > 0) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = extra.warning.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = extra.warning,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${state.streakInfo.currentStreak}d",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = extra.warning
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = { onNavigate(Screen.Settings.route) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // 2. Greeting & Date
        item {
            Column {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = state.currentDateFormatted.ifBlank { "Today" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textMuted
                )
            }
        }

        // 3. Hero Daily Overview Panel
        item {
            PaceUpSurface(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PaceUpRingGauge(
                        progress = habitProgress,
                        valueText = "${(habitProgress * 100).toInt()}%",
                        label = "HABITS",
                        size = 92.dp,
                        strokeWidth = 9.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Daily Momentum",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (totalHabits > 0) {
                                "$completedHabits of $totalHabits habits completed"
                            } else {
                                "No habits configured yet"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.textMuted
                        )
                        val stepGoal = state.preferences.stepGoal.coerceAtLeast(1)
                        val stepPct = (state.todaySteps.toFloat() / stepGoal.toFloat()).coerceIn(0f, 1f)
                        PaceUpProgressBar(
                            progress = stepPct,
                            color = extra.info,
                            height = 6.dp
                        )
                        Text(
                            text = "${state.todaySteps} / $stepGoal steps",
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.textMuted
                        )
                    }
                }
            }
        }

        // 4. Quick Actions Strip
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(quickActions) { action ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onNavigate(action.route) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = action.icon,
                                contentDescription = null,
                                tint = action.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // 5. Key Metrics Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PaceUpSpacing.md)
            ) {
                PaceUpMetricTile(
                    label = "Weight",
                    value = state.latestWeight?.let { String.format("%.1f", it.weightKg) } ?: "--",
                    unit = "kg",
                    icon = Icons.Default.MonitorWeight,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onClick = { onNavigate(Screen.Weight.route) },
                    modifier = Modifier.weight(1f)
                )
                PaceUpMetricTile(
                    label = "Planner",
                    value = "${state.todayPlannerTasks.count { it.isCompleted }}/${state.todayPlannerTasks.size}",
                    unit = "tasks",
                    icon = Icons.AutoMirrored.Filled.EventNote,
                    accentColor = extra.info,
                    onClick = { onNavigate(Screen.Planner.route) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 6. PACEUP Intelligence (Real Data Only, Dismissible)
        if (visibleRecs.isNotEmpty()) {
            val topRec = visibleRecs.first()
            item {
                PaceUpSurface {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = topRec.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { dismissedRecIds = dismissedRecIds + topRec.id },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss recommendation",
                                tint = extra.textSubtle,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = topRec.explanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${topRec.reasoning} • $intelSummary",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.textSubtle
                    )
                }
            }
        }

        // 6b. Interactive Daily Action Center (7.2.0 / 8.1.0 Mascot / 11.0.0 Adventure)
        item {
            val adventure = remember(ecosystemSnapshot) {
                PaceUpAdventureEngine.computeProgress(ecosystemSnapshot)
            }
            val auraAlpha by animateFloatAsState(
                targetValue = if (ecosystemSnapshot.hasRecordedActivity) 0.25f else 0.10f,
                label = "mascot_aura"
            )
            PaceUpSurface(onClick = { onNavigate(Screen.Coach.route) }) {
                Image(
                    painter = painterResource(id = R.drawable.adventure_meadow_bg),
                    contentDescription = "Adventure Meadow",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val primaryColor = MaterialTheme.colorScheme.primary
                        Canvas(modifier = Modifier.size(36.dp)) {
                            drawCircle(color = primaryColor.copy(alpha = auraAlpha), radius = size.minDimension / 2f)
                            drawCircle(color = primaryColor, radius = size.minDimension / 3f)
                            drawCircle(color = Color.White, radius = 3.dp.toPx(), center = Offset(size.width * 0.42f, size.height * 0.45f))
                            drawCircle(color = Color.White, radius = 3.dp.toPx(), center = Offset(size.width * 0.58f, size.height * 0.45f))
                        }
                        Column {
                            Text(
                                text = "${adventure.worldTitle} • Lv ${adventure.level}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${adventure.xp}/${adventure.nextLevelXp} XP • ${adventure.mood.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.textSubtle
                            )
                        }
                    }
                    PaceUpStatusBadge(
                        text = "Momentum ${ecosystemSnapshot.dailySummary.momentumScore}/100",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = ecosystemSnapshot.formattedTopPriority,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extra.textMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${PaceUpInsightsEngine.buildEcosystemReadinessLabel(ecosystemSnapshot)} • ${ecosystemSnapshot.weeklyTrainingPlan}",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.textSubtle
                )
            }
        }

        // 7. Coach Insight (Real Data Only)
        state.coachInsight?.let { insight ->
            item {
                PaceUpSurface(onClick = { onNavigate(Screen.Coach.route) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Coach Insight",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        PaceUpStatusBadge(
                            text = insight.personalityState.replace("_", " "),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = insight.guidanceText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.textMuted
                    )
                }
            }
        }

        // 7. Today's Habits Preview
        item {
            PaceUpSectionHeader(
                title = "Today's Habits",
                actionLabel = "Manage",
                onAction = { onNavigate(Screen.Habits.route) }
            )
        }

        if (state.habits.isEmpty()) {
            item {
                PaceUpEmptyState(
                    icon = Icons.Default.CheckCircleOutline,
                    title = "No habits yet",
                    message = "Create daily habits to track your consistency and build momentum.",
                    actionLabel = "Add Habit",
                    onAction = { onNavigate(Screen.Habits.route) }
                )
            }
        } else {
            items(state.habits.take(5)) { (habit, isDone) ->
                PaceUpSurface(
                    onClick = { onNavigate(Screen.Habits.route) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isDone) extra.success else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Completed",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(
                            text = habit.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isDone) extra.textMuted else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        PaceUpStatusBadge(
                            text = if (isDone) "DONE" else "PENDING",
                            color = if (isDone) extra.success else extra.textSubtle
                        )
                    }
                }
            }
        }
    }
}
