package com.example.kotlinapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotlinapp.api.ApiClient
import com.example.kotlinapp.data.Video
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class VideoViewModel : ViewModel() {
    private val _videos = MutableStateFlow<List<Video>>(emptyList())
    val videos: StateFlow<List<Video>> = _videos.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    private val _useFirebase = MutableStateFlow(false)
    val useFirebase: StateFlow<Boolean> = _useFirebase.asStateFlow()
    
    // Load videos dari REST API (backend tradisional)
    fun loadVideos() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val response = ApiClient.videoApiService.getAllVideos()
                if (response.isSuccessful) {
                    _videos.value = response.body()?.data ?: emptyList()
                } else {
                    _error.value = "Failed to load videos: ${response.message()}"
                }
            } catch (e: Exception) {
                _error.value = "Network error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // Load videos dari Firebase Realtime Database
    fun loadVideosFromFirebase() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _useFirebase.value = true
            
            try {
                val videos = ApiClient.firebaseService.getAllVideos()
                _videos.value = videos
            } catch (e: Exception) {
                _error.value = "Firebase error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // Load public videos dari REST API
    fun loadPublicVideos() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val response = ApiClient.videoApiService.getPublicVideos()
                if (response.isSuccessful) {
                    _videos.value = response.body()?.data ?: emptyList()
                } else {
                    _error.value = "Failed to load public videos: ${response.message()}"
                }
            } catch (e: Exception) {
                _error.value = "Network error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // Load public videos dari Firebase
    fun loadPublicVideosFromFirebase() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _useFirebase.value = true
            
            try {
                val videos = ApiClient.firebaseService.getPublicVideos()
                _videos.value = videos
            } catch (e: Exception) {
                _error.value = "Firebase error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // Real-time listener untuk Firebase (data update otomatis)
    fun startRealtimeListener() {
        viewModelScope.launch {
            _useFirebase.value = true
            ApiClient.firebaseService.getVideosRealtime().collect { videos ->
                _videos.value = videos
            }
        }
    }
    
    // Search videos dari Firebase
    fun searchVideos(keyword: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val videos = ApiClient.firebaseService.searchVideosByTitle(keyword)
                _videos.value = videos
            } catch (e: Exception) {
                _error.value = "Search error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // Add video ke Firebase
    fun addVideo(video: Video) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val success = ApiClient.firebaseService.addVideo(video)
                if (success) {
                    // Refresh data setelah menambah video
                    loadVideosFromFirebase()
                } else {
                    _error.value = "Failed to add video"
                }
            } catch (e: Exception) {
                _error.value = "Add video error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // Update video di Firebase
    fun updateVideo(video: Video) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val success = ApiClient.firebaseService.updateVideo(video)
                if (success) {
                    // Refresh data setelah update video
                    loadVideosFromFirebase()
                } else {
                    _error.value = "Failed to update video"
                }
            } catch (e: Exception) {
                _error.value = "Update video error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // Delete video dari Firebase
    fun deleteVideo(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                val success = ApiClient.firebaseService.deleteVideo(id)
                if (success) {
                    // Refresh data setelah delete video
                    loadVideosFromFirebase()
                } else {
                    _error.value = "Failed to delete video"
                }
            } catch (e: Exception) {
                _error.value = "Delete video error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
    
    fun toggleDataSource() {
        _useFirebase.value = !_useFirebase.value
    }
}
