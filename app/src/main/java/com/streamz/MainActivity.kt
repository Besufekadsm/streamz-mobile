package com.streamz

import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.streamz.data.Stream
import com.streamz.local.LocalStreamRepository
import com.streamz.local.DatabaseInitializer
import com.streamz.navigation.*
import com.streamz.ui.screens.*
import com.streamz.ui.theme.StreamzTheme
import com.streamz.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StreamzTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val coroutineScope = rememberCoroutineScope()
    var currentRoute by remember { mutableStateOf(Screen.Home.route) }
    
    Log.d("MainScreen", "Starting main app")
    
    val streamsViewModel: StreamsViewModel = viewModel()
    val favoritesViewModel: FavoritesViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()
    
    // Get local favorites count
    val localRepository = remember { LocalStreamRepository(context) }
    var favoritesCount by remember { mutableStateOf(0) }
    
    // Load favorites count
    LaunchedEffect(Unit) {
        Log.d("MainScreen", "Loading favorites count")
        favoritesCount = localRepository.getFavoriteCount()
    }
    
    // Handle orientation changes
    LaunchedEffect(configuration.orientation) {
        when (configuration.orientation) {
            Configuration.ORIENTATION_LANDSCAPE -> {
                // Allow landscape for video playback
            }
            Configuration.ORIENTATION_PORTRAIT -> {
                // Default portrait mode
            }
        }
    }
    
    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                currentRoute = currentRoute,
                onNavigate = { route -> currentRoute = route },
                favoritesCount = favoritesCount
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentRoute) {
                Screen.Home.route -> {
                    StreamsScreen(
                        onStreamClick = { stream ->
                            val intent = Intent(context, VideoPlayerActivity::class.java).apply {
                                putExtra("stream_url", stream.url)
                                putExtra("stream_title", stream.title)
                            }
                            context.startActivity(intent)
                        },
                        onFavoriteClick = { stream ->
                            streamsViewModel.toggleFavorite(stream)
                            // Update favorites count
                            coroutineScope.launch {
                                favoritesCount = localRepository.getFavoriteCount()
                            }
                        },
                        viewModel = streamsViewModel,
                        settingsViewModel = settingsViewModel
                    )
                }
                Screen.Favorites.route -> {
                    FavoritesScreen(
                        onStreamClick = { stream ->
                            val intent = Intent(context, VideoPlayerActivity::class.java).apply {
                                putExtra("stream_url", stream.url)
                                putExtra("stream_title", stream.title)
                            }
                            context.startActivity(intent)
                        },
                        onFavoriteClick = { stream ->
                            favoritesViewModel.removeFavorite(stream)
                            // Update favorites count
                            coroutineScope.launch {
                                favoritesCount = localRepository.getFavoriteCount()
                            }
                        },
                        viewModel = favoritesViewModel
                    )
                }
                Screen.Settings.route -> {
                    SettingsScreen(viewModel = settingsViewModel)
                }
            }
        }
    }
}