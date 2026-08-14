package com.example.messtracker.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.messtracker.data.model.MenuDay
import com.example.messtracker.ui.MessViewModel

@Composable
fun MenuScreen(viewModel: MessViewModel) {
    val menuDays by viewModel.menuDays.collectAsState()
    var editingDay by remember { mutableStateOf<MenuDay?>(null) }

    val daysOrder = listOf("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY")

    val sortedDays = remember(menuDays) {
        daysOrder.map { dayName ->
            menuDays.find { it.dayOfWeek == dayName } ?: MenuDay(
                dayOfWeek = dayName,
                breakfastMenu = "Standard Breakfast",
                lunchMenu = "Standard Lunch",
                dinnerMenu = "Standard Dinner"
            )
        }
    }

    val sampleTimings = sortedDays.firstOrNull() ?: MenuDay("MONDAY", "", "", "")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "MESS WEEKLY MENU",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Monday to Saturday Schedule",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = { editingDay = sortedDays.firstOrNull() },
                modifier = Modifier.testTag("edit_menu_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Edit Menu", style = MaterialTheme.typography.labelMedium)
            }
        }

        // --- SINGLE WEEKLY TABLE CONTAINER ---
        // On mobile, the table is horizontally scrollable to maintain clear cell width without squishing text.
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("menu_table_card"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                val horizontalScrollState = rememberScrollState()
                val verticalScrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(horizontalScrollState)
                        .verticalScroll(verticalScrollState)
                ) {
                    // TABLE HEADER
                    Row(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        TableCell(text = "DAY", width = 110.dp, isHeader = true, isDayColumn = true)
                        TableCell(
                            text = "BREAKFAST\n${sampleTimings.breakfastTime}",
                            width = 220.dp,
                            isHeader = true
                        )
                        TableCell(
                            text = "LUNCH\n${sampleTimings.lunchTime}",
                            width = 250.dp,
                            isHeader = true
                        )
                        TableCell(
                            text = "DINNER\n${sampleTimings.dinnerTime}",
                            width = 250.dp,
                            isHeader = true
                        )
                    }

                    // TABLE ROWS (MONDAY to SATURDAY)
                    sortedDays.forEachIndexed { index, menuDay ->
                        val isEven = index % 2 == 0
                        val rowBg = if (isEven) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)

                        Row(
                            modifier = Modifier
                                .background(rowBg)
                                .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                .clickable { editingDay = menuDay }
                        ) {
                            TableCell(
                                text = menuDay.dayOfWeek,
                                width = 110.dp,
                                isDayColumn = true
                            )
                            TableCell(text = menuDay.breakfastMenu, width = 220.dp)
                            TableCell(text = menuDay.lunchMenu, width = 250.dp)
                            TableCell(text = menuDay.dinnerMenu, width = 250.dp)
                        }
                    }
                }
            }
        }
    }

    // --- EDIT MENU DIALOG ---
    editingDay?.let { dayToEdit ->
        EditMenuDialog(
            menuDay = dayToEdit,
            allDays = sortedDays,
            onDismiss = { editingDay = null },
            onSave = { updatedDays ->
                viewModel.updateMenuDays(updatedDays)
                editingDay = null
            }
        )
    }
}

@Composable
private fun TableCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    isHeader: Boolean = false,
    isDayColumn: Boolean = false
) {
    Box(
        modifier = Modifier
            .width(width)
            .padding(10.dp),
        contentAlignment = if (isDayColumn || isHeader) Alignment.Center else Alignment.CenterStart
    ) {
        Text(
            text = text,
            style = if (isHeader) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodySmall,
            fontWeight = if (isHeader || isDayColumn) FontWeight.Bold else FontWeight.Normal,
            color = if (isHeader) MaterialTheme.colorScheme.onPrimaryContainer
            else if (isDayColumn) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface,
            fontSize = if (isHeader) 11.sp else 12.sp,
            lineHeight = 16.sp
        )
    }
}

@Composable
fun EditMenuDialog(
    menuDay: MenuDay,
    allDays: List<MenuDay>,
    onDismiss: () -> Unit,
    onSave: (List<MenuDay>) -> Unit
) {
    var selectedDayStr by remember { mutableStateOf(menuDay.dayOfWeek) }
    val currentSelected = allDays.find { it.dayOfWeek == selectedDayStr } ?: menuDay

    var bfastText by remember(selectedDayStr) { mutableStateOf(currentSelected.breakfastMenu) }
    var lunchText by remember(selectedDayStr) { mutableStateOf(currentSelected.lunchMenu) }
    var dinnerText by remember(selectedDayStr) { mutableStateOf(currentSelected.dinnerMenu) }

    var bfastTime by remember { mutableStateOf(currentSelected.breakfastTime) }
    var lunchTime by remember { mutableStateOf(currentSelected.lunchTime) }
    var dinnerTime by remember { mutableStateOf(currentSelected.dinnerTime) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Mess Menu",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Day Selector Tab Row
                ScrollableTabRow(
                    selectedTabIndex = allDays.indexOfFirst { it.dayOfWeek == selectedDayStr }.coerceAtLeast(0),
                    edgePadding = 0.dp
                ) {
                    allDays.forEach { day ->
                        Tab(
                            selected = day.dayOfWeek == selectedDayStr,
                            onClick = { selectedDayStr = day.dayOfWeek },
                            text = { Text(day.dayOfWeek.take(3)) }
                        )
                    }
                }

                OutlinedTextField(
                    value = bfastText,
                    onValueChange = { bfastText = it },
                    label = { Text("Breakfast Menu") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = lunchText,
                    onValueChange = { lunchText = it },
                    label = { Text("Lunch Menu") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = dinnerText,
                    onValueChange = { dinnerText = it },
                    label = { Text("Dinner Menu") },
                    modifier = Modifier.fillMaxWidth()
                )

                Divider()

                Text("Meal Timings (Applies to all days):", style = MaterialTheme.typography.labelMedium)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bfastTime,
                        onValueChange = { bfastTime = it },
                        label = { Text("Breakfast Time") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lunchTime,
                        onValueChange = { lunchTime = it },
                        label = { Text("Lunch Time") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = dinnerTime,
                    onValueChange = { dinnerTime = it },
                    label = { Text("Dinner Time") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updatedList = allDays.map { day ->
                        if (day.dayOfWeek == selectedDayStr) {
                            day.copy(
                                breakfastMenu = bfastText,
                                lunchMenu = lunchText,
                                dinnerMenu = dinnerText,
                                breakfastTime = bfastTime,
                                lunchTime = lunchTime,
                                dinnerTime = dinnerTime
                            )
                        } else {
                            day.copy(
                                breakfastTime = bfastTime,
                                lunchTime = lunchTime,
                                dinnerTime = dinnerTime
                            )
                        }
                    }
                    onSave(updatedList)
                }
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
