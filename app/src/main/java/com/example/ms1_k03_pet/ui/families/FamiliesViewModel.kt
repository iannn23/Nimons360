package com.example.ms1_k03_pet.ui.families

import androidx.lifecycle.*
import com.example.ms1_k03_pet.data.model.Family
import com.example.ms1_k03_pet.data.repository.FamilyRepository
import kotlinx.coroutines.launch

class FamiliesViewModel(private val repository: FamilyRepository) : ViewModel() {

    val pinnedFamilies = repository.getPinnedFamilies().asLiveData()

    private val _families = MutableLiveData<List<Family>>()
    val families: LiveData<List<Family>> = _families

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _familyDetail = MutableLiveData<Family?>()
    val familyDetail: LiveData<Family?> = _familyDetail

    private val _actionResult = MutableLiveData<String?>()
    val actionResult: LiveData<String?> = _actionResult

    fun loadFamilyDetail(token: String, id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.getFamilyDetail(token, id)
                if (response.isSuccessful) {
                    _familyDetail.value = response.body()?.data
                } else {
                    _error.value = "Gagal memuat detail family"
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun joinFamily(token: String, familyId: Int, code: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.joinFamily(token, familyId, code)
                if (response.isSuccessful) {
                    _actionResult.value = "Berhasil bergabung ke family!"
                } else {
                    _error.value = "Gagal bergabung. Cek kembali kodemu."
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun leaveFamily(token: String, familyId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = repository.leaveFamily(token, familyId)
                if (response.isSuccessful) {
                    _actionResult.value = "Berhasil keluar dari family."
                } else {
                    _error.value = "Gagal keluar dari family."
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearActionResult() {
        _actionResult.value = null
    }
    fun fetchFamilies(token: String, type: String = "all") {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = when(type) {
                    "my" -> repository.getMyFamilies(token)
                    "discover" -> repository.discoverFamilies(token)
                    else -> repository.getAllFamilies(token)
                }

                if (response.isSuccessful) {
                    _families.value = response.body()?.data ?: emptyList()
                } else {
                    _error.value = "Gagal memuat data keluarga"
                }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun togglePin(family: Family) {
        viewModelScope.launch { repository.togglePin(family) }
    }
}