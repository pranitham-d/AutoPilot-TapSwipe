package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.ActionEntity
import com.example.data.model.ExecutionLogEntity
import com.example.data.model.WorkflowEntity
import com.example.data.model.WorkflowWithActions
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkflowDao {

    @Transaction
    @Query("SELECT * FROM workflows ORDER BY updatedAt DESC")
    fun getAllWorkflowsWithActions(): Flow<List<WorkflowWithActions>>

    @Transaction
    @Query("SELECT * FROM workflows WHERE id = :id")
    fun getWorkflowWithActionsById(id: Long): Flow<WorkflowWithActions?>

    @Query("SELECT * FROM workflows WHERE isScheduled = 1")
    fun getScheduledWorkflows(): Flow<List<WorkflowEntity>>

    @Query("SELECT * FROM workflows WHERE id = :id")
    suspend fun getWorkflowById(id: Long): WorkflowEntity?

    @Query("SELECT * FROM actions WHERE workflowId = :workflowId ORDER BY stepOrder ASC")
    suspend fun getActionsForWorkflow(workflowId: Long): List<ActionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflow(workflow: WorkflowEntity): Long

    @Update
    suspend fun updateWorkflow(workflow: WorkflowEntity)

    @Query("DELETE FROM workflows WHERE id = :id")
    suspend fun deleteWorkflowById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActions(actions: List<ActionEntity>)

    @Query("DELETE FROM actions WHERE workflowId = :workflowId")
    suspend fun deleteActionsForWorkflow(workflowId: Long)

    @Transaction
    suspend fun saveWorkflowWithActions(workflow: WorkflowEntity, actions: List<ActionEntity>): Long {
        val workflowId = if (workflow.id == 0L) {
            insertWorkflow(workflow)
        } else {
            updateWorkflow(workflow)
            workflow.id
        }
        deleteActionsForWorkflow(workflowId)
        val updatedActions = actions.mapIndexed { index, action ->
            action.copy(workflowId = workflowId, stepOrder = index)
        }
        insertActions(updatedActions)
        return workflowId
    }

    // Execution Logs
    @Query("SELECT * FROM execution_logs ORDER BY timestamp DESC LIMIT 50")
    fun getAllExecutionLogs(): Flow<List<ExecutionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExecutionLog(log: ExecutionLogEntity)

    @Query("DELETE FROM execution_logs")
    suspend fun clearLogs()
}
