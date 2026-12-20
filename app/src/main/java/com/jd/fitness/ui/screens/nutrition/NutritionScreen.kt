package com.jd.fitness.ui.screens.nutrition

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import com.jd.fitness.data.intelligence.PaceUpAdventureWorld
import com.jd.fitness.ui.components.PaceUpWorldHeader
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import com.jd.fitness.data.intelligence.PaceUpNutritionIntelligence
import com.jd.fitness.data.nutrition.AiFoodRecognitionService
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jd.fitness.data.preferences.UnitSystem
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.components.PaceUpProgressRing
import com.jd.fitness.ui.components.HolographicButton
import com.jd.fitness.ui.components.HolographicStatBadge
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.components.PaceUpTopBar
import com.jd.fitness.ui.theme.NeonAmber
import com.jd.fitness.ui.theme.NeonCyan
import com.jd.fitness.ui.theme.NeonGreen
import com.jd.fitness.ui.theme.NeonPurple

@Composable
fun NutritionScreen(
    viewModel: NutritionViewModel,
    onBack: () -> Unit = {},
    onHome: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val isImperial = state.unitSystem == UnitSystem.IMPERIAL
    var showFoodScanner by remember { mutableStateOf(false) }

    if (showFoodScanner) {
        val recognitionService = remember {
            AiFoodRecognitionService(
                supabaseUrl = "",
                accessTokenProvider = { null }
            )
        }
        FoodScannerSheet(
            onDismiss = { showFoodScanner = false },
            onConfirmItems = { items, mealType ->
                items.forEach { item ->
                    viewModel.saveFoodEntry(
                        name = item.name,
                        mealType = mealType,
                        servingSize = "${item.quantity} ${item.unit}",
                        calories = item.scaledCalories,
                        protein = item.scaledProteinG,
                        carbs = item.scaledCarbsG,
                        fat = item.scaledFatG,
                        isEstimated = true
                    )
                }
                showFoodScanner = false
            },
            recognitionService = recognitionService
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PaceUpWorldHeader(PaceUpAdventureWorld.NUTRITION_GARDEN)
        }
        item {
            PaceUpTopBar(
                title = "Nutrition",
                subtitle = "Calories, macros & hydration",
                onBack = onBack,
                onHome = onHome,
                actionIcon = Icons.Default.CameraAlt,
                actionDescription = "Scan Meal",
                onAction = { showFoodScanner = true }
            )
        }

        // Smart Meal Suggestions
        item {
            var vegOnly by remember { mutableStateOf(false) }
            val remainingCal = (2000 - state.summary.totalCalories).coerceAtLeast(0)
            val proteinGap = (100f - state.summary.totalProteinGrams).coerceAtLeast(0f)
            val mealSuggestions = remember(remainingCal, proteinGap, vegOnly) {
                PaceUpNutritionIntelligence.suggestMeals(remainingCal, proteinGap, vegOnly)
            }
            if (mealSuggestions.isNotEmpty()) {
                PaceUpSurface {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Smart Meal Suggestions", style = MaterialTheme.typography.titleMedium)
                        androidx.compose.material3.TextButton(onClick = { vegOnly = !vegOnly }) {
                            Text(if (vegOnly) "Veg Only: ON" else "All Meals")
                        }
                    }
                    mealSuggestions.forEach { meal ->
                        Spacer(Modifier.height(6.dp))
                        Text("${meal.mealType}: ${meal.title} (${meal.calories} kcal • ${meal.proteinG}g P)", style = MaterialTheme.typography.bodyMedium)
                        Text(meal.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Offline Indian Food Quick-Log
        item {
            var foodQuery by remember { mutableStateOf("") }
            val matches = remember(foodQuery) {
                if (foodQuery.isBlank()) emptyList() else PaceUpNutritionIntelligence.search(foodQuery).take(4)
            }
            PaceUpSurface {
                Text("Offline Indian Food Search", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = foodQuery,
                    onValueChange = { foodQuery = it },
                    placeholder = { Text("Search Idli, Dosa, Sambar, Dal, Chapati...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                matches.forEach { food ->
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(food.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${food.defaultServingSize} • ${food.caloriesPerServing} kcal • P ${food.proteinG}g • ${food.dataSource}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        androidx.compose.material3.TextButton(
                            onClick = {
                                viewModel.saveFoodEntry(
                                    name = food.name,
                                    mealType = "Lunch",
                                    servingSize = food.defaultServingSize,
                                    calories = food.caloriesPerServing,
                                    protein = food.proteinG,
                                    carbs = food.carbsG,
                                    fat = food.fatG,
                                    isEstimated = false
                                )
                                foodQuery = ""
                            }
                        ) {
                            Text("+ Log")
                        }
                    }
                }
            }
        }

        // Hydration & Calorie Rings
        item {
            PaceUpSurface {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PaceUpProgressRing(
                        progress = state.totalWaterMl.toFloat() / 2500f,
                        label = "Hydration",
                        valueText = "${state.totalWaterMl} ml"
                    )
                    PaceUpProgressRing(
                        progress = state.summary.totalCalories.toFloat() / 2000f,
                        label = "Calories",
                        valueText = "${state.summary.totalCalories}"
                    )
                }
            }
        }

        // Hydration Card
        item {
            PaceUpSurface {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WaterDrop, null, tint = NeonCyan)
                        Spacer(modifier = Modifier.padding(4.dp))
                        Column {
                            Text("WATER INTAKE TODAY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NeonCyan)
                            Text(
                                NutritionCalculator.formatWaterDisplay(state.totalWaterMl, isImperial),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                "7d avg: ${NutritionCalculator.formatWaterDisplay(state.weeklyWaterAvgMl, isImperial)}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { viewModel.addWater(250) }) { Text("+250ml", fontSize = 11.sp) }
                        OutlinedButton(onClick = { viewModel.addWater(500) }) { Text("+500ml", fontSize = 11.sp) }
                    }
                }
            }
        }

        // Macros Summary
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HolographicStatBadge("KCAL", "${state.summary.totalCalories}", Modifier.weight(1f), NeonAmber)
                HolographicStatBadge("PROTEIN", "${state.summary.totalProteinGrams.toInt()}g", Modifier.weight(1f), NeonGreen)
                HolographicStatBadge("CARBS", "${state.summary.totalCarbsGrams.toInt()}g", Modifier.weight(1f), NeonCyan)
                HolographicStatBadge("FAT", "${state.summary.totalFatGrams.toInt()}g", Modifier.weight(1f), NeonPurple)
            }
        }

        item {
            HolographicButton(
                text = "Log Food / Meal",
                icon = Icons.Default.Add,
                modifier = Modifier.fillMaxWidth()
            ) {
                viewModel.openAddFoodDialog()
            }
        }

        if (state.foodEntries.isEmpty()) {
            item {
                PaceUpSurface {
                    Text(
                        "No meals logged today. Tap 'Log Food / Meal' to record entries. You can mark values as estimated or verified.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(state.foodEntries, key = { it.id }) { entry ->
                PaceUpSurface {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(entry.name, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (entry.isEstimated) "ESTIMATE" else "VERIFIED",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (entry.isEstimated) NeonAmber else NeonGreen,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background((if (entry.isEstimated) NeonAmber else NeonGreen).copy(alpha = 0.14f))
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                "${entry.mealType} • ${entry.servingSize} • ${entry.calories} kcal",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "P ${entry.proteinGrams.toInt()}g • C ${entry.carbsGrams.toInt()}g • F ${entry.fatGrams.toInt()}g",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row {
                            IconButton(onClick = { viewModel.openAddFoodDialog(entry) }) {
                                Icon(Icons.Default.Edit, "Edit")
                            }
                            IconButton(onClick = { viewModel.deleteFoodEntry(entry.id) }) {
                                Icon(Icons.Default.Delete, "Delete")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    if (state.showAddFoodDialog) {
        val editing = state.editingFood
        var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
        var mealType by remember(editing) { mutableStateOf(editing?.mealType ?: "Meal") }
        var serving by remember(editing) { mutableStateOf(editing?.servingSize ?: "1 serving") }
        var calories by remember(editing) { mutableStateOf(editing?.calories?.toString() ?: "") }
        var protein by remember(editing) { mutableStateOf(editing?.proteinGrams?.toInt()?.toString() ?: "0") }
        var carbs by remember(editing) { mutableStateOf(editing?.carbsGrams?.toInt()?.toString() ?: "0") }
        var fat by remember(editing) { mutableStateOf(editing?.fatGrams?.toInt()?.toString() ?: "0") }
        var isEstimated by remember(editing) { mutableStateOf(editing?.isEstimated ?: true) }

        AlertDialog(
            onDismissRequest = { viewModel.closeFoodDialog() },
            title = { Text(if (editing == null) "Log Food Entry" else "Edit Food Entry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Food / Meal Name") }, singleLine = true)
                    OutlinedTextField(value = mealType, onValueChange = { mealType = it }, label = { Text("Meal Type (Breakfast/Lunch/Dinner/Snack)") }, singleLine = true)
                    OutlinedTextField(value = serving, onValueChange = { serving = it }, label = { Text("Serving Size") }, singleLine = true)
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it },
                        label = { Text("Calories (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = protein, onValueChange = { protein = it }, label = { Text("P (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = carbs, onValueChange = { carbs = it }, label = { Text("C (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = fat, onValueChange = { fat = it }, label = { Text("F (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isEstimated, onCheckedChange = { isEstimated = it })
                        Text("Estimated nutritional values", fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveFoodEntry(
                        name = name,
                        mealType = mealType,
                        servingSize = serving,
                        calories = calories.toIntOrNull() ?: 0,
                        protein = protein.toFloatOrNull() ?: 0f,
                        carbs = carbs.toFloatOrNull() ?: 0f,
                        fat = fat.toFloatOrNull() ?: 0f,
                        isEstimated = isEstimated
                    )
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.closeFoodDialog() }) { Text("Cancel") }
            }
        )
    }
}
