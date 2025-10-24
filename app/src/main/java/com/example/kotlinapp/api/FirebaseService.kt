package com.example.kotlinapp.api

import com.example.kotlinapp.data.Video
import com.google.firebase.database.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseService {
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
    
    // Reference untuk video data
    private val videosRef: DatabaseReference = database.getReference("videos")
    
    /**
     * Mendapatkan semua video dari Firebase Realtime Database
     * INI ADALAH TEMPAT UNTUK QUERY - bukan di Firebase Console
     */
    suspend fun getAllVideos(): List<Video> {
        return try {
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
     * Mendapatkan video berdasarkan ID
     * QUERY: SELECT * FROM videos WHERE id = ?
     */
    suspend fun getVideoById(id: Int): Video? {
        return try {
            val snapshot = videosRef.child(id.toString()).get().await()
            snapshot.getValue(Video::class.java)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Mendapatkan video public saja
     * QUERY: SELECT * FROM videos WHERE isPublic = true
     */
    suspend fun getPublicVideos(): List<Video> {
        return try {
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
     * Menambahkan video baru ke database
     * QUERY: INSERT INTO videos VALUES (...)
     */
    suspend fun addVideo(video: Video): Boolean {
        return try {
            videosRef.child(video.id.toString()).setValue(video).await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Update video yang sudah ada
     * QUERY: UPDATE videos SET ... WHERE id = ?
     */
    suspend fun updateVideo(video: Video): Boolean {
        return try {
            videosRef.child(video.id.toString()).setValue(video).await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Hapus video dari database
     * QUERY: DELETE FROM videos WHERE id = ?
     */
    suspend fun deleteVideo(id: Int): Boolean {
        return try {
            videosRef.child(id.toString()).removeValue().await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Real-time listener untuk perubahan data
     * INI ADALAH REALTIME QUERY - data akan update otomatis
     */
    fun getVideosRealtime(): Flow<List<Video>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val videos = mutableListOf<Video>()
                for (child in snapshot.children) {
                    val video = child.getValue(Video::class.java)
                    video?.let { videos.add(it) }
                }
                trySend(videos)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        videosRef.addValueEventListener(listener)
        
        awaitClose {
            videosRef.removeEventListener(listener)
        }
    }
    
    /**
     * Query dengan filter berdasarkan title
     * QUERY: SELECT * FROM videos WHERE title LIKE '%keyword%'
     */
    suspend fun searchVideosByTitle(keyword: String): List<Video> {
        return try {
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
     * Query dengan pagination
     * QUERY: SELECT * FROM videos LIMIT 10 OFFSET 20
     */
    suspend fun getVideosWithPagination(limit: Int, offset: Int): List<Video> {
        return try {
            val snapshot = videosRef.limitToFirst(limit + offset).get().await()
            val videos = mutableListOf<Video>()
            var count = 0
            
            for (child in snapshot.children) {
                if (count >= offset) {
                    val video = child.getValue(Video::class.java)
                    video?.let { videos.add(it) }
                }
                count++
                if (videos.size >= limit) break
            }
            videos
        } catch (e: Exception) {
            emptyList()
        }
    }
}
