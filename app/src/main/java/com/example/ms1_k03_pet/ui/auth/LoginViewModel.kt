package com.example.ms1_k03_pet.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

import com.example.ms1_k03_pet.utils.TokenManager
import com.example.ms1_k03_pet.data.api.RetrofitClient
import com.example.ms1_k03_pet.data.model.LoginRequest

class LoginViewModel : ViewModel() {

    private val _loginResult = MutableLiveData<Result<String>>()
    val loginResult: LiveData<Result<String>> = _loginResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun login(email: String, password: String, tokenManager: TokenManager) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = RetrofitClient.instance.login(
                    LoginRequest(email, password)
                )
                if (response.isSuccessful) {
                    val token = response.body()?.data?.token as? String

                    if (token != null) {
                        tokenManager.saveToken(token)
                        _loginResult.value = Result.success(token)
                    } else {
                        _loginResult.value = Result.failure(Exception("Token kosong"))
                    }
                } else if (response.code() == 401) {
                    _loginResult.value = Result.failure(Exception("Email atau password salah"))
                } else {
                    _loginResult.value = Result.failure(Exception("Login gagal"))
                }
            } catch (e: Exception) {
                _loginResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }
}