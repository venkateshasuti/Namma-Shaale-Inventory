package com.nammashaale.inventory.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammashaale.inventory.data.model.IssueLog
import com.nammashaale.inventory.data.model.RepairRequest
import com.nammashaale.inventory.data.repository.AssetRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class IssueViewModel(private val repository: AssetRepository) : ViewModel() {

    val allIssues = repository.getAllIssues()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val allRepairRequests = repository.getPendingRepairRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addIssue(issue: IssueLog) = viewModelScope.launch {
        repository.insertIssue(issue)
    }

    fun resolveIssue(id: Int) = viewModelScope.launch {
        repository.resolveIssue(id)
    }

    fun addRepairRequest(request: RepairRequest) = viewModelScope.launch {
        repository.insertRepairRequest(request)
    }

    fun completeRepair(id: Int) = viewModelScope.launch {
        repository.markRepairCompleted(id)
    }
}
