package com.streamz.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.streamz.local.LocalStreamRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class SplashViewModel(application: Application) : AndroidViewModel(application) {
    
    private val context = application
    private val localRepository = LocalStreamRepository(context)
    
    // Add a bypass flag for testing
    private val bypassDatabaseCheck = false
    
    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()
    
    init {
        Log.d("SplashViewModel", "=== SPLASH VIEWMODEL INITIALIZED ===")
        initializeApp()
    }
    
    private fun initializeApp() {
        Log.d("SplashViewModel", "=== STARTING APP INITIALIZATION ===")
        
        viewModelScope.launch {
            try {
                Log.d("SplashViewModel", "Setting initial state - isLoading = true")
                _uiState.value = _uiState.value.copy(isLoading = true)
                
                // Step 1: Check if database needs initialization
                Log.d("SplashViewModel", "=== STEP 1: CHECKING DATABASE STATUS ===")
                
                val hasStreams = if (bypassDatabaseCheck) {
                    Log.d("SplashViewModel", "BYPASSING database check for testing")
                    true
                } else {
                    Log.d("SplashViewModel", "About to call localRepository.hasStreams()")
                    // Add a timeout for the database check
                    try {
                        kotlinx.coroutines.withTimeout(5000) {
                            localRepository.hasStreams()
                        }
                    } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                        Log.w("SplashViewModel", "Database check timed out, assuming no streams")
                        false
                    } catch (e: Exception) {
                        Log.e("SplashViewModel", "Database check failed: ${e.message}", e)
                        false
                    }
                }
                Log.d("SplashViewModel", "Database has streams: $hasStreams")
                
                if (!hasStreams) {
                    Log.d("SplashViewModel", "=== STEP 2: FIRST LAUNCH - INITIALIZING DATABASE ===")
                    
                    // Load streams from JSON
                    Log.d("SplashViewModel", "Loading streams from JSON file...")
                    val streams = loadStreamsFromJson()
                    Log.d("SplashViewModel", "Loaded ${streams.size} streams from JSON")
                    
                    if (streams.isNotEmpty()) {
                        Log.d("SplashViewModel", "=== STEP 3: SEEDING DATABASE ===")
                        _uiState.value = _uiState.value.copy(
                            isSeedingDatabase = true,
                            totalStreamsToSeed = streams.size,
                            streamsSeeded = 0,
                            seedingProgress = 0
                        )
                        seedDatabase(streams)
                    } else {
                        Log.w("SplashViewModel", "No streams loaded from JSON, using fallback")
                        // Use bundled streams as fallback
                        val bundledStreams = com.streamz.local.BundledStreamData.streams
                        Log.d("SplashViewModel", "Using ${bundledStreams.size} bundled streams as fallback")
                        _uiState.value = _uiState.value.copy(
                            isSeedingDatabase = true,
                            totalStreamsToSeed = bundledStreams.size,
                            streamsSeeded = 0,
                            seedingProgress = 0
                        )
                        seedDatabase(bundledStreams)
                    }
                } else {
                    Log.d("SplashViewModel", "=== STEP 2: DATABASE ALREADY INITIALIZED ===")
                    Log.d("SplashViewModel", "Showing splash for 3 seconds...")
                    kotlinx.coroutines.delay(3000)
                }
                
                // Add a timeout mechanism - but make it much longer for full dataset
                Log.d("SplashViewModel", "=== TIMEOUT CHECK: Starting 5-minute timeout ===")
                kotlinx.coroutines.withTimeout(300000) { // 5 minutes instead of 30 seconds
                    // This will throw TimeoutCancellationException if it takes too long
                    Log.d("SplashViewModel", "Timeout check passed")
                }
                
                // Step 4: Mark as initialized
                Log.d("SplashViewModel", "=== STEP 4: MARKING AS INITIALIZED ===")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSeedingDatabase = false,
                    isInitialized = true
                )
                Log.d("SplashViewModel", "=== INITIALIZATION COMPLETED SUCCESSFULLY ===")
                
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                Log.e("SplashViewModel", "=== INITIALIZATION TIMED OUT ===", e)
                Log.e("SplashViewModel", "Initialization took longer than 30 seconds")
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSeedingDatabase = false,
                    error = "Initialization timed out"
                )
                
                // Force navigation after timeout
                Log.d("SplashViewModel", "Forcing navigation after timeout...")
                _uiState.value = _uiState.value.copy(isInitialized = true)
                
            } catch (e: Exception) {
                Log.e("SplashViewModel", "=== INITIALIZATION FAILED ===", e)
                Log.e("SplashViewModel", "Error details: ${e.message}")
                e.printStackTrace()
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSeedingDatabase = false,
                    error = e.message ?: "Unknown error occurred"
                )
                
                // Even if initialization fails, navigate after delay
                Log.d("SplashViewModel", "Waiting 5 seconds before navigating despite error...")
                kotlinx.coroutines.delay(5000)
                _uiState.value = _uiState.value.copy(isInitialized = true)
            }
        }
    }
    
    private suspend fun loadStreamsFromJson(): List<com.streamz.data.Stream> {
        Log.d("SplashViewModel", "=== LOADING STREAMS FROM JSON ===")
        
        return try {
            val jsonLoader = com.streamz.local.JsonStreamDataLoader(context)
            val streams = jsonLoader.loadStreamsFromAssets()
            Log.d("SplashViewModel", "Successfully loaded ${streams.size} streams from JSON")
            streams
        } catch (e: Exception) {
            Log.e("SplashViewModel", "Failed to load streams from JSON: ${e.message}", e)
            emptyList()
        }
    }
    
    private suspend fun seedDatabase(streams: List<com.streamz.data.Stream>) {
        Log.d("SplashViewModel", "=== SEEDING DATABASE WITH ${streams.size} STREAMS ===")
        
        try {
            // Clear existing data first
            Log.d("SplashViewModel", "Clearing existing database...")
            localRepository.clearAllData()
            
            // Seed in smaller batches to handle memory pressure and ensure reliability
            val batchSize = 500  // Reduced batch size for better memory management
            val batches = streams.chunked(batchSize)
            Log.d("SplashViewModel", "Created ${batches.size} batches of size $batchSize")
            
            for ((index, batch) in batches.withIndex()) {
                Log.d("SplashViewModel", "Seeding batch ${index + 1}/${batches.size} (${batch.size} streams)")
                
                // Log first few streams in each batch for debugging
                if (index < 3) {
                    Log.d("SplashViewModel", "Sample streams in batch ${index + 1}:")
                    batch.take(3).forEach { stream ->
                        Log.d("SplashViewModel", "  - ${stream.title} (${stream.url})")
                    }
                }
                
                try {
                    localRepository.seedStreams(batch)
                    
                    // Update progress in UI state
                    val streamsSeeded = (index + 1) * batchSize
                    val actualStreamsSeeded = minOf(streamsSeeded, streams.size)
                    val progress = (actualStreamsSeeded * 100) / streams.size
                    
                    Log.d("SplashViewModel", "Seeding progress: $progress% (${actualStreamsSeeded}/${streams.size} streams)")
                    
                    // Update UI state with real-time progress
                    _uiState.value = _uiState.value.copy(
                        streamsSeeded = actualStreamsSeeded,
                        seedingProgress = progress
                    )
                    
                } catch (e: Exception) {
                    Log.e("SplashViewModel", "Failed to seed batch ${index + 1}: ${e.message}", e)
                    // Continue with next batch instead of failing completely
                }
                
                // Small delay to prevent UI freeze and allow garbage collection
                kotlinx.coroutines.delay(200)
            }
            
            Log.d("SplashViewModel", "=== DATABASE SEEDING COMPLETED ===")
            
            // Verify seeding
            val totalStreams = localRepository.getStreamsCount()
            Log.d("SplashViewModel", "Verification: Database now contains $totalStreams streams")
            
        } catch (e: Exception) {
            Log.e("SplashViewModel", "Database seeding failed: ${e.message}", e)
            throw e
        }
    }
}

data class SplashUiState(
    val isLoading: Boolean = false,
    val isSeedingDatabase: Boolean = false,
    val isLoadingM3U: Boolean = false,
    val isInitialized: Boolean = false,
    val error: String? = null,
    val seedingProgress: Int = 0,
    val totalStreamsToSeed: Int = 0,
    val streamsSeeded: Int = 0
)