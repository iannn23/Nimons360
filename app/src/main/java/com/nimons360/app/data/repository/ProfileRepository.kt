package com.nimons360.app.data.repository

import com.nimons360.app.data.remote.api.ApiService
import com.nimons360.app.data.remote.dto.ProfileResponse
import com.nimons360.app.utils.NetworkResult

class ProfileRepository(private val api: ApiService) {

    suspend fun getProfile(): NetworkResult<ProfileResponse> {
        return try {
            val response = api.getProfile()
            NetworkResult.Success(response)
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Failed to fetch profile")
        }
    }

    suspend fun updateProfile(fullName: String): NetworkResult<ProfileResponse> {
        return try {
            val body = mapOf("fullName" to fullName)
            val response = api.updateProfile(body)
            NetworkResult.Success(response)
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Failed to update profile")
        }
    }
}
