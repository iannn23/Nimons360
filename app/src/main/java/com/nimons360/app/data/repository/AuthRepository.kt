package com.nimons360.app.data.repository

import com.nimons360.app.data.remote.api.ApiService
import com.nimons360.app.data.remote.dto.LoginData
import com.nimons360.app.data.remote.dto.LoginRequest
import com.nimons360.app.utils.NetworkResult

class AuthRepository(private val api: ApiService) {

    suspend fun login(email: String, password: String): NetworkResult<LoginData> {
        return try {
            val response = api.login(LoginRequest(email, password))
            NetworkResult.Success(response.data)
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Username / Password Salah")
        }
    }
}