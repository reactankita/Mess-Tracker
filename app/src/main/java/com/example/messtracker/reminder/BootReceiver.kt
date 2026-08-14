package com.example.messtracker.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.messtracker.data.db.MessDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pendingResult = goAsync()
            val scope = CoroutineScope(Dispatchers.IO)

            scope.launch {
                try {
                    val db = MessDatabase.getDatabase(context, scope)
                    val settings = db.userSettingsDao().getUserSettingsSync()
                    if (settings != null && settings.dailyReminderEnabled) {
                        MealReminderScheduler.scheduleDailyReminder(context, settings)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
