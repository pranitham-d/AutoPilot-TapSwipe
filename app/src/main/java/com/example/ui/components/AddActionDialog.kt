package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActionEntity
import com.example.data.model.ActionType

@Composable
fun AddActionDialog(
    initialAction: ActionEntity? = null,
    onDismiss: () -> Unit,
    onSaveAction: (ActionEntity) -> Unit
) {
    var selectedType by remember { mutableStateOf(initialAction?.type ?: ActionType.TAP) }
    var xPercent by remember { mutableStateOf((initialAction?.x ?: 0.5f) * 100f) }
    var yPercent by remember { mutableStateOf((initialAction?.y ?: 0.5f) * 100f) }
    var endXPercent by remember { mutableStateOf((initialAction?.endX ?: 0.5f) * 100f) }
    var endYPercent by remember { mutableStateOf((initialAction?.endY ?: 0.2f) * 100f) }
    var durationMsText by remember { mutableStateOf((initialAction?.durationMs ?: 100L).toString()) }
    var delayAfterMsText by remember { mutableStateOf((initialAction?.delayAfterMs ?: 500L).toString()) }
    var textContent by remember { mutableStateOf(initialAction?.textContent ?: "") }
    var targetPackage by remember { mutableStateOf(initialAction?.targetPackage ?: "") }
    var systemButtonType by remember { mutableStateOf(initialAction?.systemButtonType ?: "BACK") }
    var note by remember { mutableStateOf(initialAction?.note ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialAction != null) "Edit RPA Action Step" else "Add RPA Action Step",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Action Type Selector Grid
                item {
                    Text("Select Action Type", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ActionTypeChip(ActionType.TAP, Icons.Default.TouchApp, selectedType == ActionType.TAP, Modifier.weight(1f)) { selectedType = ActionType.TAP }
                            ActionTypeChip(ActionType.DOUBLE_TAP, Icons.Default.DoneAll, selectedType == ActionType.DOUBLE_TAP, Modifier.weight(1f)) { selectedType = ActionType.DOUBLE_TAP }
                            ActionTypeChip(ActionType.LONG_PRESS, Icons.Default.PanTool, selectedType == ActionType.LONG_PRESS, Modifier.weight(1f)) { selectedType = ActionType.LONG_PRESS }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ActionTypeChip(ActionType.SWIPE, Icons.Default.Swipe, selectedType == ActionType.SWIPE, Modifier.weight(1f)) { selectedType = ActionType.SWIPE }
                            ActionTypeChip(ActionType.DELAY, Icons.Default.Timer, selectedType == ActionType.DELAY, Modifier.weight(1f)) { selectedType = ActionType.DELAY }
                            ActionTypeChip(ActionType.TEXT_INPUT, Icons.Default.Keyboard, selectedType == ActionType.TEXT_INPUT, Modifier.weight(1f)) { selectedType = ActionType.TEXT_INPUT }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ActionTypeChip(ActionType.LAUNCH_APP, Icons.Default.Launch, selectedType == ActionType.LAUNCH_APP, Modifier.weight(1f)) { selectedType = ActionType.LAUNCH_APP }
                            ActionTypeChip(ActionType.SYSTEM_BUTTON, Icons.Default.SmartButton, selectedType == ActionType.SYSTEM_BUTTON, Modifier.weight(1f)) { selectedType = ActionType.SYSTEM_BUTTON }
                        }
                    }
                }

                // Coordinate Sliders for Tap / Swipe / Long Press
                if (selectedType in listOf(ActionType.TAP, ActionType.DOUBLE_TAP, ActionType.LONG_PRESS, ActionType.SWIPE, ActionType.TEXT_INPUT)) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("Target Location on Canvas (X, Y)", fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(4.dp))
                                Text("X Position: ${xPercent.toInt()}% across screen")
                                Slider(
                                    value = xPercent,
                                    onValueChange = { xPercent = it },
                                    valueRange = 0f..100f
                                )
                                Text("Y Position: ${yPercent.toInt()}% down screen")
                                Slider(
                                    value = yPercent,
                                    onValueChange = { yPercent = it },
                                    valueRange = 0f..100f
                                )
                            }
                        }
                    }
                }

                // Swipe specific End Coordinates
                if (selectedType == ActionType.SWIPE) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("Swipe End Location (X, Y)", fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(4.dp))
                                Text("End X: ${endXPercent.toInt()}%")
                                Slider(value = endXPercent, onValueChange = { endXPercent = it }, valueRange = 0f..100f)
                                Text("End Y: ${endYPercent.toInt()}%")
                                Slider(value = endYPercent, onValueChange = { endYPercent = it }, valueRange = 0f..100f)
                            }
                        }
                    }
                }

                // Action Specific Inputs
                if (selectedType == ActionType.TEXT_INPUT) {
                    item {
                        OutlinedTextField(
                            value = textContent,
                            onValueChange = { textContent = it },
                            label = { Text("Text to Input / Paste") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (selectedType == ActionType.LAUNCH_APP) {
                    item {
                        OutlinedTextField(
                            value = targetPackage,
                            onValueChange = { targetPackage = it },
                            label = { Text("App Package Name (e.g., com.example.app)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (selectedType == ActionType.SYSTEM_BUTTON) {
                    item {
                        Text("System Key", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                            FilterChip(selected = systemButtonType == "BACK", onClick = { systemButtonType = "BACK" }, label = { Text("Back") })
                            FilterChip(selected = systemButtonType == "HOME", onClick = { systemButtonType = "HOME" }, label = { Text("Home") })
                            FilterChip(selected = systemButtonType == "RECENTS", onClick = { systemButtonType = "RECENTS" }, label = { Text("Recents") })
                        }
                    }
                }

                // Duration & Post-Delay Inputs
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = durationMsText,
                            onValueChange = { durationMsText = it },
                            label = { Text("Hold/Swipe Duration (ms)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = delayAfterMsText,
                            onValueChange = { delayAfterMsText = it },
                            label = { Text("Delay After Step (ms)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Note / Label
                item {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note / Step Label (Optional)") },
                        placeholder = { Text("e.g., Tap Add to Cart button") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val duration = durationMsText.toLongOrNull() ?: 100L
                    val delayAfter = delayAfterMsText.toLongOrNull() ?: 500L
                    val action = (initialAction ?: ActionEntity(stepOrder = 0, workflowId = 0, type = selectedType)).copy(
                        type = selectedType,
                        x = xPercent / 100f,
                        y = yPercent / 100f,
                        endX = endXPercent / 100f,
                        endY = endYPercent / 100f,
                        durationMs = duration,
                        delayAfterMs = delayAfter,
                        textContent = textContent,
                        targetPackage = targetPackage,
                        systemButtonType = systemButtonType,
                        note = note.ifEmpty { "${selectedType.label} Step" }
                    )
                    onSaveAction(action)
                }
            ) {
                Text(if (initialAction != null) "Update Step" else "Add Step")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ActionTypeChip(
    type: ActionType,
    icon: ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        selected = isSelected,
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.height(48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Icon(icon, contentDescription = type.label, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(type.label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
        }
    }
}
