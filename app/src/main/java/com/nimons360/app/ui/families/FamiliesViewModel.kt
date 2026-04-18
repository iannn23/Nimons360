package com.nimons360.app.ui.families

import androidx.lifecycle.*
import com.nimons360.app.data.local.entity.PinnedFamily
import com.nimons360.app.data.remote.dto.FamilyData
import com.nimons360.app.data.repository.FamilyRepository
import com.nimons360.app.utils.NetworkResult
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FamiliesViewModel(private val repository: FamilyRepository) : ViewModel() {

    private val _allFamiliesData = MutableLiveData<List<FamilyData>>(emptyList())
    private val _myFamiliesData = MutableLiveData<List<FamilyData>>(emptyList())
    private val _pinnedFamiliesData = MutableLiveData<List<PinnedFamily>>(emptyList())

    private val searchQuery = MutableLiveData("")
    private val showOnlyMyFamily = MutableLiveData(false)

    val pinnedList: LiveData<List<FamilyData>> = MediatorLiveData<List<FamilyData>>().apply {
        val observer = Observer<Any?> {
            val pinned = _pinnedFamiliesData.value?.map { p -> FamilyData(p.id, p.name, p.iconUrl) } ?: emptyList()
            val myFamiliesIds = _myFamiliesData.value?.map { it.id }?.toSet() ?: emptySet()
            val query = searchQuery.value ?: ""
            val onlyMy = showOnlyMyFamily.value ?: false

            var filtered = pinned.filter { it.name.contains(query, ignoreCase = true) }
            if (onlyMy) {
                filtered = filtered.filter { it.id in myFamiliesIds }
            }
            value = filtered
        }
        addSource(_pinnedFamiliesData, observer)
        addSource(_myFamiliesData, observer)
        addSource(searchQuery, observer)
        addSource(showOnlyMyFamily, observer)
    }

    val allFamiliesList: LiveData<List<FamilyData>> = MediatorLiveData<List<FamilyData>>().apply {
        val observer = Observer<Any?> {
            val onlyMy = showOnlyMyFamily.value ?: false
            val source = if (onlyMy) _myFamiliesData.value else _allFamiliesData.value
            val pinnedIds = _pinnedFamiliesData.value?.map { it.id }?.toSet() ?: emptySet()
            val query = searchQuery.value ?: ""

            val filtered = source?.filter { 
                it.name.contains(query, ignoreCase = true) && it.id !in pinnedIds 
            } ?: emptyList()
            
            value = filtered
        }
        addSource(_allFamiliesData, observer)
        addSource(_myFamiliesData, observer)
        addSource(_pinnedFamiliesData, observer)
        addSource(searchQuery, observer)
        addSource(showOnlyMyFamily, observer)
    }

    init {
        observePinnedFromDb()
    }

    private fun observePinnedFromDb() {
        viewModelScope.launch {
            repository.getPinnedFamilies().collectLatest {
                _pinnedFamiliesData.postValue(it)
            }
        }
    }

    fun fetchAllFamilies() {
        viewModelScope.launch {
            val result = repository.getAllFamilies()
            if (result is NetworkResult.Success) {
                _allFamiliesData.postValue(result.data ?: emptyList())
            }
        }
    }

    fun fetchMyFamilies() {
        viewModelScope.launch {
            val result = repository.getMyFamilies()
            if (result is NetworkResult.Success) {
                _myFamiliesData.postValue(result.data ?: emptyList())
            }
        }
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setFilterMyFamily(onlyMy: Boolean) {
        showOnlyMyFamily.value = onlyMy
    }

    fun togglePin(family: FamilyData) {
        viewModelScope.launch {
            repository.togglePin(family)
        }
    }

    fun isPinned(id: Int): Boolean {
        return _pinnedFamiliesData.value?.any { it.id == id } ?: false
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
