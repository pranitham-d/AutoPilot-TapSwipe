package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workflows")
data class WorkflowEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "General", // Game, Productivity, Social, Utility
    val repeatCount: Int = 1, // 0 = Infinite, N = repeat N times
    val delayBetweenLoopsMs: Long = 1000L,
    val isScheduled: Boolean = false,
    val scheduledTimeMs: Long = 0L, // Epoch time for scheduled execution
    val isRecurring: Boolean = false,
    val recurringIntervalMs: Long = 0L, // e.g. 24 hours
    val iconName: String = "bolt",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
