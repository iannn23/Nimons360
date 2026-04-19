package com.nimons360.app.ui.home

import androidx.lifecycle.*
import com.nimons360.app.data.remote.dto.FamilyData
import com.nimons360.app.data.repository.FamilyRepository
import com.nimons360.app.utils.NetworkResult
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: FamilyRepository) : ViewModel() {

    private val _myFamilies = MutableLiveData<NetworkResult<List<FamilyData>>>()
    val myFamilies: LiveData<NetworkResult<List<FamilyData>>> = _myFamilies

    private val _discoverFamilies = MutableLiveData<NetworkResult<List<FamilyData>>>()
    val discoverFamilies: LiveData<NetworkResult<List<FamilyData>>> = _discoverFamilies

    fun fetchHomeData() {
        viewModelScope.launch {
            _myFamilies.value = NetworkResult.Loading()
            _discoverFamilies.value = NetworkResult.Loading()

            _myFamilies.value = repository.getMyFamilies()
            _discoverFamilies.value = repository.getDiscoverFamilies(page = 1, pageSize = 5)
        }
    }
}

class HomeViewModelFactory(private val repository: FamilyRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
