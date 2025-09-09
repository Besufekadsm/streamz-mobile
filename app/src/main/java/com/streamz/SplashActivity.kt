package com.streamz

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.streamz.ui.theme.StreamzTheme
import com.streamz.viewmodel.SplashViewModel
import kotlinx.coroutines.delay

class SplashActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("SplashActivity", "=== SPLASH ACTIVITY STARTED ===")
        Log.d("SplashActivity", "onCreate called")
        
        enableEdgeToEdge()
        
        setContent {
            Log.d("SplashActivity", "setContent called")
            StreamzTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SplashScreen(
                        onNavigateToMain = {
                            Log.d("SplashActivity", "=== NAVIGATING TO MAIN ACTIVITY ===")
                            val intent = Intent(this@SplashActivity, MainActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SplashScreen(
    onNavigateToMain: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = viewModel()
) {
    Log.d("SplashScreen", "=== SPLASH SCREEN COMPOSABLE CREATED ===")
    
    val uiState by viewModel.uiState.collectAsState()
    
    Log.d("SplashScreen", "UI State - isLoading: ${uiState.isLoading}")
    Log.d("SplashScreen", "UI State - isSeedingDatabase: ${uiState.isSeedingDatabase}")
    Log.d("SplashScreen", "UI State - isInitialized: ${uiState.isInitialized}")
    Log.d("SplashScreen", "UI State - error: ${uiState.error}")
    
    // Navigate to main screen when initialization is complete
    LaunchedEffect(uiState.isInitialized) {
        Log.d("SplashScreen", "LaunchedEffect triggered - isInitialized: ${uiState.isInitialized}")
        if (uiState.isInitialized) {
            Log.d("SplashScreen", "=== INITIALIZATION COMPLETE - NAVIGATING TO MAIN ===")
            onNavigateToMain()
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App Logo/Title
            Text(
                text = "Streamz",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            // Loading indicator
            if (uiState.isLoading) {
                Log.d("SplashScreen", "Showing loading indicator")
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            // Status text
            when {
                uiState.isSeedingDatabase -> {
                    Log.d("SplashScreen", "Showing seeding database status")
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Setting up database...",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${uiState.streamsSeeded} / ${uiState.totalStreamsToSeed} streams",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "${uiState.seedingProgress}%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        // Progress bar
                        LinearProgressIndicator(
                            progress = uiState.seedingProgress / 100f,
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .height(6.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
                uiState.isLoading -> {
                    Log.d("SplashScreen", "Showing loading status")
                    Text(
                        text = "Loading...",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                uiState.error != null -> {
                    Log.d("SplashScreen", "Showing error status: ${uiState.error}")
                    Text(
                        text = "Error: ${uiState.error}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                else -> {
                    Log.d("SplashScreen", "Showing ready status")
                    Text(
                        text = "Ready!",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}