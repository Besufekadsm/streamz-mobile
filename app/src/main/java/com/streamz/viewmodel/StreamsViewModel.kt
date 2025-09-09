package com.streamz.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.streamz.data.Stream
import com.streamz.data.StreamRepository
import com.streamz.data.StreamsResponse
import com.streamz.local.LocalStreamRepository
import com.streamz.local.DatabaseInitializer
import com.streamz.local.BundledStreamData
import com.streamz.local.StreamDataLoader
import com.streamz.ui.components.FilterOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import android.util.Log

class StreamsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = StreamRepository(application)
    private val localRepository = LocalStreamRepository(application)
    private val databaseInitializer = DatabaseInitializer(application)
    private val context = application
    
    private val _uiState = MutableStateFlow(StreamsUiState())
    val uiState: StateFlow<StreamsUiState> = _uiState.asStateFlow()
    
    private val _currentFilters = MutableStateFlow(FilterOptions())
    val currentFilters: StateFlow<FilterOptions> = _currentFilters.asStateFlow()
    
    private val _availableFilterOptions = MutableStateFlow(FilterOptionsData())
    val availableFilterOptions: StateFlow<FilterOptionsData> = _availableFilterOptions.asStateFlow()
    
    init {
        // Simple initialization - just load streams directly
        loadStreamsFromLocal()
    }
    
    fun loadStreamsFromLocal() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                Log.d("StreamsViewModel", "🔍 Loading streams from local database...")
                
                // Use synchronous method to avoid Flow issues
                val allStreams = localRepository.getAllStreamsSync()
                
                // Take only first 20 streams to avoid UI freeze
                val initialStreams = allStreams.take(20)
                Log.d("StreamsViewModel", "🔍 Loaded ${initialStreams.size} streams (showing first 20 of ${allStreams.size})")
                
                _uiState.value = _uiState.value.copy(
                    streams = initialStreams,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                Log.e("StreamsViewModel", "❌ Failed to load streams: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load streams"
                )
            }
        }
    }
    
    fun refreshStreams() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true, error = null)
            
            try {
                // Try to fetch from API and update local database
                repository.getStreams().collect { result ->
                    result.fold(
                        onSuccess = { response ->
                            // Update local database with API data
                            localRepository.updateStreamsFromApi(response.streams)
                            _uiState.value = _uiState.value.copy(isRefreshing = false)
                        },
                        onFailure = { error ->
                            // If API fails, just refresh from local database
                            loadStreamsFromLocal()
                            _uiState.value = _uiState.value.copy(
                                isRefreshing = false,
                                error = "Using offline data: ${error.message}"
                            )
                        }
                    )
                }
            } catch (e: Exception) {
                // If API fails, just refresh from local database
                loadStreamsFromLocal()
                _uiState.value = _uiState.value.copy(
                    isRefreshing = false,
                    error = "Using offline data: ${e.message}"
                )
            }
        }
    }
    
    fun searchStreams(query: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val searchResults = localRepository.searchStreams(query)
                _uiState.value = _uiState.value.copy(
                    streams = searchResults,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to search streams"
                )
            }
        }
    }
    
    fun filterByCategory(category: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val filteredStreams = localRepository.getStreamsByCategory(category)
                _uiState.value = _uiState.value.copy(
                    streams = filteredStreams,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to filter by category"
                )
            }
        }
    }
    
    fun filterByLanguage(language: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val filteredStreams = localRepository.getStreamsByLanguage(language)
                _uiState.value = _uiState.value.copy(
                    streams = filteredStreams,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to filter by language"
                )
            }
        }
    }
    
    fun filterByCountry(country: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val filteredStreams = localRepository.getStreamsByCountry(country)
                _uiState.value = _uiState.value.copy(
                    streams = filteredStreams,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to filter by country"
                )
            }
        }
    }
    
    fun filterByLetter(letter: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val filteredStreams = localRepository.searchStreams(letter)
                _uiState.value = _uiState.value.copy(
                    streams = filteredStreams,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to filter by letter"
                )
            }
        }
    }
    
    fun sortStreams(sort: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val allStreams = localRepository.getAllStreams().let { flow ->
                    var streams = emptyList<Stream>()
                    flow.collect { streams = it }
                    streams
                }
                
                val sortedStreams = when (sort) {
                    "title" -> allStreams.sortedBy { it.title }
                    "views" -> allStreams.sortedByDescending { it.viewCount }
                    "likes" -> allStreams.sortedByDescending { it.likeCount }
                    "favorites" -> allStreams.sortedByDescending { it.favoriteCount }
                    else -> allStreams
                }
                
                _uiState.value = _uiState.value.copy(
                    streams = sortedStreams,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to sort streams"
                )
            }
        }
    }
    
    fun loadMoreStreams() {
        if (_uiState.value.isLoadingMore || !_uiState.value.hasMoreStreams) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingMore = true)
            
            try {
                val currentPage = _uiState.value.currentPage
                val pageSize = _uiState.value.pageSize
                val startIndex = (currentPage + 1) * pageSize
                
                // Get all streams and paginate
                val allStreams = localRepository.getAllStreams().let { flow ->
                    var streams = emptyList<Stream>()
                    flow.collect { streams = it }
                    streams
                }
                
                val nextPageStreams = allStreams.drop(startIndex).take(pageSize)
                val hasMore = startIndex + pageSize < allStreams.size
                
                if (nextPageStreams.isNotEmpty()) {
                    val updatedStreams = _uiState.value.streams + nextPageStreams
                    _uiState.value = _uiState.value.copy(
                        streams = updatedStreams,
                        currentPage = currentPage + 1,
                        hasMoreStreams = hasMore,
                        isLoadingMore = false
                    )
                    println("🔍 Loaded more streams: ${nextPageStreams.size} (total: ${updatedStreams.size})")
                } else {
                    _uiState.value = _uiState.value.copy(
                        hasMoreStreams = false,
                        isLoadingMore = false
                    )
                }
            } catch (e: Exception) {
                println("❌ Failed to load more streams: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isLoadingMore = false,
                    error = e.message ?: "Failed to load more streams"
                )
            }
        }
    }
    
    fun applyFilters(filterOptions: FilterOptions) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            _currentFilters.value = filterOptions
            
            try {
                Log.d("StreamsViewModel", "🔍 Applying filters: $filterOptions")
                
                // Get all streams first
                val allStreams = localRepository.getAllStreamsSync()
                
                // Apply filters
                var filteredStreams = allStreams
                
                // Category filter
                if (filterOptions.category != "All") {
                    filteredStreams = filteredStreams.filter { it.category == filterOptions.category }
                }
                
                // Language filter
                if (filterOptions.language != "All") {
                    filteredStreams = filteredStreams.filter { it.language == filterOptions.language }
                }
                
                // Country filter
                if (filterOptions.country != "All") {
                    filteredStreams = filteredStreams.filter { it.country == filterOptions.country }
                }
                
                // Status filter
                when (filterOptions.status) {
                    "Working" -> filteredStreams = filteredStreams.filter { it.isWorking }
                    "Broken" -> filteredStreams = filteredStreams.filter { !it.isWorking }
                    // "All" - no filtering needed
                }
                
                // Sort streams
                filteredStreams = when (filterOptions.sortBy) {
                    "Title" -> filteredStreams.sortedBy { it.title.lowercase() }
                    "Views" -> filteredStreams.sortedByDescending { it.viewCount }
                    "Likes" -> filteredStreams.sortedByDescending { it.likeCount }
                    "Favorites" -> filteredStreams.sortedByDescending { it.favoriteCount }
                    else -> filteredStreams
                }
                
                // Take first 20 for initial display
                val initialStreams = filteredStreams.take(20)
                
                Log.d("StreamsViewModel", "🔍 Filtered to ${filteredStreams.size} streams, showing first ${initialStreams.size}")
                
                _uiState.value = _uiState.value.copy(
                    streams = initialStreams,
                    isLoading = false,
                    error = null,
                    hasMoreStreams = filteredStreams.size > 20,
                    currentPage = 0
                )
            } catch (e: Exception) {
                Log.e("StreamsViewModel", "❌ Failed to apply filters: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to apply filters"
                )
            }
        }
    }
    
    fun loadAvailableFilterOptions() {
        viewModelScope.launch {
            try {
                Log.d("StreamsViewModel", "🔍 Loading available filter options...")
                
                val allStreams = localRepository.getAllStreamsSync()
                
                val categories = allStreams.map { it.category }
                    .filterNotNull()
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
                val languages = allStreams.map { it.language }
                    .filterNotNull()
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
                val countries = allStreams.map { it.country }
                    .filterNotNull()
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
                
                Log.d("StreamsViewModel", "🔍 Found ${categories.size} categories, ${languages.size} languages, ${countries.size} countries")
                
                _availableFilterOptions.value = FilterOptionsData(
                    categories = categories,
                    languages = languages,
                    countries = countries
                )
            } catch (e: Exception) {
                Log.e("StreamsViewModel", "❌ Failed to load filter options: ${e.message}", e)
            }
        }
    }
    
    fun clearFilters() {
        applyFilters(FilterOptions())
    }
    
    fun toggleFavorite(stream: Stream) {
        viewModelScope.launch {
            try {
                localRepository.toggleFavorite(stream)
                
                // Update the stream in the current list
                val updatedStreams = _uiState.value.streams.map { s ->
                    if (s.id == stream.id) {
                        val isFavorited = localRepository.isFavorite(stream.id)
                        s.copy(userFavorited = isFavorited)
                    } else s
                }
                _uiState.value = _uiState.value.copy(streams = updatedStreams)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Failed to update favorite: ${e.message}")
            }
        }
    }
    
    // Debug method to check database state
    fun debugDatabaseState() {
        viewModelScope.launch {
            try {
                val hasStreams = localRepository.hasStreams()
                val streamCount = localRepository.getStreamsCount()
                println("🔍 Debug: hasStreams=$hasStreams, streamCount=$streamCount")
                
                if (streamCount > 0) {
                    val allStreams = localRepository.getAllStreams().let { flow ->
                        var streams = emptyList<Stream>()
                        flow.collect { streams = it }
                        streams
                    }
                    println("🔍 Debug: Found ${allStreams.size} streams in database")
                    allStreams.take(3).forEach { stream ->
                        println("🔍 Debug: Stream: ${stream.title} (${stream.id})")
                    }
                }
            } catch (e: Exception) {
                println("❌ Debug error: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    // Force reload streams (for debugging)
    fun forceReloadStreams() {
        viewModelScope.launch {
            try {
                println("🔄 Force reloading streams...")
                // Clear and reseed database
                localRepository.clearAllData()
                localRepository.seedStreams(BundledStreamData.streams)
                loadStreamsFromLocal()
            } catch (e: Exception) {
                println("❌ Force reload failed: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    // Test method to force load bundled streams
    fun testLoadBundledStreams() {
        viewModelScope.launch {
            try {
                println("🧪 Testing bundled streams loading...")
                localRepository.clearAllData()
                localRepository.seedStreams(BundledStreamData.streams)
                loadStreamsFromLocal()
            } catch (e: Exception) {
                println("❌ Test bundled streams failed: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    // Test method to force load M3U streams
    fun testLoadM3UStreams() {
        viewModelScope.launch {
            try {
                println("🧪 Testing M3U streams loading...")
                localRepository.clearAllData()
                
                // Load streams in batches to prevent UI freeze
                val streamDataLoader = StreamDataLoader(context)
                val allStreams = streamDataLoader.loadStreamsFromAssets()
                println("🧪 Loaded ${allStreams.size} streams from M3U files")
                
                // Seed in batches of 1000 to prevent UI freeze
                val batchSize = 1000
                val batches = allStreams.chunked(batchSize)
                
                for ((index, batch) in batches.withIndex()) {
                    println("🧪 Seeding batch ${index + 1}/${batches.size} (${batch.size} streams)")
                    localRepository.seedStreams(batch)
                    
                    // Small delay to prevent UI freeze
                    kotlinx.coroutines.delay(100)
                }
                
                println("🧪 Finished seeding all ${allStreams.size} streams")
                loadStreamsFromLocal()
            } catch (e: Exception) {
                println("❌ Test M3U streams failed: ${e.message}")
                e.printStackTrace()
            }
        }
    }
}

data class StreamsUiState(
    val streams: List<Stream> = emptyList(),
    val pagination: com.streamz.data.PaginationData? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMoreStreams: Boolean = true,
    val currentPage: Int = 0,
    val pageSize: Int = 20,
    val error: String? = null
)

data class FilterOptionsData(
    val categories: List<String> = emptyList(),
    val languages: List<String> = emptyList(),
    val countries: List<String> = emptyList()
)