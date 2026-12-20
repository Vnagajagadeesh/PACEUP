package com.jd.fitness.ui.screens.habits

import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.jd.fitness.data.intelligence.PaceUpAdventureWorld
import com.jd.fitness.ui.components.PaceUpWorldHeader
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jd.fitness.data.local.entity.HabitCategory
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.components.PaceUpProgressRing
import com.jd.fitness.ui.components.HolographicStatBadge
import com.jd.fitness.ui.components.NeonProgressBar
import com.jd.fitness.ui.theme.HolographicButtonGradient
import com.jd.fitness.ui.theme.NeonAmber
import com.jd.fitness.ui.theme.NeonCyan
import com.jd.fitness.ui.theme.NeonElectricBlue
import com.jd.fitness.ui.theme.NeonGreen
import com.jd.fitness.ui.theme.NeonPurple
import com.jd.fitness.ui.components.PaceUpTopBar

@Composable
fun HabitListScreen(
    viewModel: HabitViewModel,
    onNavigateToSkincare: () -> Unit,
    onBack: () -> Unit = {},
    onHome: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val filteredItems = state.habitItems.filter { item ->
        state.selectedCategory == null || item.habit.category == state.selectedCategory
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openAddHabit() },
                containerColor = NeonElectricBlue,
                contentColor = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = 60.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Habit")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 148.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PaceUpWorldHeader(PaceUpAdventureWorld.HABIT_VILLAGE)
            }
            item {
                val doneCount = state.habitItems.count { it.isCompleted }
                val totalCount = state.habitItems.size
                PaceUpSurface {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Village Quests",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$doneCount / $totalCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    NeonProgressBar(
                        progress = if (totalCount > 0) doneCount.toFloat() / totalCount else 0f
                    )
                }
            }
            item {
                Spacer(modifier = Modifier.height(8.dp))
                PaceUpTopBar(
                    title = "HABIT DISCIPLINE",
                    subtitle = "Daily Routines & Consistency",
                    onBack = onBack,
                    onHome = onHome
                )
            }
            item {
                PaceUpWorldHeader(PaceUpAdventureWorld.HABIT_VILLAGE)
            }
            item {
                Spacer(modifier = Modifier.height(8.dp))
                // --- DATE SELECTOR BAR ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { viewModel.previousDay() }) {
                        Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Previous Day", tint = NeonElectricBlue)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (state.isToday) "TODAY" else state.selectedDate,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.isToday) NeonCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = state.selectedDateDisplay,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(onClick = { viewModel.nextDay() }) {
                        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next Day", tint = NeonElectricBlue)
                    }
                }
            }

            // Daily Completion Ring
            item {
                val sum = state.daySummary
                val completed = sum?.completedHabits ?: 0
                val total = sum?.totalHabits ?: 0
                val ratio = if (total > 0) completed.toFloat() / total.toFloat() else 0f
                PaceUpSurface {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PaceUpProgressRing(
                            progress = ratio,
                            label = "Daily Completion",
                            valueText = "$completed/$total"
                        )
                    }
                }
            }

            // Daily Score Banner
            item {
                val sum = state.daySummary
                PaceUpSurface {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "DAILY SCORE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${sum?.completedHabits ?: 0} / ${sum?.totalHabits ?: 13} Habits",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        HolographicStatBadge(
                            label = "CONSISTENCY",
                            value = "${(sum?.percentage ?: 0f).toInt()}%",
                            accentColor = if ((sum?.percentage ?: 0f) >= 100f) NeonGreen else NeonCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    NeonProgressBar(progress = (sum?.percentage ?: 0f) / 100f, height = 6.dp)
                }
            }

            // Category Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    item {
                        val isAllSelected = state.selectedCategory == null
                        CategoryChip(
                            title = "All",
                            isSelected = isAllSelected,
                            onClick = { viewModel.setCategoryFilter(null) }
                        )
                    }
                    items(HabitCategory.values().toList()) { category ->
                        val isSelected = state.selectedCategory == category
                        CategoryChip(
                            title = category.getDisplayName(),
                            isSelected = isSelected,
                            onClick = { viewModel.setCategoryFilter(category) }
                        )
                    }
                }
            }

            // Checklist Items
            items(filteredItems, key = { it.habit.id }) { item ->
                val habit = item.habit
                val isChecked = item.isCompleted

                PaceUpSurface(
                    borderColor = if (isChecked) NeonGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline,
                    borderWidth = if (isChecked) 1.2.dp else 0.8.dp,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                    onClick = { viewModel.toggleHabit(habit.id, !isChecked) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { viewModel.toggleHabit(habit.id, it) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = NeonGreen,
                                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                checkmarkColor = MaterialTheme.colorScheme.background
                            )
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = habit.title,
                                    fontSize = 15.sp,
                                    fontWeight = if (isChecked) FontWeight.Normal else FontWeight.SemiBold,
                                    color = if (isChecked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                                if (habit.isPrivate) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Private",
                                        tint = NeonPurple,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            if (habit.description.isNotBlank()) {
                                Text(
                                    text = habit.description,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.padding(top = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = habit.category.getDisplayName().uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (habit.category) {
                                        HabitCategory.PERSONAL_CARE -> NeonCyan
                                        HabitCategory.STUDY -> NeonAmber
                                        HabitCategory.FITNESS -> NeonGreen
                                        HabitCategory.NUTRITION -> NeonElectricBlue
                                        HabitCategory.MINDSET -> NeonPurple
                                        HabitCategory.CUSTOM -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                if (habit.isSkincareSpecific) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "• OPEN ROUTINE",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonPurple,
                                        modifier = Modifier.clickable { onNavigateToSkincare() }
                                    )
                                }
                            }
                        }

                        IconButton(onClick = { viewModel.openEditHabit(habit) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Habit",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }

    if (state.showAddEditDialog) {
        HabitEditDialog(
            initialHabit = state.editingHabit,
            onDismiss = { viewModel.closeDialog() },
            onSave = { title, cat, desc, isPriv -> viewModel.saveHabit(title, cat, desc, isPriv) },
            onDelete = { viewModel.deleteHabit(it) }
        )
    }
}

@Composable
private fun CategoryChip(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) NeonElectricBlue.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, if (isSelected) NeonElectricBlue else MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected) NeonElectricBlue else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
