package com.streamz.local

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.streamz.data.Stream
import java.io.IOException

class JsonStreamDataLoader(private val context: Context) {
    
    fun loadStreamsFromAssets(): List<Stream> {
        return try {
            Log.d("JsonStreamDataLoader", "Starting to load JSON file...")
            
            // Use streaming approach to handle large files better
            val jsonString = context.assets.open("streams_data.json").bufferedReader().use { reader ->
                Log.d("JsonStreamDataLoader", "Reading JSON file...")
                reader.readText()
            }
            Log.d("JsonStreamDataLoader", "JSON file loaded, size: ${jsonString.length} characters")
            
            val gson = Gson()
            val type = object : TypeToken<List<StreamData>>() {}.type
            Log.d("JsonStreamDataLoader", "Parsing JSON...")
            
            val streamDataList: List<StreamData> = try {
                gson.fromJson(jsonString, type)
            } catch (e: Exception) {
                Log.e("JsonStreamDataLoader", "JSON parsing failed: ${e.message}", e)
                throw e
            }
            
            Log.d("JsonStreamDataLoader", "JSON parsed successfully, found ${streamDataList.size} streams")
            
            val streams = streamDataList.mapIndexedNotNull { index, data ->
                try {
                    // Validate required fields
                    if (data.title.isNullOrBlank() || data.url.isNullOrBlank()) {
                        Log.w("JsonStreamDataLoader", "Skipping stream with missing title or URL: ${data.title}")
                        null
                    } else {
                        // Generate unique ID to prevent duplicates
                        val uniqueId = "${data.id ?: "stream"}_${index}_${System.currentTimeMillis()}"
                        
                        Stream(
                            id = uniqueId,
                            title = data.title,
                            url = data.url,
                            logoUrl = data.tvgLogo,
                            category = data.category ?: "General",
                            language = data.language ?: "Unknown",
                            country = data.country ?: "Unknown",
                            isWorking = true,
                            viewCount = 0,
                            likeCount = 0,
                            favoriteCount = 0,
                            createdAt = System.currentTimeMillis().toString(),
                            userLiked = false,
                            userFavorited = false
                        )
                    }
                } catch (e: Exception) {
                    Log.e("JsonStreamDataLoader", "Error converting stream: ${e.message}", e)
                    null
                }
            }
            
            // Verify all IDs are unique (should be 0 duplicates now)
            val uniqueIds = streams.map { it.id }.toSet()
            val duplicateCount = streams.size - uniqueIds.size
            if (duplicateCount > 0) {
                Log.w("JsonStreamDataLoader", "WARNING: Still found $duplicateCount duplicate IDs in streams")
            } else {
                Log.d("JsonStreamDataLoader", "✅ All ${streams.size} streams have unique IDs")
            }
            
            Log.d("JsonStreamDataLoader", "Converted to ${streams.size} Stream objects (filtered from ${streamDataList.size} raw entries)")
            Log.d("JsonStreamDataLoader", "Unique IDs: ${uniqueIds.size}, Duplicates: $duplicateCount")
            streams
        } catch (e: IOException) {
            Log.e("JsonStreamDataLoader", "Failed to load streams from JSON: ${e.message}", e)
            emptyList()
        } catch (e: Exception) {
            Log.e("JsonStreamDataLoader", "Unexpected error loading streams: ${e.message}", e)
            emptyList()
        }
    }
}

data class StreamData(
    val id: String,
    val title: String,
    val url: String,
    val country: String,
    val category: String,
    val language: String,
    val duration: String,
    val tvgId: String,
    val tvgName: String,
    val tvgLogo: String,
    val groupTitle: String
)
