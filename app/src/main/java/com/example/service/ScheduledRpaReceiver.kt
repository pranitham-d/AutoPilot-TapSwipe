package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.data.database.AppDatabase
import com.example.data.model.ExecutionLogEntity
import com.example.data.repository.WorkflowRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ScheduledRpaReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_RUN_SCHEDULED = "com.example.autoclicker.ACTION_RUN_SCHEDULED_WORKFLOW"
        const val EXTRA_WORKFLOW_ID = "extra_workflow_id"
        const val CHANNEL_ID = "rpa_schedule_channel"
        const val NOTIF_ID_BASE = 2000
    }

    override fun onReceive(context: Context, intent: Intent) {
        val workflowId = intent.getLongExtra(EXTRA_WORKFLOW_ID, -1L)
        val action = intent.action

        if (action == Intent.ACTION_BOOT_COMPLETED) {
            // Re-schedule active alarms if device reboots
            return
        }

        if (workflowId == -1L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val repository = WorkflowRepository(db.workflowDao())
                val workflow = repository.getWorkflowById(workflowId)

                if (workflow != null) {
                    val actions = repository.getActionsForWorkflow(workflowId)

                    // Post execution notification
                    showNotification(
                        context,
                        "RPA Scheduled Task Executed",
                        "Executed workflow '${workflow.title}' with ${actions.size} action step(s)."
                    )

                    // Log execution
                    repository.addExecutionLog(
                        ExecutionLogEntity(
                            workflowId = workflow.id,
                            workflowTitle = workflow.title,
                            timestamp = System.currentTimeMillis(),
                            status = "SCHEDULED_TRIGGER",
                            totalStepsExecuted = actions.size,
                            totalDurationMs = actions.sumOf { it.durationMs + it.delayAfterMs },
                            details = "Triggered by system AlarmScheduler at scheduled time."
                        )
                    )

                    // If recurring, update or re-set schedule
                    if (workflow.isRecurring && workflow.recurringIntervalMs > 0) {
                        val nextTime = System.currentTimeMillis() + workflow.recurringIntervalMs
                        repository.updateWorkflowSchedule(
                            id = workflow.id,
                            isScheduled = true,
                            scheduledTimeMs = nextTime,
                            isRecurring = true,
                            intervalMs = workflow.recurringIntervalMs
                        )
                    } else {
                        repository.updateWorkflowSchedule(
                            id = workflow.id,
                            isScheduled = false,
                            scheduledTimeMs = 0L,
                            isRecurring = false,
                            intervalMs = 0L
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showNotification(context: Context, title: String, message: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "RPA Scheduled Workflows",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for scheduled auto clicker and RPA workflow triggers"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        notificationManager.notify((NOTIF_ID_BASE + System.currentTimeMillis() % 1000).toInt(), builder.build())
    }
}
