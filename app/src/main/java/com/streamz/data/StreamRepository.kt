package com.streamz.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.UUID

class StreamRepository(private val context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("streamz_prefs", Context.MODE_PRIVATE)
    private val apiService: StreamApiService
    
    init {
        val retrofit = Retrofit.Builder()
            .baseUrl("http://192.168.1.6:3000/") // Replace with your server IP
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        
        apiService = retrofit.create(StreamApiService::class.java)
    }
    
    private fun getSessionId(): String {
        var sessionId = prefs.getString("session_id", null)
        if (sessionId == null) {
            sessionId = "session_${System.currentTimeMillis()}_${UUID.randomUUID().toString().substring(0, 8)}"
            prefs.edit().putString("session_id", sessionId).apply()
        }
        return sessionId
    }
    
    fun getStreams(
        page: Int = 1,
        limit: Int = 48,
        searchQuery: String? = null,
        category: String? = null,
        language: String? = null,
        country: String? = null,
        letter: String? = null,
        sort: String? = null,
        includeBroken: Boolean = false
    ): Flow<Result<StreamsResponse>> = flow {
        try {
            val response = apiService.getStreams(
                page = page,
                limit = limit,
                searchQuery = searchQuery,
                category = category,
                language = language,
                country = country,
                letter = letter,
                sort = sort,
                includeBroken = includeBroken
            )
            
            if (response.isSuccessful) {
                response.body()?.let { streamsResponse ->
                    emit(Result.success(streamsResponse))
                } ?: emit(Result.failure(Exception("Empty response")))
            } else {
                emit(Result.failure(Exception("API Error: ${response.code()}")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun getStream(streamId: String): Flow<Result<Stream>> = flow {
        try {
            val response = apiService.getStream(streamId, getSessionId())
            
            if (response.isSuccessful) {
                response.body()?.let { stream ->
                    emit(Result.success(stream))
                } ?: emit(Result.failure(Exception("Empty response")))
            } else {
                emit(Result.failure(Exception("API Error: ${response.code()}")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun likeStream(streamId: String): Flow<Result<LikeResponse>> = flow {
        try {
            val response = apiService.likeStream(streamId, LikeRequest(getSessionId()))
            
            if (response.isSuccessful) {
                response.body()?.let { likeResponse ->
                    emit(Result.success(likeResponse))
                } ?: emit(Result.failure(Exception("Empty response")))
            } else {
                emit(Result.failure(Exception("API Error: ${response.code()}")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun favoriteStream(streamId: String): Flow<Result<FavoriteResponse>> = flow {
        try {
            val response = apiService.favoriteStream(streamId, FavoriteRequest(getSessionId()))
            
            if (response.isSuccessful) {
                response.body()?.let { favoriteResponse ->
                    emit(Result.success(favoriteResponse))
                } ?: emit(Result.failure(Exception("Empty response")))
            } else {
                emit(Result.failure(Exception("API Error: ${response.code()}")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    fun trackView(streamId: String, watchTime: Long = 0): Flow<Result<ViewResponse>> = flow {
        try {
            val response = apiService.trackView(streamId, ViewRequest(getSessionId(), watchTime))
            
            if (response.isSuccessful) {
                response.body()?.let { viewResponse ->
                    emit(Result.success(viewResponse))
                } ?: emit(Result.failure(Exception("Empty response")))
            } else {
                emit(Result.failure(Exception("API Error: ${response.code()}")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
    
    suspend fun toggleFavorite(streamId: String): retrofit2.Response<FavoriteResponse> {
        return apiService.favoriteStream(streamId, FavoriteRequest(getSessionId()))
    }
    
    fun getFavorites(): Flow<Result<List<Stream>>> = flow {
        try {
            val response = apiService.getFavorites()
            
            if (response.isSuccessful) {
                response.body()?.let { favorites ->
                    emit(Result.success(favorites))
                } ?: emit(Result.failure(Exception("Empty response")))
            } else {
                emit(Result.failure(Exception("API Error: ${response.code()}")))
            }
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
