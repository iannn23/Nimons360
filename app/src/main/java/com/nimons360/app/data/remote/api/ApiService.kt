package com.nimons360.app.data.remote.api

import com.nimons360.app.data.remote.dto.FamilyResponse
import com.nimons360.app.data.remote.dto.LoginRequest
import com.nimons360.app.data.remote.dto.LoginResponse
import com.nimons360.app.data.remote.dto.ProfileResponse

import retrofit2.http.*

interface ApiService {

    // AUTH
    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // PROFILE
    @GET("api/me")
    suspend fun getProfile(): ProfileResponse

    // FAMILY
    @GET("api/families")
    suspend fun getFamilies(): List<FamilyResponse>

    @GET("api/me/families")
    suspend fun getMyFamilies(): List<FamilyResponse>

    @GET("api/families/discover")
    suspend fun discoverFamilies(): List<FamilyResponse>
}