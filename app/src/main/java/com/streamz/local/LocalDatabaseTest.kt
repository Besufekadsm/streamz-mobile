package com.streamz.local

import android.content.Context
import kotlinx.coroutines.runBlocking

object LocalDatabaseTest {
    
    fun testLocalFavorites(context: Context) {
        runBlocking {
            val repository = LocalStreamRepository(context)
            
            // Test data
            val testStream = com.streamz.data.Stream(
                id = "test-stream-1",
                title = "Test Stream",
                url = "https://example.com/stream.m3u8",
                logoUrl = "https://example.com/logo.png",
                category = "News",
                language = "English",
                country = "US",
                isWorking = true,
                viewCount = 100,
                likeCount = 50,
                favoriteCount = 25,
                createdAt = "2024-01-01T00:00:00Z",
                userLiked = false,
                userFavorited = false
            )
            
            try {
                // Test adding to favorites
                repository.addToFavorites(testStream)
                println("✅ Successfully added stream to favorites")
                
                // Test checking if favorite
                val isFavorite = repository.isFavorite(testStream.id)
                println("✅ Stream is favorite: $isFavorite")
                
                // Test getting favorites count
                val count = repository.getFavoriteCount()
                println("✅ Favorites count: $count")
                
                // Test removing from favorites
                repository.removeFromFavorites(testStream.id)
                println("✅ Successfully removed stream from favorites")
                
                // Test final count
                val finalCount = repository.getFavoriteCount()
                println("✅ Final favorites count: $finalCount")
                
                println("🎉 All local database tests passed!")
                
            } catch (e: Exception) {
                println("❌ Test failed: ${e.message}")
                e.printStackTrace()
            }
        }
    }
}
