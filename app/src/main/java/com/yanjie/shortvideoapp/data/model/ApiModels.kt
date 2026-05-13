package com.yanjie.shortvideoapp.data.model

data class AuthResponse(
    val token: String
)

data class ShortVideoItem(
    val id: Long,
    val cdnUrl: String,
    val uploadedAt: String? = null,
    val width: Int,
    val height: Int,
    val format: String,
    var favorited: Boolean = false
)

data class VideoListResponse(
    val items: List<ShortVideoItem>,
    val nextCursorId: Long?,
    val pageSize: Int,
    val hasMore: Boolean
)

data class FavoriteVideoResponse(
    val videoId: Long,
    val favorited: Boolean,
    val favoritedAt: String? = null
)

data class LoginRequest(
    val username: String,
    val password: String
)
