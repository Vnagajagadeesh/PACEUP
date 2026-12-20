package com.jd.fitness.ui.screens.nutrition

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.jd.fitness.data.nutrition.AiFoodRecognitionService
import com.jd.fitness.data.intelligence.OnnxFoodClassifier
import com.jd.fitness.data.intelligence.PaceUpNutritionIntelligence
import com.jd.fitness.data.nutrition.FoodImageProcessor
import com.jd.fitness.data.nutrition.FoodScanOutcome
import com.jd.fitness.data.nutrition.ScannedFoodItem
import com.jd.fitness.ui.components.PaceUpErrorState
import com.jd.fitness.ui.components.PaceUpLoadingState
import com.jd.fitness.ui.components.PaceUpStatusBadge
import com.jd.fitness.ui.components.PaceUpSurface
import com.jd.fitness.ui.theme.LocalCadenceColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodScannerSheet(
    onDismiss: () -> Unit,
    onConfirmItems: (List<ScannedFoodItem>, String) -> Unit,
    recognitionService: AiFoodRecognitionService
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extra = LocalCadenceColors.current

    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var scannedItems by remember { mutableStateOf<List<ScannedFoodItem>>(emptyList()) }
    var mealType by remember { mutableStateOf("Lunch") }
    var isSubmitting by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            selectedBitmap = bitmap
            errorMessage = null
            scannedItems = emptyList()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            errorMessage = "Camera permission denied. You can still select a meal photo from Gallery."
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.onSuccess { bmp ->
                if (bmp != null) {
                    selectedBitmap = bmp
                    errorMessage = null
                    scannedItems = emptyList()
                } else {
                    errorMessage = "Could not decode selected image."
                }
            }.onFailure {
                errorMessage = "Unable to read selected image."
            }
        }
    }

    fun runAnalysis() {
        val bmp = selectedBitmap ?: return
        isAnalyzing = true
        errorMessage = null
        scope.launch {
            val onnxPred = OnnxFoodClassifier.classify(context, bmp).getOrNull()
            val matchedFood = onnxPred?.takeIf { !it.isLowConfidence }
                ?.let { OnnxFoodClassifier.mapLabelToIndianFood(it.label) }
                ?.let { name -> PaceUpNutritionIntelligence.indianFoodDatabase.find { it.name.contains(name, ignoreCase = true) } }

            if (matchedFood != null && onnxPred != null) {
                isAnalyzing = false
                scannedItems = listOf(
                    ScannedFoodItem(
                        id = "onnx_${matchedFood.name.lowercase().replace(" ", "_")}",
                        name = matchedFood.name,
                        baseCalories = matchedFood.caloriesPerServing,
                        baseProteinG = matchedFood.proteinG,
                        baseCarbsG = matchedFood.carbsG,
                        baseFatG = matchedFood.fatG,
                        confidence = onnxPred.confidence
                    )
                )
                return@launch
            }

            val outcome = runCatching {
                val bytes = FoodImageProcessor.compressAndResize(bmp)
                recognitionService.analyzeFoodImage(bytes)
            }.getOrElse {
                FoodScanOutcome.Error(it.message ?: "Image processing failed")
            }
            isAnalyzing = false
            when (outcome) {
                is FoodScanOutcome.Success -> scannedItems = outcome.result.items
                is FoodScanOutcome.Error -> errorMessage = outcome.message
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "AI Food Scanner",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Capture or select a meal photo. Nutrition values are estimates and can be edited before saving.",
                style = MaterialTheme.typography.bodyMedium,
                color = extra.textMuted
            )

            // Capture / Gallery Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            cameraLauncher.launch(null)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Camera")
                }
                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Gallery")
                }
            }

            // Image Preview
            selectedBitmap?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Selected meal photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                if (!isAnalyzing && scannedItems.isEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { runAnalysis() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Analyze Meal")
                        }
                        OutlinedButton(
                            onClick = {
                                selectedBitmap = null
                                errorMessage = null
                            }
                        ) {
                            Text("Retake")
                        }
                    }
                }
            }

            if (isAnalyzing) {
                PaceUpLoadingState(message = "Analyzing meal & estimating portions...")
            }

            errorMessage?.let { msg ->
                PaceUpErrorState(
                    message = msg,
                    onRetry = if (selectedBitmap != null) { { runAnalysis() } } else null
                )
            }

            // Confirmation & Portion Editor
            if (scannedItems.isNotEmpty()) {
                val totalCal = scannedItems.sumOf { it.scaledCalories }
                val totalPro = scannedItems.sumOf { it.scaledProteinG.toDouble() }.toFloat()
                val totalCarb = scannedItems.sumOf { it.scaledCarbsG.toDouble() }.toFloat()
                val totalFat = scannedItems.sumOf { it.scaledFatG.toDouble() }.toFloat()

                PaceUpSurface(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
                    Text("Estimated Meal Total", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$totalCal kcal • P ${String.format("%.1f", totalPro)}g • C ${String.format("%.1f", totalCarb)}g • F ${String.format("%.1f", totalFat)}g",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                scannedItems.forEachIndexed { idx, item ->
                    PaceUpSurface {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = item.name,
                                onValueChange = { newName ->
                                    scannedItems = scannedItems.toMutableList().also {
                                        it[idx] = item.copy(name = newName)
                                    }
                                },
                                label = { Text("Food Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    scannedItems = scannedItems.toMutableList().also { it.removeAt(idx) }
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove ${item.name}", tint = extra.error)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        val nextQty = (item.quantity - 0.5f).coerceAtLeast(0.5f)
                                        scannedItems = scannedItems.toMutableList().also {
                                            it[idx] = item.copy(quantity = nextQty)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease portion")
                                }
                                Text(
                                    text = "${item.quantity} ${item.unit}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                IconButton(
                                    onClick = {
                                        val nextQty = item.quantity + 0.5f
                                        scannedItems = scannedItems.toMutableList().also {
                                            it[idx] = item.copy(quantity = nextQty)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase portion")
                                }
                            }
                            Text(
                                text = "${item.scaledCalories} kcal",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PaceUpStatusBadge(
                                text = "${(item.confidence * 100).toInt()}% CONFIDENCE • ${item.dataSource.uppercase()}",
                                color = extra.info
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        enabled = !isSubmitting && scannedItems.isNotEmpty(),
                        onClick = {
                            if (!isSubmitting) {
                                isSubmitting = true
                                onConfirmItems(scannedItems, mealType)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Confirm & Add to Diary")
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
