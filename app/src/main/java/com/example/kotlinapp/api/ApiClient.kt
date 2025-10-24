package com.example.kotlinapp.api

import com.example.kotlinapp.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    // REST API Service (untuk backend tradisional)
    val videoApiService: VideoApiService = retrofit.create(VideoApiService::class.java)
    
    // Firebase Realtime Database Service (untuk real-time data)
    val firebaseService: FirebaseService = FirebaseService()
    
    // Firestore Service (untuk task management)
    val firestoreService: FirestoreService = FirestoreService()
}
