package com.streamz.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import android.util.Log
import com.streamz.data.Stream
import com.streamz.ui.components.StreamCard
import com.streamz.ui.components.FilterSheet
import com.streamz.ui.components.FilterOptions
import com.streamz.viewmodel.SettingsViewModel
import com.streamz.viewmodel.StreamsViewModel
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreamsScreen(
    onStreamClick: (Stream) -> Unit,
    onFavoriteClick: (Stream) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StreamsViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val settingsState by settingsViewModel.uiState.collectAsState()
    val currentFilters by viewModel.currentFilters.collectAsState()
    val availableFilterOptions by viewModel.availableFilterOptions.collectAsState()
    
    // Debug logging
    Log.d("StreamsScreen", "UI State - isLoading: ${uiState.isLoading}")
    Log.d("StreamsScreen", "UI State - streams count: ${uiState.streams.size}")
    Log.d("StreamsScreen", "UI State - error: ${uiState.error}")
    
    val listState = rememberLazyGridState()
    var searchQuery by remember { mutableStateOf("") }
    var showSearchBar by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    
    // Load available filter options when screen loads
    LaunchedEffect(Unit) {
        viewModel.loadAvailableFilterOptions()
    }
    
    // Responsive grid columns based on screen size
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val columns = when {
        screenWidth > 1200.dp -> 6
        screenWidth > 900.dp -> 5
        screenWidth > 600.dp -> 4
        screenWidth > 400.dp -> 3
        else -> 2
    }
    
    // Apply filters based on settings
    LaunchedEffect(settingsState.selectedLanguage, settingsState.selectedCategory, settingsState.showBrokenStreams) {
        when {
            settingsState.selectedLanguage != "All" && settingsState.selectedCategory != "All" -> {
                // For now, prioritize language filter (we can enhance this later)
                viewModel.filterByLanguage(settingsState.selectedLanguage)
            }
            settingsState.selectedLanguage != "All" -> {
                viewModel.filterByLanguage(settingsState.selectedLanguage)
            }
            settingsState.selectedCategory != "All" -> {
                viewModel.filterByCategory(settingsState.selectedCategory)
            }
            else -> {
                viewModel.loadStreamsFromLocal()
            }
        }
    }
    
    // Handle scroll to load more
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { lastVisibleIndex ->
                if (lastVisibleIndex != null && lastVisibleIndex >= uiState.streams.size - 5) {
                    viewModel.loadMoreStreams()
                }
            }
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Streamz",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 32.sp
            )
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { showFilterSheet = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filter",
                        tint = Color.White
                    )
                }
                
                IconButton(
                    onClick = { showSearchBar = !showSearchBar }
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.White
                    )
                }
            }
        }
        
        // Filter Status Indicator
        val hasActiveFilters = currentFilters.category != "All" || 
                               currentFilters.language != "All" || 
                               currentFilters.country != "All" || 
                               currentFilters.status != "All" ||
                               currentFilters.sortBy != "Title"
        
        if (hasActiveFilters) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filters Active",
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Medium
                    )
                    
                    TextButton(
                        onClick = { viewModel.clearFilters() }
                    ) {
                        Text(
                            text = "Clear",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        
        // Quick Filter Chips
        if (availableFilterOptions.categories.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val quickFilters = listOf("All", "Sports", "News", "Entertainment", "Music", "Movies")
                val availableQuickFilters = quickFilters.filter { 
                    it == "All" || availableFilterOptions.categories.contains(it) 
                }
                
                items(availableQuickFilters.size) { index ->
                    val filter = availableQuickFilters[index]
                    FilterChip(
                        onClick = { 
                            viewModel.applyFilters(currentFilters.copy(category = filter))
                        },
                        label = { Text(filter) },
                        selected = currentFilters.category == filter,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = Color.White
                        )
                    )
                }
            }
        }
        
        // Search Bar
        if (showSearchBar) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { 
                    searchQuery = it
                    viewModel.searchStreams(it)
                },
                placeholder = { Text("Search streams...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
        }
        
        // Error message
        uiState.error?.let { error ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    text = error,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
        
        // Streams Grid
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                state = listState,
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(uiState.streams) { index, stream ->
                    StreamCard(
                        stream = stream,
                        onClick = onStreamClick,
                        onFavoriteClick = onFavoriteClick,
                        isFocused = false,
                        isCompact = screenWidth < 600.dp
                    )
                }
                
                // Load more button
                if (uiState.hasMoreStreams && uiState.streams.isNotEmpty()) {
                    item(span = { GridItemSpan(columns) }) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (uiState.isLoadingMore) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Loading more streams...",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Button(
                                        onClick = { viewModel.loadMoreStreams() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        )
                                    ) {
                                        Text("Load More Streams")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            // Loading indicator
            if (uiState.isLoading && uiState.streams.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        
        // Filter Sheet
        FilterSheet(
            isOpen = showFilterSheet,
            onDismiss = { showFilterSheet = false },
            onApplyFilters = { filterOptions ->
                viewModel.applyFilters(filterOptions)
            },
            currentFilters = currentFilters,
            availableCategories = availableFilterOptions.categories,
            availableLanguages = availableFilterOptions.languages,
            availableCountries = availableFilterOptions.countries
        )
    }
}
