package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "actions",
    foreignKeys = [
        ForeignKey(
            entity = WorkflowEntity::class,
            parentColumns = ["id"],
            childColumns = ["workflowId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["workflowId"])]
)
data class ActionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workflowId: Long,
    val stepOrder: Int,
    val type: ActionType,
    val x: Float = 0.5f, // Relative coordinates (0.0 to 1.0) or absolute px
    val y: Float = 0.5f,
    val endX: Float = 0.5f, // For swipe/drag
    val endY: Float = 0.2f,
    val durationMs: Long = 100L, // Press or swipe duration
    val textContent: String = "", // For text input action
    val targetPackage: String = "", // For launch app action
    val systemButtonType: String = "BACK", // BACK, HOME, RECENTS
    val delayAfterMs: Long = 500L, // Pause after executing step
    val note: String = ""
)
