package com.jd.fitness.ui.screens.analytics

import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jd.fitness.data.intelligence.PaceUpInsightsEngine
import com.jd.fitness.data.intelligence.PaceUpUserContext
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.components.PaceUpProgressRing
import com.jd.fitness.ui.components.HolographicStatBadge
import com.jd.fitness.ui.components.NeonProgressBar
import com.jd.fitness.ui.components.StepBarChart
import com.jd.fitness.ui.components.WeeklyConsistencyHeatmap
import com.jd.fitness.ui.components.WeightLineChart
import com.jd.fitness.ui.theme.NeonAmber
import com.jd.fitness.ui.theme.NeonCyan
import com.jd.fitness.ui.theme.NeonElectricBlue
import com.jd.fitness.ui.theme.NeonGreen
import com.jd.fitness.ui.theme.NeonPurple
import java.util.Locale

import com.jd.fitness.ui.components.PaceUpTopBar

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    onBack: () -> Unit = {},
    onHome: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val streaks = state.streakInfo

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
                title = "ANALYTICS & METRICS",
                subtitle = "Stored database calculations and discipline statistics",
                onBack = onBack,
                onHome = onHome
            )
        }

        item {
            val summary = PaceUpInsightsEngine.generateSummary(
                PaceUpUserContext(
                    todaySteps = 0,
                    stepGoal = 10000,
                    caloriesConsumed = 0,
                    calorieGoal = 2000,
                    proteinG = 0f,
                    waterMl = 0,
                    completedHabits = 0,
                    totalHabits = 0,
                    workoutsLast7Days = 0
                )
            )
            PaceUpSurface {
                Text("Cross-Pillar Intelligence", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Streak Progress Ring
        item {
            PaceUpSurface {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val ratio = if (streaks.longestStreak > 0) {
                        streaks.currentStreak.toFloat() / streaks.longestStreak.toFloat()
                    } else 0f
                    PaceUpProgressRing(
                        progress = ratio,
                        label = "Current vs Best",
                        valueText = "${streaks.currentStreak}d"
                    )
                }
            }
        }

        // Streak & Perfect Days Overview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HolographicStatBadge(
                    label = "CURRENT STREAK",
                    value = "${streaks.currentStreak}d",
                    accentColor = NeonAmber,
                    modifier = Modifier.weight(1f)
                )
                HolographicStatBadge(
                    label = "LONGEST STREAK",
                    value = "${streaks.longestStreak}d",
                    accentColor = NeonElectricBlue,
                    modifier = Modifier.weight(1f)
                )
                HolographicStatBadge(
                    label = "PERFECT DAYS",
                    value = "${streaks.perfectDaysCount}",
                    accentColor = NeonGreen,
                    modifier = Modifier.weight(1f)
                )
                HolographicStatBadge(
                    label = "TOTAL LOGS",
                    value = "${streaks.totalCheckIns}",
                    accentColor = NeonPurple,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 7-Day Consistency Heatmap
        if (state.weeklyHeatmap.isNotEmpty()) {
            item {
                PaceUpSurface {
                    Text(
                        text = "WEEKLY CONSISTENCY OVERVIEW",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    WeeklyConsistencyHeatmap(weeklyScores = state.weeklyHeatmap)
                }
            }
        }

        // Weight Trend
        item {
            PaceUpSurface {
                Text(
                    text = "BODY WEIGHT HISTORY TREND",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                WeightLineChart(dataPoints = state.weightTrend)
            }
        }

        // Step Trend
        item {
            PaceUpSurface {
                Text(
                    text = "STEP PERFORMANCE (HEALTH CONNECT)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                StepBarChart(stepDays = state.stepTrend)
            }
        }

        // 30-Day Consistency Heatmap
        if (state.monthlyHeatmap.isNotEmpty()) {
            item {
                PaceUpSurface {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "30-DAY CONSISTENCY HEATMAP",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "${state.monthlyConsistencyScore.toInt()}% avg",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val rows = state.monthlyHeatmap.chunked(6)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowItems.forEach { (dateStr, pct) ->
                                    val alpha = when {
                                        pct >= 80f -> 0.95f
                                        pct >= 50f -> 0.60f
                                        pct > 0f -> 0.30f
                                        else -> 0.08f
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1.4f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = alpha))
                                            .semantics {
                                                contentDescription = "$dateStr: ${pct.toInt()}% habits completed"
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Habit Performance Breakdown
        item {
            Text(
                text = "HABIT DISCIPLINE BREAKDOWN",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.sp
            )
        }

        items(state.habitPerformanceList, key = { it.habit.id }) { item ->
            PaceUpSurface(contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.habit.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${item.completedDays} days",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonCyan
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                NeonProgressBar(progress = item.consistencyPercentage / 100f, height = 4.dp)
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

