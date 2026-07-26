package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "execution_logs")
data class ExecutionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workflowId: Long,
    val workflowTitle: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String, // "SUCCESS", "STOPPED", "FAILED", "SCHEDULED_TRIGGER"
    val totalStepsExecuted: Int,
    val totalDurationMs: Long,
    val details: String = ""
)
