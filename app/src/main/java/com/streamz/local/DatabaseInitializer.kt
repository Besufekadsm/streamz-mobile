package com.streamz.local

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DatabaseInitializer(private val context: Context) {
    
    private val localRepository = LocalStreamRepository(context)
    private val firstLaunchManager = FirstLaunchManager(context)
    private val streamDataLoader = StreamDataLoader(context)
    
    fun initializeDatabase() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Check if this is the first launch
                if (firstLaunchManager.isFirstLaunch()) {
                    println("🚀 First launch detected - seeding database with M3U files")
                    
                    // Load streams from M3U files in assets
                    val streams = streamDataLoader.loadStreamsFromAssets()
                    
                    if (streams.isNotEmpty()) {
                        // Seed database with real stream data
                        localRepository.seedStreams(streams)
                        println("✅ Database seeded with ${streams.size} streams from M3U files")
                        
                        // Mark first launch as complete
                        firstLaunchManager.markFirstLaunchComplete()
                    } else {
                        println("⚠️ No streams found in assets - using bundled data as fallback")
                        localRepository.seedStreams(BundledStreamData.streams)
                        firstLaunchManager.markFirstLaunchComplete()
                    }
                } else {
                    println("✅ Not first launch - database already initialized")
                }
            } catch (e: Exception) {
                println("❌ Failed to initialize database: ${e.message}")
                e.printStackTrace()
                
                // Fallback to bundled data if M3U loading fails
                try {
                    if (!localRepository.hasStreams()) {
                        localRepository.seedStreams(BundledStreamData.streams)
                        println("✅ Fallback: Database seeded with bundled streams")
                    }
                } catch (fallbackError: Exception) {
                    println("❌ Fallback also failed: ${fallbackError.message}")
                }
            }
        }
    }
    
    suspend fun updateFromApi(apiStreams: List<com.streamz.data.Stream>) {
        try {
            localRepository.updateStreamsFromApi(apiStreams)
            println("✅ Updated streams from API")
        } catch (e: Exception) {
            println("❌ Failed to update streams from API: ${e.message}")
            e.printStackTrace()
        }
    }
    
    suspend fun refreshStreams() {
        try {
            // This would typically fetch from API and update local database
            // For now, we'll just ensure bundled data is present
            if (!localRepository.hasStreams()) {
                localRepository.seedStreams(BundledStreamData.streams)
            }
        } catch (e: Exception) {
            println("❌ Failed to refresh streams: ${e.message}")
            e.printStackTrace()
        }
    }
    
    // Method to reset first launch (for testing)
    fun resetFirstLaunch() {
        firstLaunchManager.resetFirstLaunch()
    }
}
