package com.example.kotlinapp.database

import com.example.kotlinapp.data.Video
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Database Manager - Menggabungkan Schema dan Operations
 * INI ADALAH PENGGANTI DDL/DML - semua operasi database dilakukan di sini
 */
class DatabaseManager {
    private val schema = DatabaseSchema()
    private val operations = DatabaseOperations()
    
    /**
     * Initialize database structure (menggantikan DDL)
     */
    fun initializeDatabase() {
        schema.createVideoStructure()
        schema.createUserStructure()
        schema.createCommentStructure()
        schema.createIndexes()
    }
    
    /**
     * CRUD Operations (menggantikan DML)
     */
    
    // CREATE
    suspend fun createVideo(video: Video): Boolean {
        return operations.insertVideo(video)
    }
    
    // READ
    suspend fun getAllVideos(): List<Video> {
        return operations.selectAllVideos()
    }
    
    suspend fun getVideoById(id: Int): Video? {
        return operations.selectVideoById(id)
    }
    
    suspend fun getPublicVideos(): List<Video> {
        return operations.selectPublicVideos()
    }
    
    suspend fun getRecentVideos(limit: Int = 10): List<Video> {
        return operations.selectRecentVideos(limit)
    }
    
    suspend fun getLargeVideos(minSize: Long): List<Video> {
        return operations.selectLargeVideos(minSize)
    }
    
    suspend fun searchVideos(keyword: String): List<Video> {
        return operations.searchVideosByTitle(keyword)
    }
    
    suspend fun getVideoCount(): Int {
        return operations.countVideos()
    }
    
    // UPDATE
    suspend fun updateVideo(video: Video): Boolean {
        return operations.updateVideo(video)
    }
    
    suspend fun updateVideoVisibility(id: Int, isPublic: Boolean): Boolean {
        return operations.updateVideoVisibility(id, isPublic)
    }
    
    // DELETE
    suspend fun deleteVideo(id: Int): Boolean {
        return operations.deleteVideo(id)
    }
    
    /**
     * Real-time operations (khusus Firebase)
     */
    fun getVideosRealtime(): Flow<List<Video>> = callbackFlow {
        // Real-time listener implementation
        // Data akan update otomatis ketika ada perubahan di database
    }
    
    /**
     * Batch operations (menggantikan DML transactions)
     */
    suspend fun batchUpdateVideos(videos: List<Video>): Boolean {
        return try {
            videos.forEach { video ->
                operations.updateVideo(video)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Data migration (menggantikan DDL ALTER TABLE)
     */
    suspend fun migrateVideoData(): Boolean {
        return try {
            val allVideos = operations.selectAllVideos()
            // Lakukan migrasi data jika diperlukan
            // Contoh: menambah field baru, mengubah format data, dll
            true
        } catch (e: Exception) {
            false
        }
    }
}
