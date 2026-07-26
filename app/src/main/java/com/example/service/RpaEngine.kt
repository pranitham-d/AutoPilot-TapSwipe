package com.example.service

import com.example.data.model.ActionEntity
import com.example.data.model.ActionType
import com.example.data.model.WorkflowWithActions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ExecutionState {
    IDLE, RUNNING, PAUSED, COMPLETED, STOPPED
}

data class SimulatedTapEvent(
    val x: Float,
    val y: Float,
    val type: ActionType,
    val durationMs: Long,
    val timestamp: Long = System.currentTimeMillis()
)

data class EngineStatus(
    val state: ExecutionState = ExecutionState.IDLE,
    val activeWorkflowTitle: String = "",
    val currentStepIndex: Int = -1,
    val totalSteps: Int = 0,
    val currentLoop: Int = 1,
    val maxLoops: Int = 1,
    val speedMultiplier: Float = 1.0f,
    val activeAction: ActionEntity? = null,
    val lastTapEvent: SimulatedTapEvent? = null,
    val statusMessage: String = "Ready"
)

class RpaEngine {

    private val scope = CoroutineScope(Dispatchers.Default)
    private var executionJob: Job? = null

    private val _engineStatus = MutableStateFlow(EngineStatus())
    val engineStatus: StateFlow<EngineStatus> = _engineStatus.asStateFlow()

    fun setSpeedMultiplier(speed: Float) {
        _engineStatus.value = _engineStatus.value.copy(speedMultiplier = speed)
    }

    fun startWorkflow(
        workflowWithActions: WorkflowWithActions,
        onLogResult: ((status: String, stepsCount: Int, durationMs: Long, details: String) -> Unit)? = null
    ) {
        stopWorkflow() // Stop any previous run

        val workflow = workflowWithActions.workflow
        val actions = workflowWithActions.actions.sortedBy { it.stepOrder }

        if (actions.isEmpty()) {
            _engineStatus.value = EngineStatus(
                state = ExecutionState.STOPPED,
                statusMessage = "Workflow has no action steps!"
            )
            return
        }

        val maxLoops = if (workflow.repeatCount == 0) Int.MAX_VALUE else workflow.repeatCount

        _engineStatus.value = EngineStatus(
            state = ExecutionState.RUNNING,
            activeWorkflowTitle = workflow.title,
            currentStepIndex = 0,
            totalSteps = actions.size,
            currentLoop = 1,
            maxLoops = maxLoops,
            speedMultiplier = _engineStatus.value.speedMultiplier,
            statusMessage = "Starting execution..."
        )

        executionJob = scope.launch {
            val startTime = System.currentTimeMillis()
            var executedStepsTotal = 0
            var completedNormally = true

            loopLabel@ for (loop in 1..maxLoops) {
                if (_engineStatus.value.state == ExecutionState.STOPPED) {
                    completedNormally = false
                    break
                }

                _engineStatus.value = _engineStatus.value.copy(
                    currentLoop = loop,
                    statusMessage = "Loop $loop of ${if (maxLoops == Int.MAX_VALUE) "∞" else maxLoops}"
                )

                for ((index, action) in actions.withIndex()) {
                    while (_engineStatus.value.state == ExecutionState.PAUSED) {
                        delay(100L)
                        if (_engineStatus.value.state == ExecutionState.STOPPED) {
                            completedNormally = false
                            break@loopLabel
                        }
                    }

                    if (_engineStatus.value.state == ExecutionState.STOPPED) {
                        completedNormally = false
                        break@loopLabel
                    }

                    val speed = _engineStatus.value.speedMultiplier.coerceAtLeast(0.1f)

                    _engineStatus.value = _engineStatus.value.copy(
                        currentStepIndex = index,
                        activeAction = action,
                        statusMessage = "Step ${index + 1}/${actions.size}: ${action.type.label}",
                        lastTapEvent = SimulatedTapEvent(
                            x = action.x,
                            y = action.y,
                            type = action.type,
                            durationMs = action.durationMs
                        )
                    )

                    // Execute real gesture if accessibility service is active on device
                    val service = AutoClickerAccessibilityService.instance
                    if (service != null) {
                        when (action.type) {
                            ActionType.TAP, ActionType.DOUBLE_TAP -> {
                                service.dispatchTap(
                                    x = action.x,
                                    y = action.y,
                                    durationMs = (action.durationMs / speed).toLong()
                                )
                            }
                            ActionType.LONG_PRESS -> {
                                service.dispatchTap(
                                    x = action.x,
                                    y = action.y,
                                    durationMs = (1000L / speed).toLong()
                                )
                            }
                            ActionType.SWIPE -> {
                                service.dispatchSwipe(
                                    startX = action.x,
                                    startY = action.y,
                                    endX = action.endX,
                                    endY = action.endY,
                                    durationMs = (action.durationMs / speed).toLong()
                                )
                            }
                            ActionType.SYSTEM_BUTTON -> {
                                service.triggerSystemButton(action.systemButtonType)
                            }
                            else -> { /* Simulated for text/app launch/delay */ }
                        }
                    }

                    executedStepsTotal++

                    // Wait step duration
                    val durationDelay = (action.durationMs / speed).toLong()
                    if (durationDelay > 0) {
                        delay(durationDelay)
                    }

                    // Wait step post-delay
                    val postDelay = (action.delayAfterMs / speed).toLong()
                    if (postDelay > 0) {
                        delay(postDelay)
                    }
                }

                // Pause between loops if applicable
                if (loop < maxLoops && workflow.delayBetweenLoopsMs > 0) {
                    val loopDelay = (workflow.delayBetweenLoopsMs / _engineStatus.value.speedMultiplier).toLong()
                    _engineStatus.value = _engineStatus.value.copy(
                        statusMessage = "Waiting ${loopDelay}ms before next loop..."
                    )
                    delay(loopDelay)
                }
            }

            val totalDuration = System.currentTimeMillis() - startTime
            val finalState = if (completedNormally) ExecutionState.COMPLETED else ExecutionState.STOPPED

            _engineStatus.value = _engineStatus.value.copy(
                state = finalState,
                currentStepIndex = -1,
                activeAction = null,
                statusMessage = if (completedNormally) "Execution Completed Successfully!" else "Execution Stopped"
            )

            onLogResult?.invoke(
                if (completedNormally) "SUCCESS" else "STOPPED",
                executedStepsTotal,
                totalDuration,
                "Executed $executedStepsTotal step(s) in $totalDuration ms"
            )
        }
    }

    fun pauseWorkflow() {
        if (_engineStatus.value.state == ExecutionState.RUNNING) {
            _engineStatus.value = _engineStatus.value.copy(
                state = ExecutionState.PAUSED,
                statusMessage = "Execution Paused"
            )
        }
    }

    fun resumeWorkflow() {
        if (_engineStatus.value.state == ExecutionState.PAUSED) {
            _engineStatus.value = _engineStatus.value.copy(
                state = ExecutionState.RUNNING,
                statusMessage = "Resuming Execution..."
            )
        }
    }

    fun stopWorkflow() {
        executionJob?.cancel()
        executionJob = null
        _engineStatus.value = _engineStatus.value.copy(
            state = ExecutionState.STOPPED,
            currentStepIndex = -1,
            activeAction = null,
            statusMessage = "Stopped"
        )
    }
}
