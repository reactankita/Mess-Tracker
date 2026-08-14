package com.example.messtracker.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.messtracker.data.model.UserSettings
import com.example.messtracker.ui.MessViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MessViewModel,
    onBack: () -> Unit
) {
    val userSettings by viewModel.userSettings.collectAsState()
    val context = LocalContext.current

    var userName by remember(userSettings) { mutableStateOf(userSettings.userName) }
    var budgetStr by remember(userSettings) { mutableStateOf(userSettings.prepaidBudget.toInt().toString()) }
    var startDateStr by remember(userSettings) { mutableStateOf(userSettings.startDate) }
    var endDateStr by remember(userSettings) { mutableStateOf(userSettings.endDate) }

    var bfastPriceStr by remember(userSettings) { mutableStateOf(userSettings.breakfastPrice.toInt().toString()) }
    var lunchVegPriceStr by remember(userSettings) { mutableStateOf(userSettings.lunchVegPrice.toInt().toString()) }
    var lunchNonVegPriceStr by remember(userSettings) { mutableStateOf(userSettings.lunchNonVegPrice.toInt().toString()) }
    var dinnerVegPriceStr by remember(userSettings) { mutableStateOf(userSettings.dinnerVegPrice.toInt().toString()) }
    var dinnerNonVegPriceStr by remember(userSettings) { mutableStateOf(userSettings.dinnerNonVegPrice.toInt().toString()) }

    var dailyReminderEnabled by remember(userSettings) { mutableStateOf(userSettings.dailyReminderEnabled) }
    var dailyReminderTime by remember(userSettings) { mutableStateOf(userSettings.dailyReminderTime) }
    var isDarkMode by remember(userSettings) { mutableStateOf(userSettings.isDarkMode) }

    var targetProteinStr by remember(userSettings) { mutableStateOf(userSettings.targetProtein.toInt().toString()) }
    var showResetDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    fun saveAll() {
        val updated = userSettings.copy(
            userName = userName.ifBlank { "Student" },
            prepaidBudget = budgetStr.toDoubleOrNull() ?: 16500.0,
            startDate = startDateStr,
            endDate = endDateStr,
            breakfastPrice = bfastPriceStr.toDoubleOrNull() ?: 50.0,
            lunchVegPrice = lunchVegPriceStr.toDoubleOrNull() ?: 80.0,
            lunchNonVegPrice = lunchNonVegPriceStr.toDoubleOrNull() ?: 90.0,
            dinnerVegPrice = dinnerVegPriceStr.toDoubleOrNull() ?: 80.0,
            dinnerNonVegPrice = dinnerNonVegPriceStr.toDoubleOrNull() ?: 90.0,
            dailyReminderEnabled = dailyReminderEnabled,
            dailyReminderTime = dailyReminderTime,
            targetProtein = targetProteinStr.toFloatOrNull() ?: 75f,
            isDarkMode = isDarkMode
        )
        viewModel.saveUserSettings(updated)
    }

    BackHandler {
        saveAll()
        onBack()
    }

    val formattedReminderTime = remember(dailyReminderTime) {
        formatTimeStringTo12Hour(dailyReminderTime)
    }

    fun showTimePicker() {
        val timeParts = dailyReminderTime.split(":")
        val currentHour = timeParts.getOrNull(0)?.toIntOrNull() ?: 21
        val currentMinute = timeParts.getOrNull(1)?.toIntOrNull() ?: 0

        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                dailyReminderTime = String.format(Locale.US, "%02d:%02d", hourOfDay, minute)
            },
            currentHour,
            currentMinute,
            false
        ).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        saveAll()
                        onBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        saveAll()
                        onBack()
                    }) {
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // PROFILE & SEMESTER
            SettingsSectionHeader("SEMESTER CONFIGURATION")

            OutlinedTextField(
                value = userName,
                onValueChange = { userName = it },
                label = { Text("User Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = budgetStr,
                onValueChange = { budgetStr = it },
                label = { Text("Prepaid Budget (₹)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = startDateStr,
                    onValueChange = { startDateStr = it },
                    label = { Text("Start Date") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = endDateStr,
                    onValueChange = { endDateStr = it },
                    label = { Text("End Date") },
                    modifier = Modifier.weight(1f)
                )
            }

            // MEAL PRICES
            SettingsSectionHeader("MEAL PRICES")

            OutlinedTextField(
                value = bfastPriceStr,
                onValueChange = { bfastPriceStr = it },
                label = { Text("Breakfast Price (₹)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = lunchVegPriceStr,
                    onValueChange = { lunchVegPriceStr = it },
                    label = { Text("Lunch Veg (₹)") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = lunchNonVegPriceStr,
                    onValueChange = { lunchNonVegPriceStr = it },
                    label = { Text("Lunch Non-Veg (₹)") },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dinnerVegPriceStr,
                    onValueChange = { dinnerVegPriceStr = it },
                    label = { Text("Dinner Veg (₹)") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = dinnerNonVegPriceStr,
                    onValueChange = { dinnerNonVegPriceStr = it },
                    label = { Text("Dinner Non-Veg (₹)") },
                    modifier = Modifier.weight(1f)
                )
            }

            // DAILY MEAL REMINDER
            SettingsSectionHeader("DAILY MEAL REMINDER")

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Record today's meals",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (dailyReminderEnabled) "Active · 1 notification per day" else "Disabled",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = dailyReminderEnabled,
                            onCheckedChange = { isChecked ->
                                dailyReminderEnabled = isChecked
                                if (isChecked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    if (ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                }
                            },
                            modifier = Modifier.testTag("daily_reminder_switch")
                        )
                    }

                    if (dailyReminderEnabled) {
                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                .clickable { showTimePicker() }
                                .padding(14.dp)
                                .testTag("reminder_time_picker"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccessTime,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = "Reminder time",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Default: 9:00 PM",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Text(
                                text = formattedReminderTime,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    triggerTestNotification(context)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("test_notification_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Outlined.Notifications, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Send Test Reminder Notification")
            }

            // APP THEME
            SettingsSectionHeader("APP THEME")

            val lightIconTint by animateColorAsState(
                targetValue = if (!isDarkMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                animationSpec = tween(250),
                label = "light_icon_tint"
            )
            val darkIconTint by animateColorAsState(
                targetValue = if (isDarkMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                animationSpec = tween(250),
                label = "dark_icon_tint"
            )

            val lightIconScale by animateFloatAsState(
                targetValue = if (!isDarkMode) 1.2f else 0.9f,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
                label = "light_icon_scale"
            )
            val darkIconScale by animateFloatAsState(
                targetValue = if (isDarkMode) 1.2f else 0.9f,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
                label = "dark_icon_scale"
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LightMode,
                    contentDescription = "Light Mode",
                    tint = lightIconTint,
                    modifier = Modifier.size(20.dp).graphicsLayer { scaleX = lightIconScale; scaleY = lightIconScale }
                )

                Switch(
                    checked = isDarkMode,
                    onCheckedChange = { isChecked ->
                        isDarkMode = isChecked
                        val updated = userSettings.copy(
                            userName = userName.ifBlank { "Student" },
                            prepaidBudget = budgetStr.toDoubleOrNull() ?: 16500.0,
                            startDate = startDateStr,
                            endDate = endDateStr,
                            breakfastPrice = bfastPriceStr.toDoubleOrNull() ?: 50.0,
                            lunchVegPrice = lunchVegPriceStr.toDoubleOrNull() ?: 80.0,
                            lunchNonVegPrice = lunchNonVegPriceStr.toDoubleOrNull() ?: 90.0,
                            dinnerVegPrice = dinnerVegPriceStr.toDoubleOrNull() ?: 80.0,
                            dinnerNonVegPrice = dinnerNonVegPriceStr.toDoubleOrNull() ?: 90.0,
                            dailyReminderEnabled = dailyReminderEnabled,
                            dailyReminderTime = dailyReminderTime,
                            targetProtein = targetProteinStr.toFloatOrNull() ?: 75f,
                            isDarkMode = isChecked
                        )
                        viewModel.saveUserSettings(updated)
                    },
                    modifier = Modifier.testTag("app_theme_switch")
                )

                Icon(
                    imageVector = Icons.Default.DarkMode,
                    contentDescription = "Dark Mode",
                    tint = darkIconTint,
                    modifier = Modifier.size(20.dp).graphicsLayer { scaleX = darkIconScale; scaleY = darkIconScale }
                )
            }

            // NUTRITION TARGETS
            SettingsSectionHeader("NUTRITION TARGETS")

            OutlinedTextField(
                value = targetProteinStr,
                onValueChange = { targetProteinStr = it },
                label = { Text("Daily Protein Target (g)") },
                modifier = Modifier.fillMaxWidth()
            )

            // DANGER ZONE
            Divider(modifier = Modifier.padding(vertical = 8.dp))

            Button(
                onClick = { showResetDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reset_all_data_button")
            ) {
                Text("Reset All Tracker Data")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Developer Credit
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Made by Ankita Suttar",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "IT Department",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Tracker Data?") },
            text = { Text("This will clear all recorded meals, extra foods, and reset budget settings back to defaults.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAllData()
                        showResetDialog = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Reset Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = MaterialTheme.colorScheme.primary
    )
}

private fun formatTimeStringTo12Hour(time24: String): String {
    return try {
        val parts = time24.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 21
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        SimpleDateFormat("h:mm a", Locale.US).format(cal.time)
    } catch (e: Exception) {
        "9:00 PM"
    }
}

private fun triggerTestNotification(context: Context) {
    val channelId = "mess_daily_reminder_channel"
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Daily Meal Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Daily reminder to record today's meals"
        }
        notificationManager.createNotificationChannel(channel)
    }

    val contentIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    val pendingIntent = PendingIntent.getActivity(
        context,
        0,
        contentIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val builder = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("🍽️ MessTracker")
        .setContentText("Record today's meals")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)

    notificationManager.notify(1001, builder.build())
}

