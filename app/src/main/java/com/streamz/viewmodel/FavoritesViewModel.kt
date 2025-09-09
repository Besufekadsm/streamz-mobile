package com.streamz.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.streamz.data.Stream
import com.streamz.local.LocalStreamRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {
    
    private val localRepository = LocalStreamRepository(application)
    
    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()
    
    init {
        loadFavorites()
    }
    
    fun loadFavorites() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                localRepository.getFavorites().collect { favorites ->
                    _uiState.value = _uiState.value.copy(
                        favorites = favorites,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load favorites"
                )
            }
        }
    }
    
    fun removeFavorite(stream: Stream) {
        viewModelScope.launch {
            try {
                localRepository.removeFromFavorites(stream.id)
                // The UI will update automatically through the Flow
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to remove favorite: ${e.message}")
            }
        }
    }
    
    fun addToFavorites(stream: Stream) {
        viewModelScope.launch {
            try {
                localRepository.addToFavorites(stream)
                // The UI will update automatically through the Flow
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to add favorite: ${e.message}")
            }
        }
    }
    
    fun toggleFavorite(stream: Stream) {
        viewModelScope.launch {
            try {
                localRepository.toggleFavorite(stream)
                // The UI will update automatically through the Flow
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to toggle favorite: ${e.message}")
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class FavoritesUiState(
    val favorites: List<Stream> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
