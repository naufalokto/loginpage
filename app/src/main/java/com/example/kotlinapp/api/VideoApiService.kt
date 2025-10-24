package com.example.kotlinapp.api

import com.example.kotlinapp.data.Video
import com.example.kotlinapp.data.VideoDetailResponse
import com.example.kotlinapp.data.VideoResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface VideoApiService {
    @GET("videos")
    suspend fun getAllVideos(): Response<VideoResponse>
    
    @GET("videos/{id}")
    suspend fun getVideoById(@Path("id") id: Int): Response<VideoDetailResponse>
    
    @GET("videos/public")
    suspend fun getPublicVideos(): Response<VideoResponse>
}
