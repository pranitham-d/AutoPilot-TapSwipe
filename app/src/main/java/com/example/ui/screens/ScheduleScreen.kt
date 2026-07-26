package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WorkflowWithActions
import com.example.ui.viewmodel.WorkflowViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    viewModel: WorkflowViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val workflows by viewModel.allWorkflows.collectAsState()
    val scheduledWorkflows by viewModel.scheduledWorkflows.collectAsState()

    var selectedWorkflow by remember { mutableStateOf<WorkflowWithActions?>(null) }
    var calendar by remember { mutableStateOf(Calendar.getInstance()) }

    var isRecurring by remember { mutableStateOf(false) }
    var recurringIntervalHours by remember { mutableStateOf("24") }

    val dateFormat = remember { SimpleDateFormat("EEE, MMM dd yyyy 'at' hh:mm a", Locale.getDefault()) }

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val newCal = Calendar.getInstance().apply {
                    timeInMillis = calendar.timeInMillis
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }
                calendar = newCal
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    val timePickerDialog = remember {
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                val newCal = Calendar.getInstance().apply {
                    timeInMillis = calendar.timeInMillis
                    set(Calendar.HOUR_OF_DAY, hourOfDay)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                }
                calendar = newCal
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RPA Task Scheduler", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
            // Schedule Setup Form
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Schedule New Automation Task", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                        // Select Workflow Dropdown
                        Text("Select Workflow to Schedule", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        if (workflows.isEmpty()) {
                            Text("No saved workflows available.", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                        } else {
                            LazyColumn(modifier = Modifier.heightIn(max = 140.dp)) {
                                items(workflows) { item ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                    ) {
                                        RadioButton(
                                            selected = selectedWorkflow?.workflow?.id == item.workflow.id,
                                            onClick = { selectedWorkflow = item }
                                        )
                                        Text(item.workflow.title, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }

                        Divider()

                        // Date & Time Picker Buttons
                        Text("Execution Date & Time", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { datePickerDialog.show() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Pick Date")
                            }

                            OutlinedButton(
                                onClick = { timePickerDialog.show() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Pick Time")
                            }
                        }

                        Text(
                            text = "Target Time: ${dateFormat.format(calendar.time)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Recurring Switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Repeat Task Automatically", fontWeight = FontWeight.SemiBold)
                                Text("Re-triggers alarm after interval", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = isRecurring, onCheckedChange = { isRecurring = it })
                        }

                        if (isRecurring) {
                            OutlinedTextField(
                                value = recurringIntervalHours,
                                onValueChange = { recurringIntervalHours = it },
                                label = { Text("Repeat Interval (Hours)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Button(
                            onClick = {
                                if (selectedWorkflow == null) {
                                    Toast.makeText(context, "Please select a workflow to schedule!", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                val triggerMs = calendar.timeInMillis
                                if (triggerMs <= System.currentTimeMillis()) {
                                    Toast.makeText(context, "Target time must be in the future!", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }

                                val intervalMs = (recurringIntervalHours.toLongOrNull() ?: 24L) * 3600_000L

                                viewModel.scheduleWorkflowTask(
                                    context = context,
                                    workflowId = selectedWorkflow!!.workflow.id,
                                    triggerTimeMs = triggerMs,
                                    isRecurring = isRecurring,
                                    recurringIntervalMs = intervalMs
                                )

                                Toast.makeText(context, "RPA Task Scheduled Successfully!", Toast.LENGTH_LONG).show()
                            },
                            enabled = selectedWorkflow != null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AlarmOn, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Confirm & Set Schedule")
                        }
                    }
                }
            }

            // Active Scheduled Tasks List
            item {
                Text("Active Scheduled Tasks (${scheduledWorkflows.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            if (scheduledWorkflows.isEmpty()) {
                item {
                    Text("No scheduled tasks currently active.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            items(scheduledWorkflows) { task ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(task.title, fontWeight = FontWeight.Bold)
                            Text("Scheduled: ${dateFormat.format(Date(task.scheduledTimeMs))}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            if (task.isRecurring) {
                                Text("Recurring every ${task.recurringIntervalMs / 3600_000L} hour(s)", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                            }
                        }

                        IconButton(
                            onClick = {
                                viewModel.cancelWorkflowTask(context, task.id)
                                Toast.makeText(context, "Schedule Cancelled", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Default.Cancel, contentDescription = "Cancel Schedule", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}
