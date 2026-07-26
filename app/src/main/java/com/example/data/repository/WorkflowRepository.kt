package com.example.data.repository

import com.example.data.dao.WorkflowDao
import com.example.data.model.ActionEntity
import com.example.data.model.ExecutionLogEntity
import com.example.data.model.WorkflowEntity
import com.example.data.model.WorkflowWithActions
import kotlinx.coroutines.flow.Flow

class WorkflowRepository(private val dao: WorkflowDao) {

    val allWorkflows: Flow<List<WorkflowWithActions>> = dao.getAllWorkflowsWithActions()
    val scheduledWorkflows: Flow<List<WorkflowEntity>> = dao.getScheduledWorkflows()
    val executionLogs: Flow<List<ExecutionLogEntity>> = dao.getAllExecutionLogs()

    fun getWorkflowWithActionsById(id: Long): Flow<WorkflowWithActions?> {
        return dao.getWorkflowWithActionsById(id)
    }

    suspend fun getWorkflowById(id: Long): WorkflowEntity? {
        return dao.getWorkflowById(id)
    }

    suspend fun getActionsForWorkflow(workflowId: Long): List<ActionEntity> {
        return dao.getActionsForWorkflow(workflowId)
    }

    suspend fun saveWorkflow(workflow: WorkflowEntity, actions: List<ActionEntity>): Long {
        return dao.saveWorkflowWithActions(workflow, actions)
    }

    suspend fun deleteWorkflow(id: Long) {
        dao.deleteWorkflowById(id)
    }

    suspend fun updateWorkflowSchedule(id: Long, isScheduled: Boolean, scheduledTimeMs: Long, isRecurring: Boolean, intervalMs: Long) {
        val existing = dao.getWorkflowById(id) ?: return
        val updated = existing.copy(
            isScheduled = isScheduled,
            scheduledTimeMs = scheduledTimeMs,
            isRecurring = isRecurring,
            recurringIntervalMs = intervalMs,
            updatedAt = System.currentTimeMillis()
        )
        dao.updateWorkflow(updated)
    }

    suspend fun addExecutionLog(log: ExecutionLogEntity) {
        dao.insertExecutionLog(log)
    }

    suspend fun clearLogs() {
        dao.clearLogs()
    }
}
