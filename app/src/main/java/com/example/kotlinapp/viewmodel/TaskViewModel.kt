package com.example.kotlinapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotlinapp.api.ApiClient
import com.example.kotlinapp.data.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class TaskViewModel : ViewModel() {
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    private val _filterCompleted = MutableStateFlow<Boolean?>(null) // null = all, true = completed, false = pending
    val filterCompleted: StateFlow<Boolean?> = _filterCompleted.asStateFlow()
    
    init {
        loadTasks()
    }
    
    /**
     * Load semua task dengan real-time listener
     */
    fun loadTasks() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                ApiClient.firestoreService.getAllTasks().collect { tasks ->
                    _tasks.value = tasks
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _error.value = "Error loading tasks: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Tambah task baru
     */
    fun addTask(name: String, date: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val task = Task(
                    name = name,
                    date = date,
                    isCompleted = false
                )
                
                val taskId = ApiClient.firestoreService.addTask(task)
                if (taskId != null) {
                    // Task berhasil ditambahkan, real-time listener akan update UI
                } else {
                    _error.value = "Failed to add task"
                }
            } catch (e: Exception) {
                _error.value = "Error adding task: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Update status completion task
     */
    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                println("DEBUG: Toggling task ${task.name} from ${task.isCompleted} to ${!task.isCompleted}")
                
                val success = ApiClient.firestoreService.updateTaskCompletion(
                    task.id, 
                    !task.isCompleted
                )
                
                if (success) {
                    println("DEBUG: Task updated successfully")
                    // Force refresh untuk memastikan UI terupdate
                    delay(1000) // Tunggu 1 detik untuk Firestore sync
                    loadTasks()
                } else {
                    _error.value = "Failed to update task"
                    println("DEBUG: Failed to update task")
                }
            } catch (e: Exception) {
                _error.value = "Error updating task: ${e.message}"
                println("DEBUG: Error updating task: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Hapus task
     */
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val success = ApiClient.firestoreService.deleteTask(task.id)
                if (!success) {
                    _error.value = "Failed to delete task"
                }
            } catch (e: Exception) {
                _error.value = "Error deleting task: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Update task
     */
    fun updateTask(task: Task) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val updatedTask = task.copy(updatedAt = System.currentTimeMillis())
                val success = ApiClient.firestoreService.updateTask(updatedTask)
                if (!success) {
                    _error.value = "Failed to update task"
                }
            } catch (e: Exception) {
                _error.value = "Error updating task: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Search tasks berdasarkan nama
     */
    fun searchTasks(query: String) {
        _searchQuery.value = query
    }
    
    /**
     * Filter tasks berdasarkan completion status
     */
    fun filterTasksByCompletion(isCompleted: Boolean?) {
        _filterCompleted.value = isCompleted
    }
    
    /**
     * Get filtered tasks berdasarkan search dan filter
     */
    fun getFilteredTasks(): List<Task> {
        var filteredTasks = _tasks.value
        
        // Filter berdasarkan completion status
        _filterCompleted.value?.let { isCompleted ->
            filteredTasks = filteredTasks.filter { it.isCompleted == isCompleted }
        }
        
        // Filter berdasarkan search query
        if (_searchQuery.value.isNotEmpty()) {
            filteredTasks = filteredTasks.filter { task ->
                task.name.contains(_searchQuery.value, ignoreCase = true)
            }
        }
        
        return filteredTasks
    }
    
    /**
     * Clear error
     */
    fun clearError() {
        _error.value = null
    }
    
    /**
     * Get task statistics
     */
    fun getTaskStatistics(): TaskStatistics {
        val allTasks = _tasks.value
        val completedTasks = allTasks.count { it.isCompleted }
        val pendingTasks = allTasks.count { !it.isCompleted }
        
        return TaskStatistics(
            total = allTasks.size,
            completed = completedTasks,
            pending = pendingTasks
        )
    }
}

data class TaskStatistics(
    val total: Int,
    val completed: Int,
    val pending: Int
)
