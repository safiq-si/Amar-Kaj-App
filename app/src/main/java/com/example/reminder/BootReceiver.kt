package com.example.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val now = System.currentTimeMillis()
                val upcomingTasks = AppDatabase.getInstance(context)
                    .taskDao()
                    .getUpcomingReminderTasks(now)
                upcomingTasks.forEach { task ->
                    val dueAt = task.dueDateTimeMillis ?: return@forEach
                    TaskReminderScheduler.scheduleReminder(
                        context = context,
                        taskId = task.id,
                        title = task.title,
                        notes = task.notes,
                        triggerAtMillis = dueAt
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
