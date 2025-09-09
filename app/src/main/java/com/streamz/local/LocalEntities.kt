package com.streamz.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_streams")
data class LocalStream(
    @PrimaryKey
    val id: String,
    val title: String,
    val url: String,
    val logoUrl: String? = null,
    val category: String? = null,
    val language: String? = null,
    val country: String? = null,
    val isWorking: Boolean = true,
    val viewCount: Int = 0,
    val likeCount: Int = 0,
    val favoriteCount: Int = 0,
    val createdAt: String,
    val userLiked: Boolean = false,
    val userFavorited: Boolean = false
)

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey
    val streamId: String,
    val addedAt: Long = System.currentTimeMillis()
)
