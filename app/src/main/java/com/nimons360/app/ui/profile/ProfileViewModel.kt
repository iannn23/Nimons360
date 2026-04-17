package com.nimons360.app.ui.profile

import androidx.lifecycle.*
import com.nimons360.app.data.remote.dto.ProfileResponse
import com.nimons360.app.data.repository.ProfileRepository
import com.nimons360.app.utils.NetworkResult
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: ProfileRepository) : ViewModel() {

    private val _profile = MutableLiveData<NetworkResult<ProfileResponse>>()
    val profile: LiveData<NetworkResult<ProfileResponse>> = _profile

    private val _updateResult = MutableLiveData<NetworkResult<ProfileResponse>>()
    val updateResult: LiveData<NetworkResult<ProfileResponse>> = _updateResult

    fun getProfile() {
        viewModelScope.launch {
            _profile.value = NetworkResult.Loading()
            _profile.value = repository.getProfile()
        }
    }

    fun updateProfile(fullName: String) {
        viewModelScope.launch {
            _updateResult.value = NetworkResult.Loading()
            _updateResult.value = repository.updateProfile(fullName)
        }
    }
}

class ProfileViewModelFactory(private val repository: ProfileRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
