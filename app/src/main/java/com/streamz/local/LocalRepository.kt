package com.streamz.local

import android.content.Context
import android.util.Log
import com.streamz.data.Stream
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalStreamRepository(private val context: Context) {
    
    private val database = StreamzDatabase.getDatabase(context)
    private val streamDao = database.streamDao()
    private val favoriteDao = database.favoriteDao()
    
    // Convert LocalStream to Stream
    private fun LocalStream.toStream(): Stream {
        return Stream(
            id = this.id,
            title = this.title,
            url = this.url,
            logoUrl = this.logoUrl,
            category = this.category,
            language = this.language,
            country = this.country,
            isWorking = this.isWorking,
            viewCount = this.viewCount,
            likeCount = this.likeCount,
            favoriteCount = this.favoriteCount,
            createdAt = this.createdAt,
            userLiked = this.userLiked,
            userFavorited = this.userFavorited
        )
    }
    
    // Convert Stream to LocalStream
    private fun Stream.toLocalStream(): LocalStream {
        return LocalStream(
            id = this.id,
            title = this.title,
            url = this.url,
            logoUrl = this.logoUrl,
            category = this.category,
            language = this.language,
            country = this.country,
            isWorking = this.isWorking,
            viewCount = this.viewCount,
            likeCount = this.likeCount,
            favoriteCount = this.favoriteCount,
            createdAt = this.createdAt,
            userLiked = this.userLiked,
            userFavorited = this.userFavorited
        )
    }
    
    // Stream operations - Local First Approach
    suspend fun insertStream(stream: Stream) {
        streamDao.insertStream(stream.toLocalStream())
    }
    
    suspend fun insertStreams(streams: List<Stream>) {
        Log.d("LocalRepository", "Inserting ${streams.size} streams into database")
        streamDao.insertStreams(streams.map { it.toLocalStream() })
        Log.d("LocalRepository", "Inserted ${streams.size} streams into database")
    }
    
    suspend fun updateStream(stream: Stream) {
        streamDao.updateStream(stream.toLocalStream())
    }
    
    suspend fun upsertStreams(streams: List<Stream>) {
        // Insert or update streams - this will replace existing ones
        streamDao.insertStreams(streams.map { it.toLocalStream() })
    }
    
    suspend fun getStreamById(streamId: String): Stream? {
        return streamDao.getStreamById(streamId)?.toStream()
    }
    
    fun getAllStreams(): Flow<List<Stream>> {
        return streamDao.getAllStreams().map { localStreams ->
            localStreams.map { it.toStream() }
        }
    }
    
    suspend fun getAllStreamsSync(): List<Stream> {
        return try {
            val localStreams = streamDao.getAllStreamsSync()
            Log.d("LocalRepository", "getAllStreamsSync: loaded ${localStreams.size} streams")
            localStreams.map { it.toStream() }
        } catch (e: Exception) {
            Log.e("LocalRepository", "getAllStreamsSync failed: ${e.message}", e)
            emptyList()
        }
    }
    
    suspend fun getStreamsCount(): Int {
        return try {
            val count = streamDao.getStreamCount()
            Log.d("LocalRepository", "getStreamsCount: $count")
            count
        } catch (e: Exception) {
            Log.e("LocalRepository", "getStreamsCount failed: ${e.message}", e)
            0
        }
    }
    
    suspend fun getWorkingStreamsCount(): Int {
        return try {
            val count = streamDao.getWorkingStreamsCount()
            Log.d("LocalRepository", "getWorkingStreamsCount: $count")
            count
        } catch (e: Exception) {
            Log.e("LocalRepository", "getWorkingStreamsCount failed: ${e.message}", e)
            0
        }
    }
    
    suspend fun hasStreams(): Boolean {
        return try {
            val count = getStreamsCount()
            Log.d("LocalRepository", "hasStreams: count = $count")
            count > 0
        } catch (e: Exception) {
            Log.e("LocalRepository", "hasStreams failed: ${e.message}", e)
            false
        }
    }
    
    // Search and filter operations
    suspend fun searchStreams(query: String): List<Stream> {
        return streamDao.searchStreams(query).map { it.toStream() }
    }
    
    suspend fun getStreamsByCategory(category: String): List<Stream> {
        return streamDao.getStreamsByCategory(category).map { it.toStream() }
    }
    
    suspend fun getStreamsByLanguage(language: String): List<Stream> {
        return streamDao.getStreamsByLanguage(language).map { it.toStream() }
    }
    
    suspend fun getStreamsByCountry(country: String): List<Stream> {
        return streamDao.getStreamsByCountry(country).map { it.toStream() }
    }
    
    suspend fun getWorkingStreams(): List<Stream> {
        return streamDao.getWorkingStreams().map { it.toStream() }
    }
    
    suspend fun getBrokenStreams(): List<Stream> {
        return streamDao.getBrokenStreams().map { it.toStream() }
    }
    
    // Favorite operations
    suspend fun addToFavorites(stream: Stream) {
        // Insert stream if not exists
        streamDao.insertStream(stream.toLocalStream())
        
        // Add to favorites
        favoriteDao.insertFavorite(Favorite(streamId = stream.id))
        
        // Update stream's favorite status
        val updatedStream = stream.copy(userFavorited = true)
        streamDao.updateStream(updatedStream.toLocalStream())
    }
    
    suspend fun removeFromFavorites(streamId: String) {
        // Remove from favorites
        favoriteDao.deleteFavoriteById(streamId)
        
        // Update stream's favorite status
        val stream = streamDao.getStreamById(streamId)
        if (stream != null) {
            val updatedStream = stream.copy(userFavorited = false).toStream()
            streamDao.updateStream(updatedStream.toLocalStream())
        }
    }
    
    suspend fun toggleFavorite(stream: Stream) {
        val isFavorited = favoriteDao.getFavoriteById(stream.id) != null
        
        if (isFavorited) {
            removeFromFavorites(stream.id)
        } else {
            addToFavorites(stream)
        }
    }
    
    fun getFavorites(): Flow<List<Stream>> {
        return favoriteDao.getFavoriteStreams().map { localStreams ->
            localStreams.map { it.toStream() }
        }
    }
    
    suspend fun isFavorite(streamId: String): Boolean {
        return favoriteDao.getFavoriteById(streamId) != null
    }
    
    suspend fun getFavoriteCount(): Int {
        return favoriteDao.getFavoriteCount()
    }
    
    // Data management
    suspend fun clearAllData() {
        streamDao.deleteAllStreams()
        favoriteDao.deleteAllFavorites()
    }
    
    suspend fun clearFavoritesOnly() {
        favoriteDao.deleteAllFavorites()
    }
    
    // Seed data operations
    suspend fun seedStreams(streams: List<Stream>) {
        Log.d("LocalRepository", "Seeding ${streams.size} streams")
        insertStreams(streams)
        Log.d("LocalRepository", "Successfully seeded ${streams.size} streams")
    }
    
    suspend fun updateStreamsFromApi(apiStreams: List<Stream>) {
        // Only update streams that don't exist locally or have newer data
        val localStreams = streamDao.getAllStreams().let { flow ->
            var streams = emptyList<LocalStream>()
            flow.collect { streams = it }
            streams.map { it.toStream() }
        }
        
        val localStreamMap = localStreams.associateBy { it.id }
        val streamsToUpdate = mutableListOf<Stream>()
        
        for (apiStream in apiStreams) {
            val localStream = localStreamMap[apiStream.id]
            if (localStream == null || shouldUpdateStream(localStream, apiStream)) {
                streamsToUpdate.add(apiStream)
            }
        }
        
        if (streamsToUpdate.isNotEmpty()) {
            upsertStreams(streamsToUpdate)
        }
    }
    
    private fun shouldUpdateStream(local: Stream, api: Stream): Boolean {
        // Update if any of these fields have changed
        return local.title != api.title ||
                local.url != api.url ||
                local.logoUrl != api.logoUrl ||
                local.category != api.category ||
                local.language != api.language ||
                local.country != api.country ||
                local.isWorking != api.isWorking ||
                local.viewCount != api.viewCount ||
                local.likeCount != api.likeCount ||
                local.favoriteCount != api.favoriteCount
    }
}
