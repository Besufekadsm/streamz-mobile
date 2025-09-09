package com.streamz.local

import android.content.Context
import com.streamz.data.Stream
import java.io.InputStream
import java.util.UUID

class StreamDataLoader(private val context: Context) {
    
    private val m3uParser = M3UParser()
    
    fun loadStreamsFromAssets(): List<Stream> {
        val allStreams = mutableListOf<Stream>()
        
        try {
            // List all M3U files in assets/streams folder
            val assetManager = context.assets
            val streamFiles = assetManager.list("streams")
            
            if (streamFiles != null) {
                for (fileName in streamFiles) {
                    if (fileName.endsWith(".m3u")) {
                        try {
                            val inputStream = assetManager.open("streams/$fileName")
                            val m3uStreams = m3uParser.parseM3UFromInputStream(inputStream)
                            
                            // Convert M3U streams to our Stream data class
                            val convertedStreams = m3uStreams.map { m3uStream ->
                                convertM3UStreamToStream(m3uStream, fileName)
                            }
                            
                            allStreams.addAll(convertedStreams)
                            println("✅ Loaded ${convertedStreams.size} streams from $fileName")
                            
                        } catch (e: Exception) {
                            println("❌ Failed to load $fileName: ${e.message}")
                            e.printStackTrace()
                        }
                    }
                }
            }
            
            println("✅ Total loaded ${allStreams.size} streams from assets")
            
        } catch (e: Exception) {
            println("❌ Failed to load streams from assets: ${e.message}")
            e.printStackTrace()
        }
        
        return allStreams
    }
    
    private fun convertM3UStreamToStream(m3uStream: M3UStream, fileName: String): Stream {
        return Stream(
            id = generateStreamId(m3uStream.title, m3uStream.url),
            title = m3uStream.title,
            url = m3uStream.url,
            logoUrl = m3uStream.logoUrl,
            category = m3uStream.groupTitle ?: extractCategoryFromFileName(fileName),
            language = m3uStream.language ?: "Unknown",
            country = m3uStream.country ?: extractCountryFromFileName(fileName),
            isWorking = true, // Assume working initially
            viewCount = 0,
            likeCount = 0,
            favoriteCount = 0,
            createdAt = System.currentTimeMillis().toString(),
            userLiked = false,
            userFavorited = false
        )
    }
    
    private fun generateStreamId(title: String, url: String): String {
        // Create a unique ID based on title and URL
        val combined = "$title-$url"
        return UUID.nameUUIDFromBytes(combined.toByteArray()).toString()
    }
    
    private fun extractCategoryFromFileName(fileName: String): String {
        // Extract category from filename (e.g., "news.m3u" -> "News")
        val nameWithoutExtension = fileName.replace(".m3u", "")
        return nameWithoutExtension.split("_").joinToString(" ") { 
            it.replaceFirstChar { char -> char.uppercaseChar() }
        }
    }
    
    private fun extractCountryFromFileName(fileName: String): String {
        // Extract country from filename (e.g., "afghanistan.m3u" -> "Afghanistan")
        val nameWithoutExtension = fileName.replace(".m3u", "")
        return nameWithoutExtension.split("_").joinToString(" ") { 
            it.replaceFirstChar { char -> char.uppercaseChar() }
        }
    }
}
