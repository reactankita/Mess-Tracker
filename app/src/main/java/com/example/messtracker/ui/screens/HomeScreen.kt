package com.example.messtracker.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.messtracker.data.model.ExtraCharge
import com.example.messtracker.data.model.MealRecord
import com.example.messtracker.data.model.MealStatus
import com.example.messtracker.data.model.MealType
import com.example.messtracker.data.model.UserSettings
import com.example.messtracker.ui.HomeSummaryState
import com.example.messtracker.ui.MessViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    viewModel: MessViewModel,
    onOpenSettings: () -> Unit
) {
    val summary by viewModel.homeSummary.collectAsState()
    val todayMeals by viewModel.todayMeals.collectAsState()
    val todayExtraCharges by viewModel.todayExtraCharges.collectAsState()
    val userSettings by viewModel.userSettings.collectAsState()

    var editingMealType by remember { mutableStateOf<MealType?>(null) }
    var showExtraChargeDialog by remember { mutableStateOf(false) }

    val formattedTodayDate = remember {
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.US)
        sdf.format(Date())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // --- HEADER ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Gec Mess Tracker",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 20.sp
                )
                Text(
                    text = formattedTodayDate,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .testTag("settings_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // --- MESS BALANCE ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mess_balance_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "MESS BALANCE",
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedContent(
                        targetState = summary.remainingBudget.toInt(),
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                        label = "remaining_budget_anim"
                    ) { rem ->
                        Text(
                            text = "₹$rem",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 36.sp
                        )
                    }
                    Text(
                        text = "LEFT",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                AnimatedContent(
                    targetState = summary.totalSpent.toInt(),
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                    label = "total_spent_anim"
                ) { spent ->
                    Text(
                        text = "₹$spent spent  ·  ₹${summary.prepaidBudget.toInt()} total",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Single Clean Progress Bar with smooth progress animation
                val animatedProgress by animateFloatAsState(
                    targetValue = (summary.percentUsed / 100f).coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 300),
                    label = "progress_bar_anim"
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    AnimatedContent(
                        targetState = summary.percentUsed,
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                        label = "percent_used_anim"
                    ) { pct ->
                        Text(
                            text = "$pct% used",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }
        }

        // --- TODAY'S MEALS ---
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "TODAY'S MEALS",
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val bfastRecord = todayMeals.find { it.mealType == MealType.BREAKFAST.name }
            val lunchRecord = todayMeals.find { it.mealType == MealType.LUNCH.name }
            val dinnerRecord = todayMeals.find { it.mealType == MealType.DINNER.name }

            MealItemRow(
                mealName = "Breakfast",
                record = bfastRecord,
                defaultPrice = userSettings.breakfastPrice,
                testTag = "meal_row_breakfast",
                onClick = { editingMealType = MealType.BREAKFAST }
            )

            MealItemRow(
                mealName = "Lunch",
                record = lunchRecord,
                defaultPrice = userSettings.lunchVegPrice,
                testTag = "meal_row_lunch",
                onClick = { editingMealType = MealType.LUNCH }
            )

            MealItemRow(
                mealName = "Dinner",
                record = dinnerRecord,
                defaultPrice = userSettings.dinnerVegPrice,
                testTag = "meal_row_dinner",
                onClick = { editingMealType = MealType.DINNER }
            )

            // Extra charges list for today (if any)
            AnimatedVisibility(
                visible = todayExtraCharges.isNotEmpty(),
                enter = fadeIn(tween(200)) + slideInVertically(tween(200)) { -it / 2 },
                exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it / 2 }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "EXTRA CHARGES",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    todayExtraCharges.forEach { charge ->
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(200)) + slideInVertically(tween(200)),
                            exit = fadeOut(tween(200)) + slideOutVertically(tween(200))
                        ) {
                            ExtraChargeRow(
                                charge = charge,
                                onDelete = { viewModel.deleteExtraCharge(charge.id) }
                            )
                        }
                    }
                }
            }

            // + Extra Charge Option
            OutlinedButton(
                onClick = { showExtraChargeDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_extra_charge_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Extra Charge",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Today's spending",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AnimatedContent(
                        targetState = summary.todaySpending,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(180)) },
                        label = "spending_total_anim"
                    ) { spending ->
                        Text(
                            text = "₹${spending.toInt()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    // --- QUICK MEAL EDIT DIALOG ---
    editingMealType?.let { mealType ->
        QuickMealDialog(
            mealType = mealType,
            currentRecord = todayMeals.find { it.mealType == mealType.name },
            userSettings = userSettings,
            onDismiss = { editingMealType = null },
            onSelectStatus = { status ->
                viewModel.recordMeal(viewModel.todayDateStr, mealType, status)
                editingMealType = null
            }
        )
    }

    // --- EXTRA CHARGE DIALOG ---
    if (showExtraChargeDialog) {
        ExtraChargeDialog(
            onDismiss = { showExtraChargeDialog = false },
            onAddExtraCharge = { name, amount ->
                viewModel.addExtraCharge(viewModel.todayDateStr, name, amount)
            }
        )
    }
}

@Composable
fun ExtraChargeRow(
    charge: ExtraCharge,
    onDelete: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                RoundedCornerShape(10.dp)
            ),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (charge.itemName.equals("Milk", ignoreCase = true)) "🥛" else "🏷️",
                    fontSize = 16.sp
                )
                Text(
                    text = charge.itemName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "₹${charge.amount.toInt()}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Delete extra charge",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExtraChargeDialog(
    onDismiss: () -> Unit,
    onAddExtraCharge: (String, Double) -> Unit
) {
    var isOtherMode by remember { mutableStateOf(false) }
    var itemName by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }

    if (isOtherMode) {
        BackHandler {
            isOtherMode = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add Extra Charge",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isOtherMode) {
                    Button(
                        onClick = {
                            onAddExtraCharge("Milk", 20.0)
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("extra_charge_milk_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Milk – ₹20",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = { isOtherMode = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("extra_charge_other_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Other",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { itemName = it },
                        label = { Text("Item Name") },
                        placeholder = { Text("e.g. Extra chicken piece") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("extra_charge_item_name_input"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it.filter { char -> char.isDigit() || char == '.' } },
                        label = { Text("Amount (₹)") },
                        placeholder = { Text("30") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("extra_charge_amount_input"),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            if (isOtherMode) {
                val amt = amountStr.toDoubleOrNull() ?: 0.0
                val isValid = itemName.isNotBlank() && amt > 0
                Button(
                    onClick = {
                        if (isValid) {
                            onAddExtraCharge(itemName.trim(), amt)
                            onDismiss()
                        }
                    },
                    enabled = isValid,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Add")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (isOtherMode) {
                        isOtherMode = false
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun MealItemRow(
    mealName: String,
    record: MealRecord?,
    defaultPrice: Double,
    testTag: String,
    onClick: () -> Unit
) {
    val status = record?.status ?: MealStatus.NOT_MARKED.name
    val isMarked = status != MealStatus.NOT_MARKED.name && status != MealStatus.SKIPPED.name

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(150),
        label = "meal_card_scale"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .border(
                1.dp,
                if (isMarked) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                RoundedCornerShape(12.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag(testTag),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = when (mealName) {
                        "Breakfast" -> Icons.Outlined.FreeBreakfast
                        "Lunch" -> Icons.Outlined.WbSunny
                        else -> Icons.Outlined.NightsStay
                    },
                    contentDescription = null,
                    tint = if (isMarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column {
                    Text(
                        text = mealName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    AnimatedContent(
                        targetState = status,
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                        label = "status_text_anim"
                    ) { currentStatus ->
                        Text(
                            text = when (currentStatus) {
                                MealStatus.CONSUMED.name -> "✓ Consumed"
                                MealStatus.VEG.name -> "✓ Veg"
                                MealStatus.NON_VEG.name -> "✓ Non-Veg"
                                MealStatus.SKIPPED.name -> "✕ Skipped"
                                else -> "Not marked"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = when (currentStatus) {
                                MealStatus.CONSUMED.name, MealStatus.VEG.name, MealStatus.NON_VEG.name -> Color(0xFF16A34A)
                                MealStatus.SKIPPED.name -> MaterialTheme.colorScheme.onSurfaceVariant
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            }
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = isMarked to (record?.cost ?: 0.0),
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                label = "cost_text_anim"
            ) { (marked, cost) ->
                Text(
                    text = if (marked) "₹${cost.toInt()}" else "—",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (marked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun QuickMealDialog(
    mealType: MealType,
    currentRecord: MealRecord?,
    userSettings: UserSettings,
    onDismiss: () -> Unit,
    onSelectStatus: (MealStatus) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Mark ${mealType.name.lowercase().replaceFirstChar { it.uppercase() }}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (mealType == MealType.BREAKFAST) {
                    Button(
                        onClick = { onSelectStatus(MealStatus.CONSUMED) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Consumed (₹${userSettings.breakfastPrice.toInt()})")
                    }
                } else {
                    Button(
                        onClick = { onSelectStatus(MealStatus.VEG) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        val price = if (mealType == MealType.LUNCH) userSettings.lunchVegPrice else userSettings.dinnerVegPrice
                        Text("Veg (₹${price.toInt()})")
                    }

                    Button(
                        onClick = { onSelectStatus(MealStatus.NON_VEG) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C))
                    ) {
                        val price = if (mealType == MealType.LUNCH) userSettings.lunchNonVegPrice else userSettings.dinnerNonVegPrice
                        Text("Non-Veg (₹${price.toInt()})")
                    }
                }

                OutlinedButton(
                    onClick = { onSelectStatus(MealStatus.SKIPPED) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Skipped (₹0)")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
