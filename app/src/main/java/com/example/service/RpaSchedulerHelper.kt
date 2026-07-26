package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object RpaSchedulerHelper {

    fun scheduleWorkflow(context: Context, workflowId: Long, triggerTimeMs: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ScheduledRpaReceiver::class.java).apply {
            action = ScheduledRpaReceiver.ACTION_RUN_SCHEDULED
            putExtra(ScheduledRpaReceiver.EXTRA_WORKFLOW_ID, workflowId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            workflowId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMs,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMs,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            // Fallback if exact alarm permission is restricted
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerTimeMs,
                pendingIntent
            )
        }
    }

    fun cancelSchedule(context: Context, workflowId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ScheduledRpaReceiver::class.java).apply {
            action = ScheduledRpaReceiver.ACTION_RUN_SCHEDULED
            putExtra(ScheduledRpaReceiver.EXTRA_WORKFLOW_ID, workflowId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            workflowId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
