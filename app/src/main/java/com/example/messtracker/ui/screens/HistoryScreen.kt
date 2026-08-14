package com.example.messtracker.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.messtracker.data.model.MealRecord
import com.example.messtracker.data.model.MealStatus
import com.example.messtracker.data.model.MealType
import com.example.messtracker.data.model.UserSettings
import com.example.messtracker.ui.MessViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(
    viewModel: MessViewModel,
    onNavigateToDiet: () -> Unit
) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val allRecords by viewModel.allMealRecords.collectAsState()
    val allExtraCharges by viewModel.allExtraCharges.collectAsState()
    val selectedDateMeals by viewModel.selectedDateMeals.collectAsState()
    val selectedDateExtraCharges by viewModel.selectedDateExtraCharges.collectAsState()
    val userSettings by viewModel.userSettings.collectAsState()

    var calendarMonth by remember { mutableStateOf(Calendar.getInstance()) }
    var editingMealType by remember { mutableStateOf<MealType?>(null) }
    var showExtraChargeDialog by remember { mutableStateOf(false) }

    val sdfDateKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val sdfMonthHeader = remember { SimpleDateFormat("MMMM yyyy", Locale.US) }
    val sdfMonthKey = remember { SimpleDateFormat("yyyy-MM", Locale.US) }
    val sdfDayFull = remember { SimpleDateFormat("EEEE, d MMMM yyyy", Locale.US) }
    val todayStr = remember { sdfDateKey.format(Date()) }

    LaunchedEffect(selectedDate, todayStr) {
        if (selectedDate > todayStr) {
            viewModel.setSelectedDate(todayStr)
        }
    }

    val currentMonthKey = remember(calendarMonth) { sdfMonthKey.format(calendarMonth.time) }
    val formattedDisplayMonth = remember(calendarMonth) { sdfMonthHeader.format(calendarMonth.time) }

    val monthlyTotal = remember(currentMonthKey, allRecords, allExtraCharges) {
        val mealsTotal = allRecords.filter { it.date.startsWith(currentMonthKey) }.sumOf { it.cost }
        val chargesTotal = allExtraCharges.filter { it.date.startsWith(currentMonthKey) }.sumOf { it.amount }
        mealsTotal + chargesTotal
    }

    val formattedSelectedDateHeader = remember(selectedDate) {
        try {
            val d = sdfDateKey.parse(selectedDate)
            if (d != null) sdfDayFull.format(d) else selectedDate
        } catch (e: Exception) {
            selectedDate
        }
    }

    // Map records for dot indicators
    val recordsByDate = remember(allRecords) {
        allRecords.groupBy { it.date }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // --- CALENDAR HEADER ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = sdfMonthHeader.format(calendarMonth.time).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = {
                        val newCal = calendarMonth.clone() as Calendar
                        newCal.add(Calendar.MONTH, -1)
                        calendarMonth = newCal
                    },
                    modifier = Modifier.testTag("prev_month_button")
                ) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month")
                }

                TextButton(
                    onClick = { calendarMonth = Calendar.getInstance() },
                    modifier = Modifier.testTag("today_month_button")
                ) {
                    Text("Today", style = MaterialTheme.typography.labelMedium)
                }

                IconButton(
                    onClick = {
                        val newCal = calendarMonth.clone() as Calendar
                        newCal.add(Calendar.MONTH, 1)
                        calendarMonth = newCal
                    },
                    modifier = Modifier.testTag("next_month_button")
                ) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next Month")
                }
            }
        }

        // --- CALENDAR GRID ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Day of Week Header Row
                Row(modifier = Modifier.fillMaxWidth()) {
                    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    days.forEach { dayLabel ->
                        Text(
                            text = dayLabel,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                // Dates Grid
                AnimatedContent(
                    targetState = calendarMonth.timeInMillis,
                    transitionSpec = {
                        val slideAnim = if (targetState > initialState) {
                            (slideInHorizontally(tween(250)) { it } + fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(tween(250)) { -it } + fadeOut(tween(200)))
                        } else {
                            (slideInHorizontally(tween(250)) { -it } + fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(tween(250)) { it } + fadeOut(tween(200)))
                        }
                        slideAnim.using(SizeTransform(clip = false))
                    },
                    modifier = Modifier.animateContentSize(),
                    label = "month_grid_anim"
                ) { _ ->
                    val monthGrid = remember(calendarMonth) { getCalendarDaysForMonth(calendarMonth) }
                    val chunkedGrid = monthGrid.chunked(7)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        chunkedGrid.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                for (i in 0 until 7) {
                                    val calDay = week.getOrNull(i)
                                    if (calDay == null) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp)
                                        )
                                    } else {
                                        val dateStr = sdfDateKey.format(calDay.time)
                                        val isSelected = dateStr == selectedDate
                                        val isFuture = dateStr > todayStr
                                        val dayRecs = recordsByDate[dateStr] ?: emptyList()

                                        CalendarDayCell(
                                            dayNum = calDay.get(Calendar.DAY_OF_MONTH),
                                            isSelected = isSelected,
                                            isFuture = isFuture,
                                            records = dayRecs,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                if (!isFuture) {
                                                    viewModel.setSelectedDate(dateStr)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- MONTHLY SPENDING COMPACT STRIP ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("monthly_spending_card"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MONTHLY SPENDING",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (monthlyTotal % 1.0 == 0.0) "₹${monthlyTotal.toInt()}" else "₹${String.format(Locale.US, "%.1f", monthlyTotal)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // --- SELECTED DATE DETAILS ---
        AnimatedContent(
            targetState = selectedDate,
            transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(250)) },
            label = "selected_date_details_anim"
        ) { _ ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("selected_date_details_card"),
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formattedSelectedDateHeader,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                val bfast = selectedDateMeals.find { it.mealType == MealType.BREAKFAST.name }
                val lunch = selectedDateMeals.find { it.mealType == MealType.LUNCH.name }
                val dinner = selectedDateMeals.find { it.mealType == MealType.DINNER.name }

                HistoricalMealItem(
                    mealTitle = "BREAKFAST",
                    record = bfast,
                    onEdit = { editingMealType = MealType.BREAKFAST }
                )

                HistoricalMealItem(
                    mealTitle = "LUNCH",
                    record = lunch,
                    onEdit = { editingMealType = MealType.LUNCH }
                )

                HistoricalMealItem(
                    mealTitle = "DINNER",
                    record = dinner,
                    onEdit = { editingMealType = MealType.DINNER }
                )

                val isSelectedFuture = selectedDate > todayStr

                if (selectedDateExtraCharges.isNotEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Extra Charges",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        selectedDateExtraCharges.forEach { charge ->
                            ExtraChargeRow(
                                charge = charge,
                                onDelete = if (!isSelectedFuture) { { viewModel.deleteExtraCharge(charge.id) } } else null
                            )
                        }
                    }
                }

                if (!isSelectedFuture) {
                    OutlinedButton(
                        onClick = { showExtraChargeDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_add_extra_charge_button"),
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
                }

                val dailyTotalCost = selectedDateMeals.sumOf { it.cost } + selectedDateExtraCharges.sumOf { it.amount }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily spending",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "₹${dailyTotalCost.toInt()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Compact Nutrition Summary for Selected Date
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "NUTRITION ESTIMATE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    val totalProtein = calcEstimatedNutrient(selectedDateMeals, "Protein")
                    val totalCarbs = calcEstimatedNutrient(selectedDateMeals, "Carbs")
                    val totalFibre = calcEstimatedNutrient(selectedDateMeals, "Fibre")
                    val totalCalories = calcEstimatedNutrient(selectedDateMeals, "Calories")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Protein: ${totalProtein.toInt()}g", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("Carbs: ${totalCarbs.toInt()}g", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("Fibre: ${totalFibre.toInt()}g", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("${totalCalories.toInt()} kcal", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToDiet() }
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "View diet details",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(16.dp)
                                .padding(start = 4.dp)
                        )
                    }
                }
            }
        }

        // --- QUICK MEAL EDIT DIALOG ---
        editingMealType?.let { mealType ->
            QuickMealDialog(
                mealType = mealType,
                currentRecord = selectedDateMeals.find { it.mealType == mealType.name },
                userSettings = userSettings,
                onDismiss = { editingMealType = null },
                onSelectStatus = { status ->
                    viewModel.recordMeal(selectedDate, mealType, status)
                    editingMealType = null
                }
            )
        }

        if (showExtraChargeDialog) {
            ExtraChargeDialog(
                onDismiss = { showExtraChargeDialog = false },
                onAddExtraCharge = { name, amount ->
                    viewModel.addExtraCharge(selectedDate, name, amount)
                }
            )
        }
    }
}
}

@Composable
private fun CalendarDayCell(
    dayNum: Int,
    isSelected: Boolean,
    isFuture: Boolean,
    records: List<MealRecord>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val targetBgColor = when {
        isFuture -> MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surface
    }
    val animatedBgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = tween(200),
        label = "cell_bg_anim"
    )

    val targetTextColor = when {
        isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
        isSelected -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val animatedTextColor by animateColorAsState(
        targetValue = targetTextColor,
        animationSpec = tween(200),
        label = "cell_text_anim"
    )

    val cellModifier = if (isFuture) {
        modifier
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(animatedBgColor)
            .padding(vertical = 3.dp)
    } else {
        modifier
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(animatedBgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp)
    }

    Column(
        modifier = cellModifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = dayNum.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = animatedTextColor
        )

        // 3 Dot Meal Indicators (Breakfast, Lunch, Dinner)
        if (!isFuture) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val bfast = records.find { it.mealType == "BREAKFAST" }
                val lunch = records.find { it.mealType == "LUNCH" }
                val dinner = records.find { it.mealType == "DINNER" }

                DotIndicator(bfast, isSelected)
                DotIndicator(lunch, isSelected)
                DotIndicator(dinner, isSelected)
            }
        } else {
            Box(modifier = Modifier.size(4.dp))
        }
    }
}

@Composable
private fun DotIndicator(record: MealRecord?, isParentSelected: Boolean) {
    val status = record?.status ?: MealStatus.NOT_MARKED.name
    val isConsumed = status == MealStatus.CONSUMED.name || status == MealStatus.VEG.name || status == MealStatus.NON_VEG.name
    val isSkipped = status == MealStatus.SKIPPED.name

    if (status == MealStatus.NOT_MARKED.name) {
        Box(modifier = Modifier.size(4.dp))
        return
    }

    Box(
        modifier = Modifier
            .size(4.dp)
            .clip(CircleShape)
            .background(
                when {
                    isParentSelected -> Color.White
                    isConsumed -> Color(0xFF16A34A)
                    isSkipped -> Color.Gray
                    else -> Color.Transparent
                }
            )
    )
}

@Composable
private fun HistoricalMealItem(
    mealTitle: String,
    record: MealRecord?,
    onEdit: () -> Unit
) {
    val status = record?.status ?: MealStatus.NOT_MARKED.name
    val isConsumed = status == MealStatus.CONSUMED.name || status == MealStatus.VEG.name || status == MealStatus.NON_VEG.name
    val isSkipped = status == MealStatus.SKIPPED.name

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = mealTitle,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = when (status) {
                        MealStatus.CONSUMED.name, MealStatus.VEG.name, MealStatus.NON_VEG.name -> "✓"
                        MealStatus.SKIPPED.name -> "✕"
                        else -> "•"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        isConsumed -> Color(0xFF16A34A)
                        isSkipped -> Color.Red
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "₹${record?.cost?.toInt() ?: 0}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit meal",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun getCalendarDaysForMonth(monthCal: Calendar): List<Calendar?> {
    val cal = monthCal.clone() as Calendar
    cal.set(Calendar.DAY_OF_MONTH, 1)

    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // Sun = 1, Mon = 2
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

    // Convert Sunday=1 to Mon=0...Sun=6
    val offset = if (firstDayOfWeek == Calendar.SUNDAY) 6 else firstDayOfWeek - 2

    val list = mutableListOf<Calendar?>()
    for (i in 0 until offset) {
        list.add(null)
    }

    for (d in 1..daysInMonth) {
        val dayCal = cal.clone() as Calendar
        dayCal.set(Calendar.DAY_OF_MONTH, d)
        list.add(dayCal)
    }

    return list
}

private fun calcEstimatedNutrient(records: List<MealRecord>, nutrient: String): Float {
    var total = 0f
    records.forEach { rec ->
        if (rec.status != MealStatus.SKIPPED.name && rec.status != MealStatus.NOT_MARKED.name) {
            val isVeg = rec.status == MealStatus.VEG.name || rec.status == MealStatus.CONSUMED.name
            when (rec.mealType) {
                "BREAKFAST" -> total += when (nutrient) {
                    "Protein" -> 22f
                    "Carbs" -> 55f
                    "Fibre" -> 4f
                    "Calories" -> 420f
                    else -> 0f
                }
                "LUNCH" -> total += when (nutrient) {
                    "Protein" -> if (isVeg) 25f else 38f
                    "Carbs" -> if (isVeg) 85f else 80f
                    "Fibre" -> if (isVeg) 10f else 8f
                    "Calories" -> if (isVeg) 580f else 680f
                    else -> 0f
                }
                "DINNER" -> total += when (nutrient) {
                    "Protein" -> if (isVeg) 21f else 30f
                    "Carbs" -> if (isVeg) 80f else 75f
                    "Fibre" -> if (isVeg) 8f else 7f
                    "Calories" -> if (isVeg) 520f else 600f
                    else -> 0f
                }
            }
        }
    }
    return total
}
