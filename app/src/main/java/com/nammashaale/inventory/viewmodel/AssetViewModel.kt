package com.nammashaale.inventory.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammashaale.inventory.data.model.Asset
import com.nammashaale.inventory.data.repository.AssetRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AssetViewModel(private val repository: AssetRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow("All")
    val selectedFilter = _selectedFilter.asStateFlow()

    val allAssets = combine(
        repository.getAllAssets(),
        _searchQuery,
        _selectedFilter
    ) { assets, query, filter ->
        assets.filter { asset ->
            val matchesQuery = asset.name.contains(query, ignoreCase = true) || 
                               asset.serialNumber.contains(query, ignoreCase = true)
            val matchesFilter = if (filter == "All") true else asset.status.equals(filter, ignoreCase = true)
            matchesQuery && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun searchAssets(query: String) {
        _searchQuery.value = query
    }

    fun filterByStatus(status: String) {
        _selectedFilter.value = status
    }

    fun getAssetById(id: Int) = repository.getHealthChecksForAsset(id) // Placeholder for actual flow

    suspend fun getAsset(id: Int): Asset? = repository.getAssetById(id)

    fun addAsset(asset: Asset) = viewModelScope.launch {
        repository.insertAsset(asset)
    }

    fun updateAsset(asset: Asset) = viewModelScope.launch {
        repository.updateAsset(asset)
    }

    fun deleteAsset(asset: Asset) = viewModelScope.launch {
        repository.deleteAsset(asset)
    }
}
