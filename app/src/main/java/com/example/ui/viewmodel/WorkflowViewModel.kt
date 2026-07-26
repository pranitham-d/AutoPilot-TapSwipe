package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.ActionEntity
import com.example.data.model.ActionType
import com.example.data.model.ExecutionLogEntity
import com.example.data.model.WorkflowEntity
import com.example.data.model.WorkflowWithActions
import com.example.data.preset.PrebuiltTemplates
import com.example.data.preset.RpaTemplate
import com.example.data.repository.WorkflowRepository
import com.example.service.EngineStatus
import com.example.service.RpaEngine
import com.example.service.RpaSchedulerHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class WorkflowViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WorkflowRepository
    val rpaEngine = RpaEngine()

    val allWorkflows: StateFlow<List<WorkflowWithActions>>
    val scheduledWorkflows: StateFlow<List<WorkflowEntity>>
    val executionLogs: StateFlow<List<ExecutionLogEntity>>
    val engineStatus: StateFlow<EngineStatus> = rpaEngine.engineStatus

    // Active workflow builder state
    private val _editingWorkflow = MutableStateFlow<WorkflowEntity>(
        WorkflowEntity(title = "New RPA Workflow", description = "Custom action sequence")
    )
    val editingWorkflow: StateFlow<WorkflowEntity> = _editingWorkflow.asStateFlow()

    private val _editingActions = MutableStateFlow<List<ActionEntity>>(emptyList())
    val editingActions: StateFlow<List<ActionEntity>> = _editingActions.asStateFlow()

    private val _selectedWorkflowForCanvas = MutableStateFlow<WorkflowWithActions?>(null)
    val selectedWorkflowForCanvas: StateFlow<WorkflowWithActions?> = _selectedWorkflowForCanvas.asStateFlow()

    init {
        val dao = AppDatabase.getDatabase(application).workflowDao()
        repository = WorkflowRepository(dao)

        allWorkflows = repository.allWorkflows.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        scheduledWorkflows = repository.scheduledWorkflows.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        executionLogs = repository.executionLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed default templates if database is empty on first launch
        viewModelScope.launch {
            repository.allWorkflows.collect { list ->
                if (list.isEmpty()) {
                    PrebuiltTemplates.templates.forEach { template ->
                        repository.saveWorkflow(template.workflow, template.actions)
                    }
                }
            }
        }
    }

    fun prepareNewWorkflow() {
        _editingWorkflow.value = WorkflowEntity(
            title = "New RPA Workflow",
            description = "Custom auto clicker automation sequence",
            category = "General"
        )
        _editingActions.value = listOf(
            ActionEntity(
                stepOrder = 0,
                workflowId = 0,
                type = ActionType.TAP,
                x = 0.5f,
                y = 0.5f,
                durationMs = 50L,
                delayAfterMs = 500L,
                note = "Tap Center Target #1"
            )
        )
    }

    fun loadWorkflowForEdit(workflowWithActions: WorkflowWithActions) {
        _editingWorkflow.value = workflowWithActions.workflow
        _editingActions.value = workflowWithActions.actions.sortedBy { it.stepOrder }
    }

    fun loadTemplateIntoBuilder(template: RpaTemplate) {
        _editingWorkflow.value = template.workflow.copy(id = 0, title = "${template.title} (Custom)")
        _editingActions.value = template.actions.map { it.copy(id = 0, workflowId = 0) }
    }

    fun updateEditingWorkflowDetails(
        title: String,
        description: String,
        category: String,
        repeatCount: Int,
        delayBetweenLoopsMs: Long,
        iconName: String
    ) {
        _editingWorkflow.value = _editingWorkflow.value.copy(
            title = title,
            description = description,
            category = category,
            repeatCount = repeatCount,
            delayBetweenLoopsMs = delayBetweenLoopsMs,
            iconName = iconName
        )
    }

    fun addActionToEditing(action: ActionEntity) {
        val current = _editingActions.value.toMutableList()
        val newAction = action.copy(stepOrder = current.size)
        current.add(newAction)
        _editingActions.value = current
    }

    fun updateActionInEditing(index: Int, action: ActionEntity) {
        val current = _editingActions.value.toMutableList()
        if (index in current.indices) {
            current[index] = action
            _editingActions.value = current
        }
    }

    fun removeActionFromEditing(index: Int) {
        val current = _editingActions.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            // Re-index step orders
            _editingActions.value = current.mapIndexed { idx, item -> item.copy(stepOrder = idx) }
        }
    }

    fun moveActionUp(index: Int) {
        if (index <= 0) return
        val current = _editingActions.value.toMutableList()
        val item = current.removeAt(index)
        current.add(index - 1, item)
        _editingActions.value = current.mapIndexed { idx, it -> it.copy(stepOrder = idx) }
    }

    fun moveActionDown(index: Int) {
        val current = _editingActions.value.toMutableList()
        if (index >= current.size - 1) return
        val item = current.removeAt(index)
        current.add(index + 1, item)
        _editingActions.value = current.mapIndexed { idx, it -> it.copy(stepOrder = idx) }
    }

    fun saveCurrentWorkflow(onSuccess: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val savedId = repository.saveWorkflow(
                workflow = _editingWorkflow.value,
                actions = _editingActions.value
            )
            onSuccess(savedId)
        }
    }

    fun deleteWorkflow(id: Long) {
        viewModelScope.launch {
            repository.deleteWorkflow(id)
        }
    }

    fun selectWorkflowForCanvas(workflowWithActions: WorkflowWithActions) {
        _selectedWorkflowForCanvas.value = workflowWithActions
    }

    fun runEngineOnWorkflow(workflowWithActions: WorkflowWithActions) {
        _selectedWorkflowForCanvas.value = workflowWithActions
        rpaEngine.startWorkflow(workflowWithActions) { status, steps, duration, details ->
            viewModelScope.launch {
                repository.addExecutionLog(
                    ExecutionLogEntity(
                        workflowId = workflowWithActions.workflow.id,
                        workflowTitle = workflowWithActions.workflow.title,
                        status = status,
                        totalStepsExecuted = steps,
                        totalDurationMs = duration,
                        details = details
                    )
                )
            }
        }
    }

    fun pauseEngine() = rpaEngine.pauseWorkflow()
    fun resumeEngine() = rpaEngine.resumeWorkflow()
    fun stopEngine() = rpaEngine.stopWorkflow()
    fun setEngineSpeed(speed: Float) = rpaEngine.setSpeedMultiplier(speed)

    // Schedule task functions
    fun scheduleWorkflowTask(
        context: Context,
        workflowId: Long,
        triggerTimeMs: Long,
        isRecurring: Boolean,
        recurringIntervalMs: Long
    ) {
        viewModelScope.launch {
            repository.updateWorkflowSchedule(
                id = workflowId,
                isScheduled = true,
                scheduledTimeMs = triggerTimeMs,
                isRecurring = isRecurring,
                intervalMs = recurringIntervalMs
            )
            RpaSchedulerHelper.scheduleWorkflow(context, workflowId, triggerTimeMs)
        }
    }

    fun cancelWorkflowTask(context: Context, workflowId: Long) {
        viewModelScope.launch {
            repository.updateWorkflowSchedule(
                id = workflowId,
                isScheduled = false,
                scheduledTimeMs = 0L,
                isRecurring = false,
                intervalMs = 0L
            )
            RpaSchedulerHelper.cancelSchedule(context, workflowId)
        }
    }

    fun clearExecutionLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }

    // Export/Import JSON for workflow sharing
    fun exportWorkflowToJson(workflowWithActions: WorkflowWithActions): String {
        val root = JSONObject()
        val wfObj = JSONObject().apply {
            put("title", workflowWithActions.workflow.title)
            put("description", workflowWithActions.workflow.description)
            put("category", workflowWithActions.workflow.category)
            put("repeatCount", workflowWithActions.workflow.repeatCount)
            put("delayBetweenLoopsMs", workflowWithActions.workflow.delayBetweenLoopsMs)
            put("iconName", workflowWithActions.workflow.iconName)
        }
        root.put("workflow", wfObj)

        val actionsArray = JSONArray()
        workflowWithActions.actions.forEach { action ->
            val actObj = JSONObject().apply {
                put("type", action.type.name)
                put("x", action.x)
                put("y", action.y)
                put("endX", action.endX)
                put("endY", action.endY)
                put("durationMs", action.durationMs)
                put("textContent", action.textContent)
                put("targetPackage", action.targetPackage)
                put("systemButtonType", action.systemButtonType)
                put("delayAfterMs", action.delayAfterMs)
                put("note", action.note)
            }
            actionsArray.put(actObj)
        }
        root.put("actions", actionsArray)

        return root.toString(2)
    }

    fun importWorkflowFromJson(jsonString: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        try {
            val root = JSONObject(jsonString)
            val wfObj = root.getJSONObject("workflow")
            val actionsArr = root.getJSONArray("actions")

            val importedWorkflow = WorkflowEntity(
                title = wfObj.optString("title", "Imported Workflow"),
                description = wfObj.optString("description", "Imported via JSON"),
                category = wfObj.optString("category", "General"),
                repeatCount = wfObj.optInt("repeatCount", 1),
                delayBetweenLoopsMs = wfObj.optLong("delayBetweenLoopsMs", 1000L),
                iconName = wfObj.optString("iconName", "download")
            )

            val importedActions = mutableListOf<ActionEntity>()
            for (i in 0 until actionsArr.length()) {
                val actObj = actionsArr.getJSONObject(i)
                importedActions.add(
                    ActionEntity(
                        stepOrder = i,
                        workflowId = 0,
                        type = ActionType.fromString(actObj.optString("type", "TAP")),
                        x = actObj.optDouble("x", 0.5).toFloat(),
                        y = actObj.optDouble("y", 0.5).toFloat(),
                        endX = actObj.optDouble("endX", 0.5).toFloat(),
                        endY = actObj.optDouble("endY", 0.2).toFloat(),
                        durationMs = actObj.optLong("durationMs", 100L),
                        textContent = actObj.optString("textContent", ""),
                        targetPackage = actObj.optString("targetPackage", ""),
                        systemButtonType = actObj.optString("systemButtonType", "BACK"),
                        delayAfterMs = actObj.optLong("delayAfterMs", 500L),
                        note = actObj.optString("note", "")
                    )
                )
            }

            viewModelScope.launch {
                repository.saveWorkflow(importedWorkflow, importedActions)
                onSuccess()
            }
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "Invalid RPA Workflow JSON format")
        }
    }
}
