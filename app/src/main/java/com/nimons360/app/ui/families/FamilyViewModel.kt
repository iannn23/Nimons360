package com.nimons360.app.ui.families

import androidx.lifecycle.*
import com.nimons360.app.data.remote.dto.FamilyData
import com.nimons360.app.data.repository.FamilyRepository
import com.nimons360.app.utils.NetworkResult
import kotlinx.coroutines.launch

class FamilyViewModel(private val repository: FamilyRepository) : ViewModel() {

    private val _familyDetail = MutableLiveData<NetworkResult<FamilyData>>()
    val familyDetail: LiveData<NetworkResult<FamilyData>> = _familyDetail

    private val _createFamilyResult = MutableLiveData<NetworkResult<FamilyData>>()
    val createFamilyResult: LiveData<NetworkResult<FamilyData>> = _createFamilyResult

    private val _joinResult = MutableLiveData<NetworkResult<Boolean>>()
    val joinResult: LiveData<NetworkResult<Boolean>> = _joinResult

    private val _leaveResult = MutableLiveData<NetworkResult<Boolean>>()
    val leaveResult: LiveData<NetworkResult<Boolean>> = _leaveResult

    fun getFamilyDetail(id: Int) {
        viewModelScope.launch {
            _familyDetail.value = NetworkResult.Loading()
            _familyDetail.value = repository.getFamilyDetail(id)
        }
    }

    fun createFamily(name: String, iconUrl: String) {
        viewModelScope.launch {
            _createFamilyResult.value = NetworkResult.Loading()
            _createFamilyResult.value = repository.createFamily(name, iconUrl)
        }
    }

    fun joinFamily(familyId: Int, familyCode: String) {
        viewModelScope.launch {
            _joinResult.value = NetworkResult.Loading()
            _joinResult.value = repository.joinFamily(familyId, familyCode)
        }
    }

    fun leaveFamily(familyId: Int) {
        viewModelScope.launch {
            _leaveResult.value = NetworkResult.Loading()
            _leaveResult.value = repository.leaveFamily(familyId)
        }
    }
}

class FamilyViewModelFactory(private val repository: FamilyRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FamilyViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FamilyViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
