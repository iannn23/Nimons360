package com.example.ms1_k03_pet.ui.families

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.ms1_k03_pet.data.api.RetrofitClient
import com.example.ms1_k03_pet.data.local.PinnedFamilyManager
import com.example.ms1_k03_pet.data.model.Family
import kotlinx.coroutines.launch

class FamiliesViewModel(application: Application) : AndroidViewModel(application) {

    private val api = RetrofitClient.instance
    private val pinnedManager = PinnedFamilyManager(application)

    private val _allFamilies = MutableLiveData<List<Family>>()
    val allFamilies: LiveData<List<Family>> = _allFamilies

    private val _myFamilies = MutableLiveData<List<Family>>()
    val myFamilies: LiveData<List<Family>> = _myFamilies

    private val _familyDetail = MutableLiveData<Family?>()
    val familyDetail: LiveData<Family?> = _familyDetail

    private val _createdFamily = MutableLiveData<Family?>()
    val createdFamily: LiveData<Family?> = _createdFamily

    // Pinned IDs disimpan sebagai LiveData agar UI bisa observe
    private val _pinnedIds = MutableLiveData<Set<Int>>()
    val pinnedIds: LiveData<Set<Int>> = _pinnedIds

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _actionResult = MutableLiveData<String?>()
    val actionResult: LiveData<String?> = _actionResult

    init {
        // Load pinned saat ViewModel dibuat
        refreshPinnedIds()
    }

    private fun refreshPinnedIds() {
        _pinnedIds.value = pinnedManager.getPinnedIds()
    }

    fun togglePin(family: Family) {
        pinnedManager.togglePin(family.id, family.name, family.iconUrl)
        refreshPinnedIds() // update LiveData agar UI refresh
    }

    fun isPinned(familyId: Int) = pinnedManager.isPinned(familyId)

    fun loadAllFamilies(token: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val resp = api.getAllFamilies(token)
                if (resp.isSuccessful) _allFamilies.value = resp.body()?.data ?: emptyList()
                else _error.value = "Gagal memuat families"
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMyFamilies(token: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val resp = api.getMyFamilies(token)
                if (resp.isSuccessful) _myFamilies.value = resp.body()?.data ?: emptyList()
                else _error.value = "Gagal memuat my families"
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadFamilyDetail(token: String, familyId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val resp = api.getFamilyDetail(token, familyId)
                if (resp.isSuccessful) _familyDetail.value = resp.body()?.data
                else _error.value = "Gagal memuat detail family"
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createFamily(token: String, name: String, iconUrl: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val resp = api.createFamily(token, mapOf("name" to name, "iconUrl" to iconUrl))
                if (resp.isSuccessful) _createdFamily.value = resp.body()?.data
                else _error.value = "Gagal membuat family"
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun joinFamily(token: String, familyId: Int, familyCode: String) {
        viewModelScope.launch {
            try {
                val resp = api.joinFamily(
                    token,
                    mapOf("familyId" to familyId, "familyCode" to familyCode)
                )
                if (resp.isSuccessful) _actionResult.value = "Berhasil bergabung ke family!"
                else _actionResult.value = "Gagal: kode salah atau sudah bergabung"
            } catch (e: Exception) {
                _actionResult.value = "Error: ${e.message}"
            }
        }
    }

    fun leaveFamily(token: String, familyId: Int) {
        viewModelScope.launch {
            try {
                val resp = api.leaveFamily(token, mapOf("familyId" to familyId))
                if (resp.isSuccessful) _actionResult.value = "Berhasil keluar dari family"
                else _actionResult.value = "Gagal keluar dari family"
            } catch (e: Exception) {
                _actionResult.value = "Error: ${e.message}"
            }
        }
    }

    fun clearActionResult() { _actionResult.value = null }
    fun clearCreatedFamily() { _createdFamily.value = null }
}