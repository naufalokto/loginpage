package com.example.kotlinapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kotlinapp.data.Task
import com.example.kotlinapp.viewmodel.TaskViewModel

@Composable
fun SimpleTaskScreen(
    onNavigateBack: () -> Unit,
    viewModel: TaskViewModel = viewModel()
) {
    val tasks by viewModel.tasks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    // State untuk form
    var taskName by remember { mutableStateOf("") }
    var showCompletedTasks by remember { mutableStateOf(false) }
    
    // Filter tasks berdasarkan status dengan debug
    val pendingTasks = tasks.filter { !it.isCompleted }
    val completedTasks = tasks.filter { it.isCompleted }
    
    // Debug logging
    LaunchedEffect(tasks) {
        println("DEBUG: Total tasks: ${tasks.size}")
        println("DEBUG: Pending tasks: ${pendingTasks.size}")
        println("DEBUG: Completed tasks: ${completedTasks.size}")
        tasks.forEach { task ->
            println("DEBUG: Task '${task.name}' - completed: ${task.isCompleted}")
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Task Management",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Row {
                // Toggle untuk melihat completed tasks
                IconButton(onClick = { showCompletedTasks = !showCompletedTasks }) {
                    Icon(
                        if (showCompletedTasks) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                        contentDescription = if (showCompletedTasks) "Show Pending" else "Show Completed"
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Error Display
        error?.let { errorMessage ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        // Form untuk menambah task
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Tambah Kegiatan Baru",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = taskName,
                    onValueChange = { taskName = it },
                    label = { Text("Nama Kegiatan") },
                    placeholder = { Text("Masukkan nama kegiatan...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Button(
                    onClick = {
                        if (taskName.isNotEmpty()) {
                            val currentDate = java.text.SimpleDateFormat("dd:MM:yyyy - HH:mm", java.util.Locale.getDefault())
                                .format(java.util.Date())
                            viewModel.addTask(taskName, currentDate)
                            taskName = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = taskName.isNotEmpty()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tambah Kegiatan")
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Tab untuk Pending/Completed
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = !showCompletedTasks,
                onClick = { showCompletedTasks = false },
                modifier = Modifier.weight(1f)
            ) {
                Text("Pending (${pendingTasks.size})")
            }
            
            Tab(
                selected = showCompletedTasks,
                onClick = { showCompletedTasks = true },
                modifier = Modifier.weight(1f)
            ) {
                Text("Completed (${completedTasks.size})")
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Task List
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val tasksToShow = if (showCompletedTasks) completedTasks else pendingTasks
            
            if (tasksToShow.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            if (showCompletedTasks) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (showCompletedTasks) "Belum ada kegiatan yang selesai" else "Belum ada kegiatan pending",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tasksToShow) { task ->
                        TaskCard(
                            task = task,
                            onToggleCompletion = { 
                                viewModel.toggleTaskCompletion(task)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaskCard(
    task: Task,
    onToggleCompletion: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { newValue ->
                    println("DEBUG: Checkbox clicked for task '${task.name}', new value: $newValue")
                    onToggleCompletion()
                }
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = task.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = task.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}