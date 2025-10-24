package com.example.kotlinapp.database

import com.example.kotlinapp.data.Video
import com.google.firebase.database.*
import kotlinx.coroutines.tasks.await

/**
 * Database Operations untuk Firebase Realtime Database
 * INI ADALAH PENGGANTI DML - operasi data dilakukan melalui kode
 */
class DatabaseOperations {
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
    
    /**
     * INSERT INTO videos (menggantikan DML)
     * CREATE - Menambah data baru
     */
    suspend fun insertVideo(video: Video): Boolean {
        return try {
            val videosRef = database.getReference("videos")
            videosRef.child(video.id.toString()).setValue(video).await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * SELECT * FROM videos (menggantikan DML)
     * READ - Membaca semua data
     */
    suspend fun selectAllVideos(): List<Video> {
        return try {
            val videosRef = database.getReference("videos")
            val snapshot = videosRef.get().await()
            val videos = mutableListOf<Video>()
            
            for (child in snapshot.children) {
                val video = child.getValue(Video::class.java)
                video?.let { videos.add(it) }
            }
            videos
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * SELECT * FROM videos WHERE id = ? (menggantikan DML)
     * READ - Membaca data berdasarkan ID
     */
    suspend fun selectVideoById(id: Int): Video? {
        return try {
            val videosRef = database.getReference("videos")
            val snapshot = videosRef.child(id.toString()).get().await()
            snapshot.getValue(Video::class.java)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * SELECT * FROM videos WHERE isPublic = true (menggantikan DML)
     * READ - Membaca data dengan kondisi
     */
    suspend fun selectPublicVideos(): List<Video> {
        return try {
            val videosRef = database.getReference("videos")
            val snapshot = videosRef.orderByChild("isPublic")
                .equalTo(true)
                .get()
                .await()
            
            val videos = mutableListOf<Video>()
            for (child in snapshot.children) {
                val video = child.getValue(Video::class.java)
                video?.let { videos.add(it) }
            }
            videos
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * UPDATE videos SET ... WHERE id = ? (menggantikan DML)
     * UPDATE - Mengubah data yang sudah ada
     */
    suspend fun updateVideo(video: Video): Boolean {
        return try {
            val videosRef = database.getReference("videos")
            videosRef.child(video.id.toString()).setValue(video).await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * UPDATE videos SET isPublic = true WHERE id = ? (menggantikan DML)
     * UPDATE - Mengubah field tertentu
     */
    suspend fun updateVideoVisibility(id: Int, isPublic: Boolean): Boolean {
        return try {
            val videosRef = database.getReference("videos")
            val updates = mapOf("$id/isPublic" to isPublic)
            videosRef.updateChildren(updates).await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * DELETE FROM videos WHERE id = ? (menggantikan DML)
     * DELETE - Menghapus data
     */
    suspend fun deleteVideo(id: Int): Boolean {
        return try {
            val videosRef = database.getReference("videos")
            videosRef.child(id.toString()).removeValue().await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * SELECT * FROM videos WHERE title LIKE '%keyword%' (menggantikan DML)
     * READ - Pencarian dengan LIKE
     */
    suspend fun searchVideosByTitle(keyword: String): List<Video> {
        return try {
            val videosRef = database.getReference("videos")
            val snapshot = videosRef.orderByChild("title")
                .startAt(keyword)
                .endAt(keyword + "\uf8ff")
                .get()
                .await()
            
            val videos = mutableListOf<Video>()
            for (child in snapshot.children) {
                val video = child.getValue(Video::class.java)
                video?.let { videos.add(it) }
            }
            videos
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * SELECT * FROM videos ORDER BY uploadDate DESC LIMIT 10 (menggantikan DML)
     * READ - Sorting dan pagination
     */
    suspend fun selectRecentVideos(limit: Int): List<Video> {
        return try {
            val videosRef = database.getReference("videos")
            val snapshot = videosRef.orderByChild("uploadDate")
                .limitToLast(limit)
                .get()
                .await()
            
            val videos = mutableListOf<Video>()
            for (child in snapshot.children) {
                val video = child.getValue(Video::class.java)
                video?.let { videos.add(it) }
            }
            videos.reversed() // Karena limitToLast mengembalikan ascending
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * SELECT COUNT(*) FROM videos (menggantikan DML)
     * READ - Menghitung jumlah data
     */
    suspend fun countVideos(): Int {
        return try {
            val videosRef = database.getReference("videos")
            val snapshot = videosRef.get().await()
            snapshot.childrenCount.toInt()
        } catch (e: Exception) {
            0
        }
    }
    
    /**
     * SELECT * FROM videos WHERE fileSize > ? (menggantikan DML)
     * READ - Query dengan kondisi numerik
     */
    suspend fun selectLargeVideos(minSize: Long): List<Video> {
        return try {
            val videosRef = database.getReference("videos")
            val snapshot = videosRef.orderByChild("fileSize")
                .startAt(minSize.toDouble())
                .get()
                .await()
            
            val videos = mutableListOf<Video>()
            for (child in snapshot.children) {
                val video = child.getValue(Video::class.java)
                video?.let { videos.add(video) }
            }
            videos
        } catch (e: Exception) {
            emptyList()
        }
    }
}
