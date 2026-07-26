package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WorkflowWithActions
import com.example.service.AutoClickerAccessibilityService
import com.example.ui.viewmodel.WorkflowViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: WorkflowViewModel,
    onNavigateToBuilder: () -> Unit,
    onNavigateToCanvas: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateToTemplates: () -> Unit,
    onNavigateToLogs: () -> Unit,
    onNavigateToPermissions: () -> Unit
) {
    val context = LocalContext.current
    val workflows by viewModel.allWorkflows.collectAsState()
    val scheduledWorkflows by viewModel.scheduledWorkflows.collectAsState()
    val executionLogs by viewModel.executionLogs.collectAsState()

    val isAccessibilityActive = AutoClickerAccessibilityService.isServiceEnabled()
    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import RPA Workflow JSON") },
            text = {
                OutlinedTextField(
                    value = importJsonText,
                    onValueChange = { importJsonText = it },
                    label = { Text("Paste Workflow JSON String") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.importWorkflowFromJson(
                            jsonString = importJsonText,
                            onSuccess = {
                                showImportDialog = false
                                Toast.makeText(context, "Workflow Imported Successfully!", Toast.LENGTH_SHORT).show()
                            },
                            onError = { err ->
                                Toast.makeText(context, "Import Error: $err", Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                ) {
                    Text("Import")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.PrecisionManufacturing,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AutoPilot - Tap & Swipe",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1
                            )
                            Text(
                                text = "By Pranitham Devarakonda",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToPermissions) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                Icons.Default.AdminPanelSettings,
                                contentDescription = "Permissions",
                                tint = if (isAccessibilityActive) MaterialTheme.colorScheme.primary else Color(0xFFF59E0B)
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isAccessibilityActive) Color(0xFF10B981) else Color(0xFFF59E0B))
                            )
                        }
                    }
                    IconButton(onClick = { showImportDialog = true }) {
                        Icon(Icons.Default.FileDownload, contentDescription = "Import JSON")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stats Hero Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatItem("Workflows", "${workflows.size}", Icons.Default.AccountTree)
                        Divider(modifier = Modifier.height(32.dp).width(1.dp))
                        StatItem("Scheduled", "${scheduledWorkflows.size}", Icons.Default.Schedule)
                        Divider(modifier = Modifier.height(32.dp).width(1.dp))
                        StatItem("Runs Logged", "${executionLogs.size}", Icons.Default.History)
                    }
                }
            }

            // Quick Actions Grid
            item {
                Text("Quick Actions", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionButton(
                        title = "New Workflow",
                        icon = Icons.Default.AddCircle,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            viewModel.prepareNewWorkflow()
                            onNavigateToBuilder()
                        }
                    )
                    QuickActionButton(
                        title = "Templates",
                        icon = Icons.Default.AutoAwesome,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToTemplates
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionButton(
                        title = "Scheduler",
                        icon = Icons.Default.Event,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToSchedule
                    )
                    QuickActionButton(
                        title = "Logs & History",
                        icon = Icons.Default.ReceiptLong,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToLogs
                    )
                }
            }

            // Saved Workflows Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Saved Workflows (${workflows.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    TextButton(onClick = {
                        viewModel.prepareNewWorkflow()
                        onNavigateToBuilder()
                    }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Create")
                    }
                }
            }

            if (workflows.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(12.dp))
                            Text("No Workflows Created Yet", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("Create a custom workflow or choose a pre-built template to start automating.", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }

            // Workflow List Items
            items(workflows) { item ->
                WorkflowCard(
                    workflowWithActions = item,
                    onRunCanvas = {
                        viewModel.selectWorkflowForCanvas(item)
                        onNavigateToCanvas()
                    },
                    onEdit = {
                        viewModel.loadWorkflowForEdit(item)
                        onNavigateToBuilder()
                    },
                    onSchedule = onNavigateToSchedule,
                    onExportJson = {
                        val json = viewModel.exportWorkflowToJson(item)
                        Toast.makeText(context, "Exported JSON copied!\n$json", Toast.LENGTH_LONG).show()
                    },
                    onDelete = { viewModel.deleteWorkflow(item.workflow.id) }
                )
            }

            // Developer & Contact Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Code,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("Developer", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Pranitham Devarakonda", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }

                            Button(
                                onClick = {
                                    try {
                                        val intent = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
                                            data = android.net.Uri.parse("mailto:ailoginsetup@gmail.com")
                                            putExtra(android.content.Intent.EXTRA_SUBJECT, "AutoPilot - Tap & Swipe Feedback / Query")
                                        }
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Contact: ailoginsetup@gmail.com", Toast.LENGTH_LONG).show()
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Email, contentDescription = "Email", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Contact Me", fontSize = 12.sp)
                            }
                        }

                        Text(
                            text = "AutoPilot - Tap & Swipe | Support: ailoginsetup@gmail.com",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun QuickActionButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.height(56.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Icon(icon, contentDescription = title, tint = color)
            Spacer(Modifier.width(8.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun WorkflowCard(
    workflowWithActions: WorkflowWithActions,
    onRunCanvas: () -> Unit,
    onEdit: () -> Unit,
    onSchedule: () -> Unit,
    onExportJson: () -> Unit,
    onDelete: () -> Unit
) {
    val workflow = workflowWithActions.workflow
    val actions = workflowWithActions.actions

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(workflow.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${actions.size} Action Steps | Loops: ${if (workflow.repeatCount == 0) "∞" else workflow.repeatCount}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                AssistChip(
                    onClick = {},
                    label = { Text(workflow.category, fontSize = 10.sp) }
                )
            }

            if (workflow.description.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(workflow.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(Modifier.height(12.dp))

            // Action buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onRunCanvas,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Run", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Canvas", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = onEdit,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit", fontSize = 12.sp)
                    }
                }

                Row {
                    IconButton(onClick = onSchedule) {
                        Icon(Icons.Default.Schedule, contentDescription = "Schedule", tint = if (workflow.isScheduled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onExportJson) {
                        Icon(Icons.Default.IosShare, contentDescription = "Export JSON", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
