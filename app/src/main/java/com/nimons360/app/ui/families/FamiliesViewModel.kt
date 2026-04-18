package com.nimons360.app.ui.families

import androidx.lifecycle.*
import com.nimons360.app.data.local.entity.PinnedFamily
import com.nimons360.app.data.remote.dto.FamilyData
import com.nimons360.app.data.repository.FamilyRepository
import com.nimons360.app.utils.NetworkResult
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FamiliesViewModel(private val repository: FamilyRepository) : ViewModel() {

    private val _families = MutableLiveData<NetworkResult<List<FamilyData>>>()
    val families: LiveData<NetworkResult<List<FamilyData>>> = _families

    private val _pinnedIds = MutableLiveData<Set<Int>>()
    val pinnedIds: LiveData<Set<Int>> = _pinnedIds

    private var allFamilies = listOf<FamilyData>()
    private var myFamilies = listOf<FamilyData>()
    private var currentFilter = "All"

    init {
        observePinnedFamilies()
    }

    private fun observePinnedFamilies() {
        viewModelScope.launch {
            repository.getPinnedFamilies().collectLatest { pinnedList ->
                _pinnedIds.value = pinnedList.map { it.id }.toSet()
                applyFilter()
            }
        }
    }

    fun fetchAllFamilies() {
        viewModelScope.launch {
            _families.value = NetworkResult.Loading()
            val result = repository.getAllFamilies()
            if (result is NetworkResult.Success) {
                allFamilies = result.data ?: emptyList()
                applyFilter()
            } else {
                _families.value = result
            }
        }
    }

    fun fetchMyFamilies() {
        viewModelScope.launch {
            val result = repository.getMyFamilies()
            if (result is NetworkResult.Success) {
                myFamilies = result.data ?: emptyList()
                if (currentFilter == "My Families") {
                    applyFilter()
                }
            }
        }
    }

    fun setFilter(filter: String) {
        currentFilter = filter
        applyFilter()
    }

    private fun applyFilter() {
        val pinnedSet = _pinnedIds.value ?: emptySet()
        val filteredList = when (currentFilter) {
            "All" -> allFamilies
            "My Families" -> myFamilies
            "Pinned" -> allFamilies.filter { it.id in pinnedSet }
            else -> allFamilies
        }
        _families.value = NetworkResult.Success(filteredList)
    }

    fun togglePin(family: FamilyData) {
        viewModelScope.launch {
            repository.togglePin(family)
        }
    }
}

class FamiliesViewModelFactory(private val repository: FamilyRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FamiliesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FamiliesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
