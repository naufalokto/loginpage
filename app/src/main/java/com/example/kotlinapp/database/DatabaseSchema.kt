package com.example.kotlinapp.database

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

/**
 * Database Schema untuk Firebase Realtime Database
 * INI ADALAH PENGGANTI DDL - struktur data dibuat melalui kode
 */
class DatabaseSchema {
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
    
    /**
     * CREATE TABLE videos (menggantikan DDL)
     * Struktur data dibuat saat pertama kali menulis data
     */
    fun createVideoStructure() {
        val videosRef = database.getReference("videos")
        
        // Struktur JSON yang akan dibuat:
        // {
        //   "videos": {
        //     "1": {
        //       "id": 1,
        //       "title": "Video Title",
        //       "description": "Video Description",
        //       "filename": "video.mp4",
        //       "filePath": "/path/to/video",
        //       "fileUrl": "https://example.com/video.mp4",
        //       "fileSize": 1024000,
        //       "duration": 120,
        //       "resolution": "1920x1080",
        //       "mimeType": "video/mp4",
        //       "uploadDate": "2024-01-01",
        //       "isPublic": true
        //     }
        //   }
        // }
    }
    
    /**
     * CREATE TABLE users (menggantikan DDL)
     */
    fun createUserStructure() {
        val usersRef = database.getReference("users")
        
        // Struktur JSON yang akan dibuat:
        // {
        //   "users": {
        //     "userId": {
        //       "id": "userId",
        //       "name": "User Name",
        //       "email": "user@example.com",
        //       "createdAt": "2024-01-01",
        //       "isActive": true
        //     }
        //   }
        // }
    }
    
    /**
     * CREATE TABLE comments (menggantikan DDL)
     */
    fun createCommentStructure() {
        val commentsRef = database.getReference("comments")
        
        // Struktur JSON yang akan dibuat:
        // {
        //   "comments": {
        //     "commentId": {
        //       "id": "commentId",
        //       "videoId": 1,
        //       "userId": "userId",
        //       "text": "Great video!",
        //       "createdAt": "2024-01-01",
        //       "isApproved": true
        //     }
        //   }
        // }
    }
    
    /**
     * CREATE INDEX (menggantikan DDL)
     * Firebase menggunakan query ordering untuk indexing
     */
    fun createIndexes() {
        // Index untuk video berdasarkan isPublic
        val publicVideosRef = database.getReference("videos")
            .orderByChild("isPublic")
            .equalTo(true)
        
        // Index untuk video berdasarkan uploadDate
        val recentVideosRef = database.getReference("videos")
            .orderByChild("uploadDate")
            .limitToLast(10)
        
        // Index untuk comments berdasarkan videoId
        val videoCommentsRef = database.getReference("comments")
            .orderByChild("videoId")
    }
}
