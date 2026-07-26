package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActionEntity
import com.example.data.model.ActionType
import com.example.data.model.WorkflowWithActions
import com.example.service.ExecutionState
import com.example.service.SimulatedTapEvent
import com.example.ui.components.FloatingOverlaySimulator
import com.example.ui.viewmodel.WorkflowViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CanvasSimulatorScreen(
    viewModel: WorkflowViewModel,
    onNavigateBack: () -> Unit
) {
    val selectedWorkflow by viewModel.selectedWorkflowForCanvas.collectAsState()
    val engineStatus by viewModel.engineStatus.collectAsState()

    var activeActions by remember(selectedWorkflow) {
        mutableStateOf(selectedWorkflow?.actions?.sortedBy { it.stepOrder } ?: emptyList())
    }

    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
    var showLogsDrawer by remember { mutableStateOf(false) }

    // Pulsing Ripple Animation for active execution tap
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = selectedWorkflow?.workflow?.title ?: "RPA Canvas Simulator",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Interactive Target Canvas & Live Gesture Preview",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showLogsDrawer = !showLogsDrawer }) {
                        Icon(Icons.Default.Terminal, contentDescription = "Toggle Logs")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Status Banner
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = when (engineStatus.state) {
                            ExecutionState.RUNNING -> MaterialTheme.colorScheme.primaryContainer
                            ExecutionState.PAUSED -> MaterialTheme.colorScheme.secondaryContainer
                            ExecutionState.COMPLETED -> MaterialTheme.colorScheme.tertiaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                progress = {
                                    if (engineStatus.totalSteps > 0 && engineStatus.currentStepIndex >= 0) {
                                        (engineStatus.currentStepIndex + 1).toFloat() / engineStatus.totalSteps.toFloat()
                                    } else 0f
                                },
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 3.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = engineStatus.statusMessage,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Loop ${engineStatus.currentLoop} / ${if (engineStatus.maxLoops == Int.MAX_VALUE) "∞" else engineStatus.maxLoops} | Speed: ${engineStatus.speedMultiplier}x",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        AssistChip(
                            onClick = {},
                            label = { Text(engineStatus.state.name, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Simulated Phone Canvas Screen Frame
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFF020617)) // Deep Phone Screen Canvas
                        .border(
                            4.dp,
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary
                                )
                            ),
                            RoundedCornerShape(28.dp)
                        )
                        .onGloballyPositioned { coordinates ->
                            canvasSize = coordinates.size
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                // Tap on canvas to add new target point
                                val relX = (offset.x / canvasSize.width).coerceIn(0f, 1f)
                                val relY = (offset.y / canvasSize.height).coerceIn(0f, 1f)

                                val newAction = ActionEntity(
                                    stepOrder = activeActions.size,
                                    workflowId = selectedWorkflow?.workflow?.id ?: 0,
                                    type = ActionType.TAP,
                                    x = relX,
                                    y = relY,
                                    note = "Target #${activeActions.size + 1}"
                                )
                                activeActions = activeActions + newAction
                            }
                        }
                ) {
                    // Simulated App UI Mockup Canvas Content
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Mock Status Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("9:41 AM", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Wifi, contentDescription = null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(12.dp))
                                Icon(Icons.Default.BatteryFull, contentDescription = null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(12.dp))
                            }
                        }

                        // Mock Target App UI elements
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.TouchApp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(4.dp))
                                Text("RPA Automation Canvas", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Tap anywhere on screen to drop target pins", color = Color.Gray, fontSize = 11.sp)
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF334155)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(70.dp)
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Button A", color = Color.White, fontSize = 12.sp)
                                }
                            }
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF334155)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(70.dp)
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Button B", color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }

                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Main Action Target")
                        }
                    }

                    // Draw Gesture Paths (Swipe arrows)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        activeActions.forEach { action ->
                            if (action.type == ActionType.SWIPE) {
                                val startX = action.x * size.width
                                val startY = action.y * size.height
                                val endX = action.endX * size.width
                                val endY = action.endY * size.height

                                drawLine(
                                    color = Color(0xFFF43F5E),
                                    start = Offset(startX, startY),
                                    end = Offset(endX, endY),
                                    strokeWidth = 6f
                                )
                                drawCircle(
                                    color = Color(0xFFF43F5E),
                                    radius = 12f,
                                    center = Offset(startX, startY)
                                )
                            }
                        }
                    }

                    // Draggable Target Pins for each action
                    activeActions.forEachIndexed { index, action ->
                        val pxX = action.x * canvasSize.width
                        val pxY = action.y * canvasSize.height
                        val isActive = engineStatus.currentStepIndex == index && engineStatus.state == ExecutionState.RUNNING

                        Box(
                            modifier = Modifier
                                .offset { IntOffset((pxX - 24.dp.toPx()).roundToInt(), (pxY - 24.dp.toPx()).roundToInt()) }
                                .size(48.dp)
                                .pointerInput(action.id, canvasSize) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        val newX = ((pxX + dragAmount.x) / canvasSize.width).coerceIn(0f, 1f)
                                        val newY = ((pxY + dragAmount.y) / canvasSize.height).coerceIn(0f, 1f)

                                        val updatedList = activeActions.toMutableList()
                                        updatedList[index] = action.copy(x = newX, y = newY)
                                        activeActions = updatedList
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            // Pulsing animation if active
                            if (isActive) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp * pulseScale)
                                        .background(
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = pulseAlpha * 0.6f),
                                            shape = CircleShape
                                        )
                                )
                            }

                            // Pin Marker Badge
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isActive) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.secondary
                                    )
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // Floating Overlay Widget Controller over Canvas
                    FloatingOverlaySimulator(
                        executionState = engineStatus.state,
                        activeWorkflowTitle = selectedWorkflow?.workflow?.title ?: "",
                        speedMultiplier = engineStatus.speedMultiplier,
                        onPlay = {
                            if (selectedWorkflow != null) {
                                viewModel.runEngineOnWorkflow(selectedWorkflow!!.copy(actions = activeActions))
                            }
                        },
                        onPause = { viewModel.pauseEngine() },
                        onStop = { viewModel.stopEngine() },
                        onAddTargetPin = {
                            val newAction = ActionEntity(
                                stepOrder = activeActions.size,
                                workflowId = selectedWorkflow?.workflow?.id ?: 0,
                                type = ActionType.TAP,
                                x = 0.5f,
                                y = 0.5f,
                                note = "Target #${activeActions.size + 1}"
                            )
                            activeActions = activeActions + newAction
                        },
                        onRemoveTargetPin = {
                            if (activeActions.isNotEmpty()) {
                                activeActions = activeActions.dropLast(1)
                            }
                        },
                        onSpeedChange = { spd -> viewModel.setEngineSpeed(spd) },
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                }
            }

            // Bottom Console Drawer / Logs
            if (showLogsDrawer) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .align(Alignment.BottomCenter),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    tonalElevation = 8.dp
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Execution Console Logs", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            IconButton(onClick = { showLogsDrawer = false }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            item {
                                Text(
                                    "Status: ${engineStatus.statusMessage}",
                                    fontSize = 12.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            items(activeActions) { action ->
                                Text(
                                    "Step ${action.stepOrder + 1}: ${action.type.label} at (${(action.x * 100).toInt()}%, ${(action.y * 100).toInt()}%) - ${action.note}",
                                    fontSize = 11.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
