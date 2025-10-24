package com.example.kotlinapp.data

import kotlinx.serialization.Serializable
import java.util.Date

@Serializable
data class Task(
    val id: String = "",
    val name: String = "",
    val date: String = "", // Format: dd:mm:yyyy - HH:mm
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class TaskResponse(
    val success: Boolean,
    val message: String,
    val data: List<Task>
)

@Serializable
data class TaskDetailResponse(
    val success: Boolean,
    val message: String,
    val data: Task
)
