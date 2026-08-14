package com.example.messtracker.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.messtracker.data.model.ExtraFoodRecord
import com.example.messtracker.ui.MessViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@Composable
fun DietScreen(viewModel: MessViewModel) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedNutrient by viewModel.selectedNutrient.collectAsState()
    val dietBreakdown by viewModel.dietBreakdown.collectAsState()
    val extraFoods by viewModel.selectedDateExtraFoods.collectAsState()
    val foodItems by viewModel.foodItems.collectAsState()

    var dropdownExpanded by remember { mutableStateOf(false) }
    var showAddExtraDialog by remember { mutableStateOf(false) }

    val nutrientOptions = listOf(
        "Protein",
        "Carbohydrates",
        "Fibre",
        "Fat",
        "Calories",
        "Calcium",
        "Iron"
    )

    val formattedDateText = remember(selectedDate) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val d = sdf.parse(selectedDate)
            if (d != null) {
                SimpleDateFormat("EEEE, d MMMM yyyy", Locale.US).format(d)
            } else selectedDate
        } catch (e: Exception) {
            selectedDate
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // --- DIGITAL WELLBEING HEADER & NUTRIENT DROPDOWN ---
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Diet activity details",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Box {
                OutlinedCard(
                    modifier = Modifier
                        .clickable { dropdownExpanded = true }
                        .testTag("nutrient_dropdown_card"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = selectedNutrient,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Select Nutrient",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                DropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    nutrientOptions.forEach { nutrient ->
                        DropdownMenuItem(
                            text = { Text(nutrient) },
                            onClick = {
                                viewModel.setSelectedNutrient(nutrient)
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // --- MAIN VALUE DISPLAY ---
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AnimatedContent(
                    targetState = dietBreakdown.totalValue.toInt(),
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                    label = "total_nutrient_value_anim"
                ) { totalVal ->
                    Text(
                        text = "$totalVal",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = dietBreakdown.unit,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Text(
                text = formattedDateText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // --- WEEKLY ACTIVITY BAR CHART ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("diet_bar_chart_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "WEEKLY ACTIVITY",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val history = dietBreakdown.weeklyHistory
                val maxVal = maxOf(dietBreakdown.targetValue, history.maxOfOrNull { it.second } ?: 1f)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    history.forEach { (dayLabel, valAmount) ->
                        val targetBarRatio = if (maxVal > 0) (valAmount / maxVal).coerceIn(0.05f, 1f) else 0.05f
                        val animatedBarRatio by animateFloatAsState(
                            targetValue = targetBarRatio,
                            animationSpec = tween(300),
                            label = "bar_ratio_anim"
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (valAmount > 0) "${valAmount.toInt()}" else "",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Box(
                                modifier = Modifier
                                    .width(16.dp)
                                    .fillMaxHeight(animatedBarRatio)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(
                                        if (valAmount >= dietBreakdown.targetValue) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                                    )
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = dayLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // --- TODAY'S BREAKDOWN ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "BREAKDOWN BY MEAL",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                NutrientBreakdownRow("Breakfast", dietBreakdown.breakfastVal, dietBreakdown.unit)
                NutrientBreakdownRow("Lunch", dietBreakdown.lunchVal, dietBreakdown.unit)
                NutrientBreakdownRow("Dinner", dietBreakdown.dinnerVal, dietBreakdown.unit)

                val extraTotal = extraFoods.sumOf { record ->
                    when (selectedNutrient) {
                        "Protein" -> record.protein.toDouble()
                        "Carbohydrates" -> record.carbs.toDouble()
                        "Fibre" -> record.fibre.toDouble()
                        "Fat" -> record.fat.toDouble()
                        "Calories" -> record.calories.toDouble()
                        "Calcium" -> record.calcium.toDouble()
                        "Iron" -> record.iron.toDouble()
                        else -> 0.0
                    }
                }.toFloat()

                NutrientBreakdownRow("Extra food", extraTotal, dietBreakdown.unit)

                AnimatedVisibility(
                    visible = extraFoods.isNotEmpty(),
                    enter = fadeIn(tween(200)) + slideInVertically(tween(200)),
                    exit = fadeOut(tween(200)) + slideOutVertically(tween(200))
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        Text(
                            text = "Logged extra items:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        extraFoods.forEach { item ->
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(tween(200)) + slideInVertically(tween(200)),
                                exit = fadeOut(tween(200)) + slideOutVertically(tween(200))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "• ${item.foodName} (${item.quantity}x)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    IconButton(
                                        onClick = { viewModel.deleteExtraFood(item.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Text("✕", style = MaterialTheme.typography.labelSmall, color = Color.Red)
                                    }
                                }
                            }
                        }
                    }
                }

                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                // Target progress summary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daily Target:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AnimatedContent(
                        targetState = Triple(dietBreakdown.totalValue.toInt(), dietBreakdown.targetValue.toInt(), dietBreakdown.percentOfTarget),
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                        label = "target_progress_summary_anim"
                    ) { (total, target, pct) ->
                        Text(
                            text = "$total / $target ${dietBreakdown.unit} ($pct%)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                OutlinedButton(
                    onClick = { showAddExtraDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_extra_food_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Extra Food Item")
                }
            }
        }
    }

    if (showAddExtraDialog) {
        AddExtraFoodDialog(
            selectedDate = selectedDate,
            onDismiss = { showAddExtraDialog = false },
            onAdd = { record ->
                viewModel.addExtraFood(record)
                showAddExtraDialog = false
            }
        )
    }
}

@Composable
private fun NutrientBreakdownRow(
    mealName: String,
    valAmount: Float,
    unit: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = mealName,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "${valAmount.toInt()} $unit",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private data class FoodNutrientInfo(
    val keywords: List<String>,
    val proteinPerUnit: Float,
    val carbsPerUnit: Float,
    val fibrePerUnit: Float,
    val caloriesPerUnit: Float
)

private val foodDatabase = listOf(
    FoodNutrientInfo(listOf("banana"), 1.3f, 27f, 3.1f, 105f),
    FoodNutrientInfo(listOf("whey", "protein powder", "protein scoop"), 24f, 3f, 0f, 120f),
    FoodNutrientInfo(listOf("biscuit", "biscuits"), 1f, 10f, 0.5f, 60f),
    FoodNutrientInfo(listOf("egg", "boiled egg"), 6f, 0.6f, 0f, 78f),
    FoodNutrientInfo(listOf("omelette", "omelet", "omlette", "bread omelet"), 12f, 22f, 1.5f, 230f),
    FoodNutrientInfo(listOf("milk"), 8f, 12f, 0f, 150f),
    FoodNutrientInfo(listOf("apple"), 0.5f, 25f, 4.4f, 95f),
    FoodNutrientInfo(listOf("paneer"), 12f, 8f, 2f, 230f),
    FoodNutrientInfo(listOf("chicken"), 22f, 5f, 1f, 210f),
    FoodNutrientInfo(listOf("bread", "toast"), 3f, 13f, 1f, 70f),
    FoodNutrientInfo(listOf("peanut butter"), 8f, 7f, 2f, 190f),
    FoodNutrientInfo(listOf("almond", "almonds", "nut", "nuts"), 6f, 6f, 3.5f, 160f),
    FoodNutrientInfo(listOf("oat", "oats", "oatmeal"), 5f, 27f, 4f, 150f),
    FoodNutrientInfo(listOf("curd", "dahi", "yogurt"), 4f, 6f, 0f, 75f),
    FoodNutrientInfo(listOf("sprout", "sprouts", "chana", "rajma"), 9f, 24f, 7f, 170f),
    FoodNutrientInfo(listOf("roti", "chapatti", "chapati"), 3f, 18f, 2.5f, 100f),
    FoodNutrientInfo(listOf("rice", "pulao", "biryani", "jeera rice"), 3f, 38f, 1f, 175f),
    FoodNutrientInfo(listOf("samosa"), 3f, 32f, 2f, 250f),
    FoodNutrientInfo(listOf("tea", "chai"), 1f, 8f, 0f, 50f),
    FoodNutrientInfo(listOf("coffee"), 1f, 6f, 0f, 45f),
    FoodNutrientInfo(listOf("idli"), 2f, 12f, 1f, 60f),
    FoodNutrientInfo(listOf("dosa"), 6f, 40f, 3f, 240f),
    FoodNutrientInfo(listOf("poha"), 4f, 35f, 2.5f, 210f),
    FoodNutrientInfo(listOf("upma"), 3f, 30f, 2f, 170f),
    FoodNutrientInfo(listOf("dal"), 7f, 20f, 5f, 140f),
    FoodNutrientInfo(listOf("paratha"), 4f, 30f, 3f, 220f),
    FoodNutrientInfo(listOf("sandwich"), 8f, 30f, 3f, 220f),
    FoodNutrientInfo(listOf("protein bar"), 20f, 22f, 8f, 220f),
    FoodNutrientInfo(listOf("puri", "poori"), 2f, 15f, 1f, 120f),
    FoodNutrientInfo(listOf("bhaji"), 3f, 18f, 4f, 130f),
    FoodNutrientInfo(listOf("fish"), 18f, 6f, 1f, 180f)
)

private fun lookupFoodNutrient(foodName: String): FoodNutrientInfo? {
    val cleanName = foodName.trim().lowercase()
    if (cleanName.isEmpty()) return null
    var bestMatch: FoodNutrientInfo? = null
    var maxKeywordLen = 0
    for (item in foodDatabase) {
        for (kw in item.keywords) {
            if (cleanName == kw || cleanName.contains(kw) || kw.contains(cleanName)) {
                if (kw.length > maxKeywordLen) {
                    maxKeywordLen = kw.length
                    bestMatch = item
                }
            }
        }
    }
    return bestMatch
}

@Composable
fun AddExtraFoodDialog(
    selectedDate: String,
    onDismiss: () -> Unit,
    onAdd: (ExtraFoodRecord) -> Unit
) {
    var foodName by remember { mutableStateOf("") }
    var qtyStr by remember { mutableStateOf("1") }

    val matchedInfo = remember(foodName) { lookupFoodNutrient(foodName) }
    val qty = qtyStr.toIntOrNull() ?: 0
    val isValid = foodName.isNotBlank() && qty > 0 && matchedInfo != null

    val calculatedProtein = (matchedInfo?.proteinPerUnit ?: 0f) * qty
    val calculatedCarbs = (matchedInfo?.carbsPerUnit ?: 0f) * qty
    val calculatedFibre = (matchedInfo?.fibrePerUnit ?: 0f) * qty
    val calculatedCalories = (matchedInfo?.caloriesPerUnit ?: 0f) * qty

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Extra Food Item") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = foodName,
                    onValueChange = { foodName = it },
                    label = { Text("Food Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = qtyStr,
                    onValueChange = { qtyStr = it },
                    label = { Text("Qty") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isValid && matchedInfo != null) {
                        onAdd(
                            ExtraFoodRecord(
                                date = selectedDate,
                                foodName = if (qty == 1) foodName.trim() else "${foodName.trim()} (x$qty)",
                                quantity = qty,
                                protein = calculatedProtein,
                                carbs = calculatedCarbs,
                                calories = calculatedCalories
                            )
                        )
                    }
                },
                enabled = isValid
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
