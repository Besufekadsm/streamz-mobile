package com.streamz.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.streamz.local.LocalStreamRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val prefs: SharedPreferences = application.getSharedPreferences("streamz_settings", Context.MODE_PRIVATE)
    private val localRepository = LocalStreamRepository(application)
    
    private val _uiState = MutableStateFlow(
        SettingsUiState(
            selectedLanguage = prefs.getString("selected_language", "All") ?: "All",
            selectedCategory = prefs.getString("selected_category", "All") ?: "All",
            showBrokenStreams = prefs.getBoolean("show_broken_streams", false),
            autoPlay = prefs.getBoolean("auto_play", true)
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    init {
        loadDatabaseStats()
    }
    
    private fun loadDatabaseStats() {
        viewModelScope.launch {
            try {
                val totalStreams = localRepository.getStreamsCount()
                val workingStreams = localRepository.getWorkingStreamsCount()
                val favoriteCount = localRepository.getFavoriteCount()
                
                _uiState.value = _uiState.value.copy(
                    totalStreams = totalStreams,
                    workingStreams = workingStreams,
                    favoriteCount = favoriteCount
                )
            } catch (e: Exception) {
                // Handle error silently or log it
            }
        }
    }
    
    fun setLanguage(language: String) {
        _uiState.value = _uiState.value.copy(selectedLanguage = language)
        prefs.edit().putString("selected_language", language).apply()
    }
    
    fun setCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        prefs.edit().putString("selected_category", category).apply()
    }
    
    fun setShowBrokenStreams(show: Boolean) {
        _uiState.value = _uiState.value.copy(showBrokenStreams = show)
        prefs.edit().putBoolean("show_broken_streams", show).apply()
    }
    
    fun setAutoPlay(autoPlay: Boolean) {
        _uiState.value = _uiState.value.copy(autoPlay = autoPlay)
        prefs.edit().putBoolean("auto_play", autoPlay).apply()
    }
    
    fun clearCache() {
        viewModelScope.launch {
            try {
                // Clear image cache
                val context = getApplication<Application>()
                val cacheDir = context.cacheDir
                cacheDir.deleteRecursively()
                
                // Show success message (you could add a snackbar or toast here)
                _uiState.value = _uiState.value.copy(
                    message = "Cache cleared successfully"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to clear cache: ${e.message}"
                )
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}

data class SettingsUiState(
    val selectedLanguage: String = "All",
    val selectedCategory: String = "All",
    val showBrokenStreams: Boolean = false,
    val autoPlay: Boolean = true,
    val totalStreams: Int = 0,
    val workingStreams: Int = 0,
    val favoriteCount: Int = 0,
    val error: String? = null,
    val message: String? = null
)
