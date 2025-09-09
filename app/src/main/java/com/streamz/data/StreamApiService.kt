package com.streamz.data

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.*

interface StreamApiService {
    
    @GET("api/streams")
    suspend fun getStreams(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 48,
        @Query("q") searchQuery: String? = null,
        @Query("category") category: String? = null,
        @Query("language") language: String? = null,
        @Query("country") country: String? = null,
        @Query("letter") letter: String? = null,
        @Query("sort") sort: String? = null,
        @Query("includeBroken") includeBroken: Boolean = false
    ): Response<StreamsResponse>
    
    @GET("api/streams/{streamId}")
    suspend fun getStream(
        @Path("streamId") streamId: String,
        @Query("sessionId") sessionId: String? = null
    ): Response<Stream>
    
    @POST("api/streams/{streamId}/like")
    suspend fun likeStream(
        @Path("streamId") streamId: String,
        @Body request: LikeRequest
    ): Response<LikeResponse>
    
    @POST("api/streams/{streamId}/favorite")
    suspend fun favoriteStream(
        @Path("streamId") streamId: String,
        @Body request: FavoriteRequest
    ): Response<FavoriteResponse>
    
    @POST("api/streams/{streamId}/view")
    suspend fun trackView(
        @Path("streamId") streamId: String,
        @Body request: ViewRequest
    ): Response<ViewResponse>
    
    @GET("api/favorites")
    suspend fun getFavorites(): Response<List<Stream>>
}

data class LikeRequest(
    @SerializedName("sessionId")
    val sessionId: String? = null
)

data class LikeResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("liked")
    val liked: Boolean,
    @SerializedName("likeCount")
    val likeCount: Int
)

data class FavoriteRequest(
    @SerializedName("sessionId")
    val sessionId: String? = null
)

data class FavoriteResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("favorited")
    val favorited: Boolean,
    @SerializedName("favoriteCount")
    val favoriteCount: Int
)

data class ViewRequest(
    @SerializedName("sessionId")
    val sessionId: String? = null,
    @SerializedName("watchTime")
    val watchTime: Long = 0
)

data class ViewResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("viewCount")
    val viewCount: Int
)
