package com.streamz.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StreamDao {
    
    @Query("SELECT * FROM local_streams")
    fun getAllStreams(): Flow<List<LocalStream>>
    
    @Query("SELECT * FROM local_streams")
    suspend fun getAllStreamsSync(): List<LocalStream>
    
    @Query("SELECT COUNT(*) FROM local_streams")
    suspend fun getStreamCount(): Int
    
    @Query("SELECT COUNT(*) FROM local_streams WHERE isWorking = 1")
    suspend fun getWorkingStreamsCount(): Int
    
    @Query("SELECT * FROM local_streams WHERE id = :streamId")
    suspend fun getStreamById(streamId: String): LocalStream?
    
    @Query("SELECT * FROM local_streams WHERE title LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR language LIKE '%' || :query || '%' OR country LIKE '%' || :query || '%'")
    suspend fun searchStreams(query: String): List<LocalStream>
    
    @Query("SELECT * FROM local_streams WHERE category = :category")
    suspend fun getStreamsByCategory(category: String): List<LocalStream>
    
    @Query("SELECT * FROM local_streams WHERE language = :language")
    suspend fun getStreamsByLanguage(language: String): List<LocalStream>
    
    @Query("SELECT * FROM local_streams WHERE country = :country")
    suspend fun getStreamsByCountry(country: String): List<LocalStream>
    
    @Query("SELECT * FROM local_streams WHERE isWorking = 1")
    suspend fun getWorkingStreams(): List<LocalStream>
    
    @Query("SELECT * FROM local_streams WHERE isWorking = 0")
    suspend fun getBrokenStreams(): List<LocalStream>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStream(stream: LocalStream)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreams(streams: List<LocalStream>)
    
    @Update
    suspend fun updateStream(stream: LocalStream)
    
    @Delete
    suspend fun deleteStream(stream: LocalStream)
    
    @Query("DELETE FROM local_streams")
    suspend fun deleteAllStreams()
}

@Dao
interface FavoriteDao {
    
    @Query("SELECT * FROM favorites")
    fun getAllFavorites(): Flow<List<Favorite>>
    
    @Query("SELECT * FROM favorites WHERE streamId = :streamId")
    suspend fun getFavoriteById(streamId: String): Favorite?
    
    @Query("SELECT s.* FROM local_streams s INNER JOIN favorites f ON s.id = f.streamId")
    fun getFavoriteStreams(): Flow<List<LocalStream>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: Favorite)
    
    @Delete
    suspend fun deleteFavorite(favorite: Favorite)
    
    @Query("DELETE FROM favorites WHERE streamId = :streamId")
    suspend fun deleteFavoriteById(streamId: String)
    
    @Query("DELETE FROM favorites")
    suspend fun deleteAllFavorites()
    
    @Query("SELECT COUNT(*) FROM favorites")
    suspend fun getFavoriteCount(): Int
}
