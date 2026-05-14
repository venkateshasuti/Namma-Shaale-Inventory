package com.nammashaale.inventory.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammashaale.inventory.data.model.IssueLog
import com.nammashaale.inventory.data.model.RepairRequest
import com.nammashaale.inventory.data.repository.AssetRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: AssetRepository) : ViewModel() {

    val totalCount = repository.getAssetCount().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val workingCount = repository.getAssetCountByStatus("working").stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val repairCount = repository.getAssetCountByStatus("repair").stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val brokenCount = repository.getAssetCountByStatus("broken").stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val recentIssues = repository.getOpenIssues()
        .map { it.take(3) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingRepairs = repository.getPendingRepairRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun refreshAll() {
        // Flows are automatic, but we can trigger a manual refresh if needed
    }
}
