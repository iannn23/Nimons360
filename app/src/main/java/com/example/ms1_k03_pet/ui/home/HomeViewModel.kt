package com.example.ms1_k03_pet.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ms1_k03_pet.data.api.RetrofitClient
import com.example.ms1_k03_pet.data.model.Family
import com.example.ms1_k03_pet.data.model.User
import com.example.ms1_k03_pet.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application)

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _myFamilies = MutableStateFlow<List<Family>>(emptyList())
    val myFamilies: StateFlow<List<Family>> = _myFamilies.asStateFlow()

    private val _discoverFamilies = MutableStateFlow<List<Family>>(emptyList())
    val discoverFamilies: StateFlow<List<Family>> = _discoverFamilies.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadAllData()
    }

    fun loadAllData() {
        viewModelScope.launch {
            _isLoading.value = true
            val token = tokenManager.getToken() ?: return@launch
            val bearerToken = "Bearer $token"

            try {
                // Fetch User Profile
                val userResponse = RetrofitClient.instance.getProfile(bearerToken)
                if (userResponse.isSuccessful) _user.value = userResponse.body()?.data

                // Fetch My Families
                val myFamiliesResponse = RetrofitClient.instance.getMyFamilies(bearerToken)
                if (myFamiliesResponse.isSuccessful) _myFamilies.value = myFamiliesResponse.body()?.data ?: emptyList()

                // Fetch Discover Families
                val discoverResponse = RetrofitClient.instance.discoverFamilies(bearerToken)
                if (discoverResponse.isSuccessful) _discoverFamilies.value = discoverResponse.body()?.data ?: emptyList()

            } catch (e: Exception) {
                // Handle Error (Log atau Toast)
            } finally {
                _isLoading.value = false
            }
        }
    }
}