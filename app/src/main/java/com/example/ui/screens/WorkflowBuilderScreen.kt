package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActionEntity
import com.example.data.model.ActionType
import com.example.data.model.WorkflowWithActions
import com.example.ui.components.AddActionDialog
import com.example.ui.viewmodel.WorkflowViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkflowBuilderScreen(
    viewModel: WorkflowViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToCanvas: () -> Unit
) {
    val workflow by viewModel.editingWorkflow.collectAsState()
    val actions by viewModel.editingActions.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingActionIndex by remember { mutableStateOf<Int?>(null) }

    var titleText by remember(workflow) { mutableStateOf(workflow.title) }
    var descText by remember(workflow) { mutableStateOf(workflow.description) }
    var repeatCountText by remember(workflow) { mutableStateOf(workflow.repeatCount.toString()) }
    var loopDelayText by remember(workflow) { mutableStateOf(workflow.delayBetweenLoopsMs.toString()) }
    var categoryText by remember(workflow) { mutableStateOf(workflow.category) }

    if (showAddDialog) {
        AddActionDialog(
            initialAction = editingActionIndex?.let { actions.getOrNull(it) },
            onDismiss = {
                showAddDialog = false
                editingActionIndex = null
            },
            onSaveAction = { action ->
                if (editingActionIndex != null) {
                    viewModel.updateActionInEditing(editingActionIndex!!, action)
                } else {
                    viewModel.addActionToEditing(action)
                }
                showAddDialog = false
                editingActionIndex = null
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RPA Workflow Builder", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            viewModel.updateEditingWorkflowDetails(
                                title = titleText,
                                description = descText,
                                category = categoryText,
                                repeatCount = repeatCountText.toIntOrNull() ?: 1,
                                delayBetweenLoopsMs = loopDelayText.toLongOrNull() ?: 1000L,
                                iconName = workflow.iconName
                            )
                            viewModel.saveCurrentWorkflow { savedId ->
                                onNavigateBack()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                        Spacer(Modifier.width(4.dp))
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.updateEditingWorkflowDetails(
                                title = titleText,
                                description = descText,
                                category = categoryText,
                                repeatCount = repeatCountText.toIntOrNull() ?: 1,
                                delayBetweenLoopsMs = loopDelayText.toLongOrNull() ?: 1000L,
                                iconName = workflow.iconName
                            )
                            viewModel.selectWorkflowForCanvas(
                                WorkflowWithActions(
                                    workflow = workflow.copy(
                                        title = titleText,
                                        description = descText,
                                        category = categoryText,
                                        repeatCount = repeatCountText.toIntOrNull() ?: 1,
                                        delayBetweenLoopsMs = loopDelayText.toLongOrNull() ?: 1000L
                                    ),
                                    actions = actions
                                )
                            )
                            onNavigateToCanvas()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PlayCircle, contentDescription = "Test Canvas")
                        Spacer(Modifier.width(6.dp))
                        Text("Test Canvas")
                    }

                    Button(
                        onClick = {
                            editingActionIndex = null
                            showAddDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Step")
                        Spacer(Modifier.width(6.dp))
                        Text("Add Step")
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Workflow Metadata Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Workflow Properties", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                        OutlinedTextField(
                            value = titleText,
                            onValueChange = { titleText = it },
                            label = { Text("Workflow Name") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = descText,
                            onValueChange = { descText = it },
                            label = { Text("Description") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = repeatCountText,
                                onValueChange = { repeatCountText = it },
                                label = { Text("Loops (0 = ∞)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = loopDelayText,
                                onValueChange = { loopDelayText = it },
                                label = { Text("Loop Delay (ms)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Action Sequence Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Action Sequence (${actions.size} steps)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Drag/Arrow to reorder",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (actions.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.AddTask,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("No Action Steps Added", fontWeight = FontWeight.Bold)
                            Text("Click '+ Add Step' below to add taps, swipes, delays or text actions.", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }

            // Step List
            itemsIndexed(actions) { index, action ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Reorder Arrows
                        Column {
                            IconButton(
                                onClick = { viewModel.moveActionUp(index) },
                                enabled = index > 0,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move Up")
                            }
                            IconButton(
                                onClick = { viewModel.moveActionDown(index) },
                                enabled = index < actions.size - 1,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move Down")
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        // Step Badge Number
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        // Action Summary
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = action.note.ifEmpty { action.type.label },
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = when (action.type) {
                                    ActionType.TAP, ActionType.DOUBLE_TAP, ActionType.LONG_PRESS ->
                                        "Pos: (${(action.x * 100).toInt()}%, ${(action.y * 100).toInt()}%) | Duration: ${action.durationMs}ms"
                                    ActionType.SWIPE ->
                                        "From: (${(action.x * 100).toInt()}%, ${(action.y * 100).toInt()}%) → (${(action.endX * 100).toInt()}%, ${(action.endY * 100).toInt()}%)"
                                    ActionType.TEXT_INPUT ->
                                        "Input: \"${action.textContent}\""
                                    ActionType.LAUNCH_APP ->
                                        "Launch: ${action.targetPackage}"
                                    ActionType.SYSTEM_BUTTON ->
                                        "Button: ${action.systemButtonType}"
                                    else -> "Delay: ${action.durationMs}ms"
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Post-Delay: ${action.delayAfterMs}ms",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Edit / Delete Buttons
                        IconButton(
                            onClick = {
                                editingActionIndex = index
                                showAddDialog = true
                            }
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Step", tint = MaterialTheme.colorScheme.primary)
                        }

                        IconButton(
                            onClick = { viewModel.removeActionFromEditing(index) }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Step", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}
