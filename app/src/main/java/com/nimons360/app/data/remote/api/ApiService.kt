package com.nimons360.app.data.remote.api

import com.nimons360.app.data.remote.dto.*
import retrofit2.http.*

interface ApiService {

    // AUTH
    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // PROFILE
    @GET("api/me")
    suspend fun getProfile(): ProfileResponse

    @PATCH("api/me")
    suspend fun updateProfile(@Body body: Map<String, String>): ProfileResponse

    // FAMILY
    @GET("api/families")
    suspend fun getFamilies(
        @Query("page") page: Int? = null,
        @Query("pageSize") pageSize: Int? = null
    ): FamilyResponse

    @GET("api/me/families")
    suspend fun getMyFamilies(): FamilyResponse

    @GET("api/families/discover")
    suspend fun discoverFamilies(
        @Query("page") page: Int? = null,
        @Query("pageSize") pageSize: Int? = null
    ): FamilyResponse

    @GET("api/families/{familyId}")
    suspend fun getFamilyDetail(@Path("familyId") familyId: Int): FamilyDetailResponse

    @POST("api/families")
    suspend fun createFamily(@Body request: CreateFamilyRequest): FamilyDetailResponse

    @POST("api/families/join")
    suspend fun joinFamily(@Body request: JoinFamilyRequest): Map<String, Any>

    @POST("api/families/leave")
    suspend fun leaveFamily(@Body request: LeaveFamilyRequest): Map<String, Any>
}
