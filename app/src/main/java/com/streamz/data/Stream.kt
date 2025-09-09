package com.streamz.data

import com.google.gson.annotations.SerializedName

data class Stream(
    @SerializedName("id")
    val id: String,
    
    @SerializedName("title")
    val title: String,
    
    @SerializedName("url")
    val url: String,
    
    @SerializedName("logoUrl")
    val logoUrl: String? = null,
    
    @SerializedName("category")
    val category: String? = null,
    
    @SerializedName("language")
    val language: String? = null,
    
    @SerializedName("country")
    val country: String? = null,
    
    @SerializedName("isWorking")
    val isWorking: Boolean = true,
    
    @SerializedName("viewCount")
    val viewCount: Int = 0,
    
    @SerializedName("likeCount")
    val likeCount: Int = 0,
    
    @SerializedName("favoriteCount")
    val favoriteCount: Int = 0,
    
    @SerializedName("createdAt")
    val createdAt: String,
    
    @SerializedName("userLiked")
    val userLiked: Boolean = false,
    
    @SerializedName("userFavorited")
    val userFavorited: Boolean = false
)

data class StreamsResponse(
    @SerializedName("streams")
    val streams: List<Stream>,
    
    @SerializedName("pagination")
    val pagination: PaginationData,
    
    @SerializedName("userAuthenticated")
    val userAuthenticated: Boolean
)

data class PaginationData(
    @SerializedName("currentPage")
    val currentPage: Int,
    
    @SerializedName("pageSize")
    val pageSize: Int,
    
    @SerializedName("totalCount")
    val totalCount: Int,
    
    @SerializedName("totalPages")
    val totalPages: Int,
    
    @SerializedName("hasNextPage")
    val hasNextPage: Boolean,
    
    @SerializedName("hasPreviousPage")
    val hasPreviousPage: Boolean
)

data class ApiError(
    val message: String,
    val code: Int? = null
)
