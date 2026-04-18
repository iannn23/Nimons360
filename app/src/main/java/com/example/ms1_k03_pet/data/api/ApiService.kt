package com.example.ms1_k03_pet.data.api

import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/me")
    suspend fun getProfile(@Header("Authorization") token: String): Response<ApiResponse<User>>

    @PATCH("api/me")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body body: Map<String, String>
    ): Response<ApiResponse<User>>

    @GET("api/families")
    suspend fun getAllFamilies(@Header("Authorization") token: String): Response<ApiResponse<List<Family>>>

    @GET("api/me/families")
    suspend fun getMyFamilies(@Header("Authorization") token: String): Response<ApiResponse<List<Family>>>

    @GET("api/families/discover")
    suspend fun discoverFamilies(@Header("Authorization") token: String): Response<ApiResponse<List<Family>>>

    @GET("api/families/{familyId}")
    suspend fun getFamilyDetail(
        @Header("Authorization") token: String,
        @Path("familyId") familyId: Int
    ): Response<ApiResponse<Family>>

    @POST("api/families")
    suspend fun createFamily(
        @Header("Authorization") token: String,
        @Body body: Map<String, String>
    ): Response<ApiResponse<Family>>

    @POST("api/families/join")
    suspend fun joinFamily(
        @Header("Authorization") token: String,
        @Body body: Map<String, Any>
    ): Response<ApiResponse<Map<String, Boolean>>>

    @POST("api/families/leave")
    suspend fun leaveFamily(
        @Header("Authorization") token: String,
        @Body body: Map<String, Int>
    ): Response<ApiResponse<Map<String, Boolean>>>
}