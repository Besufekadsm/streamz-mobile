package com.streamz.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class FilterOptions(
    val category: String = "All",
    val language: String = "All", 
    val country: String = "All",
    val status: String = "All", // All, Working, Broken
    val sortBy: String = "Title" // Title, Views, Likes, Favorites
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onApplyFilters: (FilterOptions) -> Unit,
    currentFilters: FilterOptions = FilterOptions(),
    availableCategories: List<String> = emptyList(),
    availableLanguages: List<String> = emptyList(),
    availableCountries: List<String> = emptyList(),
    modifier: Modifier = Modifier
) {
    var localFilters by remember { mutableStateOf(currentFilters) }
    
    // Update local filters when current filters change
    LaunchedEffect(currentFilters) {
        localFilters = currentFilters
    }
    
    if (isOpen) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = rememberModalBottomSheetState(),
            content = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Filter Streams",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Close",
                                tint = Color.White
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Filter sections - using Column instead of LazyColumn
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Category Filter
                        FilterSection(
                            title = "Category",
                            options = listOf("All") + availableCategories,
                            selectedOption = localFilters.category,
                            onOptionSelected = { localFilters = localFilters.copy(category = it) }
                        )
                        
                        // Language Filter
                        FilterSection(
                            title = "Language", 
                            options = listOf("All") + availableLanguages,
                            selectedOption = localFilters.language,
                            onOptionSelected = { localFilters = localFilters.copy(language = it) }
                        )
                        
                        // Country Filter
                        FilterSection(
                            title = "Country",
                            options = listOf("All") + availableCountries,
                            selectedOption = localFilters.country,
                            onOptionSelected = { localFilters = localFilters.copy(country = it) }
                        )
                        
                        // Status Filter
                        FilterSection(
                            title = "Status",
                            options = listOf("All", "Working", "Broken"),
                            selectedOption = localFilters.status,
                            onOptionSelected = { localFilters = localFilters.copy(status = it) }
                        )
                        
                        // Sort Options
                        FilterSection(
                            title = "Sort By",
                            options = listOf("Title", "Views", "Likes", "Favorites"),
                            selectedOption = localFilters.sortBy,
                            onOptionSelected = { localFilters = localFilters.copy(sortBy = it) }
                        )
                        
                        // Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    localFilters = FilterOptions()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Clear All")
                            }
                            
                            Button(
                                onClick = {
                                    onApplyFilters(localFilters)
                                    onDismiss()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text("Apply Filters")
                            }
                        }
                        
                        // Add bottom padding for navigation bar
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        )
    }
}

@Composable
private fun FilterSection(
    title: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = option == selectedOption,
                            onClick = { onOptionSelected(option) }
                        )
                        .padding(vertical = 8.dp, horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = option == selectedOption,
                        onClick = { onOptionSelected(option) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = MaterialTheme.colorScheme.primary,
                            unselectedColor = Color.Gray
                        )
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = option,
                        color = if (option == selectedOption) Color.White else Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
