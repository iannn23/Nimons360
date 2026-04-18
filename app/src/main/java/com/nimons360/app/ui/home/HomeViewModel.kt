package com.nimons360.app.ui.home

import androidx.lifecycle.*
import com.nimons360.app.data.remote.dto.FamilyData
import com.nimons360.app.data.repository.FamilyRepository
import com.nimons360.app.utils.NetworkResult
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: FamilyRepository) : ViewModel() {

    private val _myFamilies = MutableLiveData<NetworkResult<List<FamilyData>>>()
    val myFamilies: LiveData<NetworkResult<List<FamilyData>>> = _myFamilies

    private val _discoverFamilies = MutableLiveData<NetworkResult<List<FamilyData>>>()
    val discoverFamilies: LiveData<NetworkResult<List<FamilyData>>> = _discoverFamilies

    private val _pinnedIds = MutableLiveData<Set<Int>>()
    val pinnedIds: LiveData<Set<Int>> = _pinnedIds

    init {
        observePinnedFamilies()
    }

    private fun observePinnedFamilies() {
        viewModelScope.launch {
            repository.getPinnedFamilies().collectLatest { pinnedList ->
                _pinnedIds.value = pinnedList.map { it.id }.toSet()
            }
        }
    }

    fun fetchHomeData() {
        viewModelScope.launch {
            _myFamilies.value = NetworkResult.Loading()
            _discoverFamilies.value = NetworkResult.Loading()

            _myFamilies.value = repository.getMyFamilies()
            _discoverFamilies.value = repository.getDiscoverFamilies()
        }
    }

    fun togglePin(family: FamilyData) {
        viewModelScope.launch {
            repository.togglePin(family)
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
