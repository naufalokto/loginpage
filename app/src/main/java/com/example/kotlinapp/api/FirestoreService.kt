package com.example.kotlinapp.api

import com.example.kotlinapp.data.Task
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

class FirestoreService {
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val tasksCollection = firestore.collection("tasks")
    
    /**
     * Mendapatkan semua task dari Firestore
     * Real-time listener untuk perubahan data
     */
    fun getAllTasks(): Flow<List<Task>> = callbackFlow {
        println("DEBUG: Setting up Firestore listener")
        
        val listener = tasksCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    println("DEBUG: Firestore listener error: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                
                val tasks = snapshot?.documents?.mapNotNull { document ->
                    val data = document.data ?: return@mapNotNull null
                    
                    // Handle field mapping untuk kompatibilitas
                    val isCompleted = when {
                        data.containsKey("isCompleted") -> data["isCompleted"] as? Boolean ?: false
                        data.containsKey("completed") -> data["completed"] as? Boolean ?: false
                        else -> false
                    }
                    
                    val task = Task(
                        id = document.id,
                        name = data["name"] as? String ?: "",
                        date = data["date"] as? String ?: "",
                        isCompleted = isCompleted,
                        createdAt = data["createdAt"] as? Long ?: System.currentTimeMillis(),
                        updatedAt = data["updatedAt"] as? Long ?: System.currentTimeMillis()
                    )
                    
                    println("DEBUG: Loaded task: ${task.name} - completed: ${task.isCompleted}")
                    task
                } ?: emptyList()
                
                println("DEBUG: Sending ${tasks.size} tasks to UI")
                trySend(tasks)
            }
        
        awaitClose {
            println("DEBUG: Removing Firestore listener")
            listener.remove()
        }
    }
    
    /**
     * Mendapatkan task berdasarkan ID
     */
    suspend fun getTaskById(id: String): Task? {
        return try {
            val document = tasksCollection.document(id).get().await()
            val data = document.data ?: return null
            
            // Handle field mapping untuk kompatibilitas
            val isCompleted = when {
                data.containsKey("isCompleted") -> data["isCompleted"] as? Boolean ?: false
                data.containsKey("completed") -> data["completed"] as? Boolean ?: false
                else -> false
            }
            
            Task(
                id = document.id,
                name = data["name"] as? String ?: "",
                date = data["date"] as? String ?: "",
                isCompleted = isCompleted,
                createdAt = data["createdAt"] as? Long ?: System.currentTimeMillis(),
                updatedAt = data["updatedAt"] as? Long ?: System.currentTimeMillis()
            )
        } catch (e: Exception) {
            println("DEBUG: Error getting task by ID: ${e.message}")
            null
        }
    }
    
    /**
     * Menambahkan task baru ke Firestore
     */
    suspend fun addTask(task: Task): String? {
        return try {
            val docRef = tasksCollection.add(task).await()
            docRef.id
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Update task yang sudah ada
     */
    suspend fun updateTask(task: Task): Boolean {
        return try {
            tasksCollection.document(task.id).set(task).await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Update status completion task
     */
    suspend fun updateTaskCompletion(id: String, isCompleted: Boolean): Boolean {
        return try {
            println("DEBUG: Updating task $id to completed: $isCompleted")
            
            // Cek apakah dokumen ada
            val docRef = tasksCollection.document(id)
            val docSnapshot = docRef.get().await()
            
            if (!docSnapshot.exists()) {
                println("DEBUG: Document $id does not exist!")
                return false
            }
            
            println("DEBUG: Document exists, current data: ${docSnapshot.data}")
            
            // Bersihkan field lama dan update field baru
            val updateData = mapOf(
                "isCompleted" to isCompleted,
                "completed" to com.google.firebase.firestore.FieldValue.delete(), // Hapus field lama
                "updatedAt" to System.currentTimeMillis()
            )
            
            val result = docRef.update(updateData).await()
            println("DEBUG: Task update result: $result")
            
            // Verifikasi update dengan membaca ulang data
            val updatedTask = getTaskById(id)
            println("DEBUG: Verified task after update: ${updatedTask?.name} - completed: ${updatedTask?.isCompleted}")
            
            // Cek apakah update benar-benar berhasil
            if (updatedTask?.isCompleted == isCompleted) {
                println("DEBUG: Update successful!")
                true
            } else {
                println("DEBUG: Update failed - data not changed")
                false
            }
            
        } catch (e: Exception) {
            println("DEBUG: Error updating task: ${e.message}")
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Hapus task dari Firestore
     */
    suspend fun deleteTask(id: String): Boolean {
        return try {
            tasksCollection.document(id).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Mencari task berdasarkan nama
     */
    suspend fun searchTasksByName(name: String): List<Task> {
        return try {
            val snapshot = tasksCollection
                .whereGreaterThanOrEqualTo("name", name)
                .whereLessThan("name", name + "\uf8ff")
                .orderBy("name")
                .get()
                .await()
            
            snapshot.documents.mapNotNull { document ->
                document.toObject(Task::class.java)?.copy(id = document.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Mendapatkan task berdasarkan status completion
     */
    suspend fun getTasksByCompletion(isCompleted: Boolean): List<Task> {
        return try {
            val snapshot = tasksCollection
                .whereEqualTo("isCompleted", isCompleted)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { document ->
                document.toObject(Task::class.java)?.copy(id = document.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Mendapatkan task berdasarkan tanggal
     */
    suspend fun getTasksByDate(date: String): List<Task> {
        return try {
            val snapshot = tasksCollection
                .whereEqualTo("date", date)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { document ->
                document.toObject(Task::class.java)?.copy(id = document.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Format tanggal untuk display
     */
    fun formatDateForDisplay(dateString: String): String {
        return try {
            // Format: dd:mm:yyyy - HH:mm
            val parts = dateString.split(" - ")
            if (parts.size == 2) {
                val datePart = parts[0] // dd:mm:yyyy
                val timePart = parts[1] // HH:mm
                "$datePart\n$timePart"
            } else {
                dateString
            }
        } catch (e: Exception) {
            dateString
        }
    }
    
    /**
     * Validasi format tanggal
     */
    fun isValidDateFormat(dateString: String): Boolean {
        return try {
            val parts = dateString.split(" - ")
            if (parts.size == 2) {
                val datePart = parts[0]
                val timePart = parts[1]
                
                // Validasi format tanggal dd:mm:yyyy
                val dateRegex = "\\d{2}:\\d{2}:\\d{4}".toRegex()
                // Validasi format waktu HH:mm
                val timeRegex = "\\d{2}:\\d{2}".toRegex()
                
                dateRegex.matches(datePart) && timeRegex.matches(timePart)
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}
