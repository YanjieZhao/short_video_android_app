package com.yanjie.shortvideoapp.data.network

import com.yanjie.shortvideoapp.data.model.AuthResponse
import com.yanjie.shortvideoapp.data.model.FavoriteVideoResponse
import com.yanjie.shortvideoapp.data.model.LoginRequest
import com.yanjie.shortvideoapp.data.model.VideoListResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @GET("api/short-videos")
    suspend fun getVideos(
        @Query("pageSize") pageSize: Int = 20,
        @Query("cursorId") cursorId: Long? = null
    ): Response<VideoListResponse>

    @POST("api/short-videos/{videoId}/favorite")
    suspend fun favorite(@Path("videoId") videoId: Long): Response<FavoriteVideoResponse>
}
