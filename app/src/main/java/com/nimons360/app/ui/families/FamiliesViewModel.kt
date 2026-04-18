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

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _currentPage = MutableLiveData(1)
    val currentPage: LiveData<Int> = _currentPage

    private val _isLastPage = MutableLiveData(false)
    val isLastPage: LiveData<Boolean> = _isLastPage

    private val pageSize = 10

    private val searchQuery = MutableLiveData("")
    private val _showOnlyMyFamily = MutableLiveData(false)
    val showOnlyMyFamily: LiveData<Boolean> = _showOnlyMyFamily

    val pinnedList: LiveData<List<FamilyData>> = MediatorLiveData<List<FamilyData>>().apply {
        val observer = Observer<Any?> {
            val pinned = _pinnedFamiliesData.value?.map { p -> FamilyData(p.id, p.name, p.iconUrl) } ?: emptyList()
            val myFamiliesIds = _myFamiliesData.value?.map { it.id }?.toSet() ?: emptySet()
            val query = searchQuery.value ?: ""
            val onlyMy = _showOnlyMyFamily.value ?: false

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
            val onlyMy = _showOnlyMyFamily.value ?: false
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

    fun fetchAllFamilies(isRefresh: Boolean = false) {
        if (isRefresh) {
            _currentPage.value = 1
            _isLastPage.value = false
        }
        
        if (_isLoading.value == true) return

        viewModelScope.launch {
            _isLoading.value = true
            val pageToFetch = _currentPage.value ?: 1
            val result = repository.getAllFamilies(pageToFetch, pageSize)
            if (result is NetworkResult.Success) {
                val newData = result.data ?: emptyList()
                
                // Jika data yang datang kurang dari pageSize, berarti ini halaman terakhir
                _isLastPage.postValue(newData.size < pageSize)
                
                _allFamiliesData.postValue(newData)
            }
            _isLoading.value = false
        }
    }

    fun nextByPage() {
        if (_isLastPage.value == true || _isLoading.value == true) return
        _currentPage.value = (_currentPage.value ?: 1) + 1
        fetchAllFamilies()
    }

    fun prevByPage() {
        val current = _currentPage.value ?: 1
        if (current <= 1 || _isLoading.value == true) return
        _currentPage.value = current - 1
        fetchAllFamilies()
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
        _showOnlyMyFamily.value = onlyMy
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
