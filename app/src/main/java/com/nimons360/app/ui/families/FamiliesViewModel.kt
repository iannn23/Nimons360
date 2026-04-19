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
    private val _rawAllFamilies = MutableLiveData<List<FamilyData>>(emptyList())
    private val _myFamiliesData = MutableLiveData<List<FamilyData>>(emptyList())
    private val _pinnedFamiliesData = MutableLiveData<List<PinnedFamily>>(emptyList())
    private val _memberCache = MutableLiveData<Map<Int, List<com.nimons360.app.data.remote.dto.MemberDto>>>(emptyMap())

    val myFamiliesData: LiveData<List<FamilyData>> = MediatorLiveData<List<FamilyData>>().apply {
        val observer = Observer<Any?> {
            val cache = _memberCache.value ?: emptyMap()
            val list = _myFamiliesData.value ?: emptyList()
            val enriched = list.map { it.copy(members = cache[it.id] ?: it.members) }
            value = enriched
            prefetchMembers(enriched)
        }
        addSource(_myFamiliesData, observer)
        addSource(_memberCache, observer)
    }

    private val prefetchedIds = mutableSetOf<Int>()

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
            val cache = _memberCache.value ?: emptyMap()
            val pinned = _pinnedFamiliesData.value?.map { p -> 
                FamilyData(p.id, p.name, p.iconUrl, members = cache[p.id])
            } ?: emptyList()
            
            val query = searchQuery.value ?: ""
            val onlyMy = _showOnlyMyFamily.value ?: false

            var filtered = pinned.filter { it.name.contains(query, ignoreCase = true) }
            if (onlyMy) {
                val myIds = _myFamiliesData.value?.map { it.id }?.toSet() ?: emptySet()
                filtered = filtered.filter { it.id in myIds }
            }
            value = filtered
            prefetchMembers(filtered)
        }
        addSource(_pinnedFamiliesData, observer)
        addSource(_myFamiliesData, observer)
        addSource(searchQuery, observer)
        addSource(showOnlyMyFamily, observer)
        addSource(_memberCache, observer)
    }

    val allFamiliesList: LiveData<List<FamilyData>> = MediatorLiveData<List<FamilyData>>().apply {
        val observer = Observer<Any?> {
            val onlyMy = _showOnlyMyFamily.value ?: false
            val query = searchQuery.value ?: ""
            val pinnedIds = _pinnedFamiliesData.value?.map { it.id }?.toSet() ?: emptySet()
            val cache = _memberCache.value ?: emptyMap()

            // Search across ALL data if searching, otherwise use paginated data
            val source = if (onlyMy) {
                _myFamiliesData.value ?: emptyList()
            } else if (query.isNotEmpty()) {
                _rawAllFamilies.value ?: _allFamiliesData.value ?: emptyList()
            } else {
                _allFamiliesData.value ?: emptyList()
            }

            val filtered = source.filter { 
                it.name.contains(query, ignoreCase = true) && it.id !in pinnedIds 
            }.map { family ->
                family.copy(members = cache[family.id] ?: family.members)
            }
            
            value = filtered
            prefetchMembers(filtered)
        }
        addSource(_allFamiliesData, observer)
        addSource(_rawAllFamilies, observer)
        addSource(_myFamiliesData, observer)
        addSource(_pinnedFamiliesData, observer)
        addSource(searchQuery, observer)
        addSource(showOnlyMyFamily, observer)
        addSource(_memberCache, observer)
    }

    val isPaginationVisible: LiveData<Boolean> = MediatorLiveData<Boolean>().apply {
        val observer = Observer<Any?> {
            val onlyMy = _showOnlyMyFamily.value ?: false
            val query = searchQuery.value ?: ""
            value = !onlyMy && query.isEmpty()
        }
        addSource(_showOnlyMyFamily, observer)
        addSource(searchQuery, observer)
    }

    init {
        observePinnedFromDb()
        observeMemberCache()
        // Initialize fetch
        fetchMyFamilies()
        fetchAllFamilies()
    }

    private fun observeMemberCache() {
        viewModelScope.launch {
            repository.knownMembers.collectLatest {
                _memberCache.postValue(it)
            }
        }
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
            _rawAllFamilies.value = emptyList()
        }
        
        val pageToFetch = _currentPage.value ?: 1

        val raw = _rawAllFamilies.value ?: emptyList()
        if (raw.size > pageSize) {
            val start = (pageToFetch - 1) * pageSize
            val paged = raw.drop(start).take(pageSize)
            _allFamiliesData.postValue(paged)
            _isLastPage.postValue(pageToFetch * pageSize >= raw.size)
            return
        }

        if (_isLoading.value == true) return

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.getAllFamilies(pageToFetch, pageSize)
                if (result is NetworkResult.Success) {
                    val newData = result.data ?: emptyList()
                    
                    if (newData.size > pageSize) {
                        _rawAllFamilies.postValue(newData)
                        val start = (pageToFetch - 1) * pageSize
                        val paged = newData.drop(start).take(pageSize)
                        _allFamiliesData.postValue(paged)
                        _isLastPage.postValue(pageToFetch * pageSize >= newData.size)
                    } else {
                        _allFamiliesData.postValue(newData)
                        _isLastPage.postValue(newData.size < pageSize)
                        
                        // If this is the first page, also fetch a larger set in background for search
                        if (pageToFetch == 1 && _rawAllFamilies.value?.isEmpty() == true) {
                            launch {
                                val allResult = repository.getAllFamilies(null, null)
                                if (allResult is NetworkResult.Success) {
                                    _rawAllFamilies.postValue(allResult.data)
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("FamiliesViewModel", "Error fetching families", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun prefetchMembers(list: List<FamilyData>) {
        list.forEach { family ->
            val cache = _memberCache.value ?: emptyMap()
            if ((family.members.isNullOrEmpty() && !cache.containsKey(family.id)) && !prefetchedIds.contains(family.id)) {
                prefetchedIds.add(family.id)
                viewModelScope.launch {
                    repository.getFamilyDetail(family.id)
                }
            }
        }
    }

    fun nextByPage() {
        if (_isLastPage.value == true || _isLoading.value == true) return
        val nextPage = (_currentPage.value ?: 1) + 1
        _currentPage.value = nextPage
        fetchAllFamilies()
    }

    fun prevByPage() {
        val current = _currentPage.value ?: 1
        if (current <= 1 || _isLoading.value == true) return
        val prevPage = current - 1
        _currentPage.value = prevPage
        fetchAllFamilies()
    }

    fun fetchMyFamilies() {
        viewModelScope.launch {
            val result = repository.getMyFamilies()
            if (result is NetworkResult.Success) {
                val families = result.data ?: emptyList()
                _myFamiliesData.postValue(families)
                
                // Proactively enrich member data for families the user is part of
                families.forEach { family ->
                    if (family.members.isNullOrEmpty()) {
                        repository.getFamilyDetail(family.id)
                    }
                }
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
