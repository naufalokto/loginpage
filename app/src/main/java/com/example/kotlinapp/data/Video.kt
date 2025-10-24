package com.example.kotlinapp.data

import kotlinx.serialization.Serializable

@Serializable
data class Video(
    val id: Int,
    val title: String,
    val description: String?,
    val filename: String,
    val filePath: String?,
    val fileUrl: String?,
    val fileSize: Long,
    val duration: Int?,
    val resolution: String?,
    val mimeType: String,
    val uploadDate: String,
    val isPublic: Boolean = false
)

@Serializable
data class VideoResponse(
    val success: Boolean,
    val message: String,
    val data: List<Video>
)

@Serializable
data class VideoDetailResponse(
    val success: Boolean,
    val message: String,
    val data: Video
)
