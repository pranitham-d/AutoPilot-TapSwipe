package com.example.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class WorkflowWithActions(
    @Embedded val workflow: WorkflowEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "workflowId"
    )
    val actions: List<ActionEntity>
)
