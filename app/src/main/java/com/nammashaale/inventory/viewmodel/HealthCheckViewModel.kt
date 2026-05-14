package com.nammashaale.inventory.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammashaale.inventory.data.model.Asset
import com.nammashaale.inventory.data.model.HealthCheckRecord
import com.nammashaale.inventory.data.repository.AssetRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HealthCheckViewModel(private val repository: AssetRepository) : ViewModel() {

    private val _itemsToCheck = MutableStateFlow<List<Asset>>(emptyList())
    val itemsToCheck = _itemsToCheck.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex = _currentIndex.asStateFlow()

    private val _answers = MutableStateFlow<Map<Int, String>>(emptyMap())
    val answers = _answers.asStateFlow()

    private val _isComplete = MutableStateFlow(false)
    val isComplete = _isComplete.asStateFlow()

    init {
        loadBatch()
    }

    private fun loadBatch() {
        viewModelScope.launch {
            repository.getAllAssets().take(1).collect { assets ->
                // Sort by lastCheckedDate to ensure we rotate through all assets
                // Take 10 at a time for a manageable session
                _itemsToCheck.value = assets.sortedBy { it.lastCheckedDate }.take(10)
            }
        }
    }

    fun selectCondition(assetId: Int, status: String) {
        _answers.value = _answers.value + (assetId to status)
    }

    fun goNext() {
        if (_currentIndex.value < _itemsToCheck.value.size - 1) {
            _currentIndex.value++
        } else {
            submitAll()
        }
    }

    fun goBack() {
        if (_currentIndex.value > 0) {
            _currentIndex.value--
        }
    }

    fun submitAll() = viewModelScope.launch {
        _itemsToCheck.value.forEach { asset ->
            val status = _answers.value[asset.id] ?: asset.status
            
            // Update asset status and last checked date
            repository.updateAsset(asset.copy(status = status, lastCheckedDate = System.currentTimeMillis()))
            
            // Insert health check record
            repository.insertHealthCheck(
                HealthCheckRecord(
                    assetId = asset.id,
                    status = status,
                    notes = ""
                )
            )

            // Automate Issue Log and Repair Request creation
            if (status == "broken" || status == "repair") {
                repository.insertIssue(
                    com.nammashaale.inventory.data.model.IssueLog(
                        assetId = asset.id,
                        assetName = asset.name,
                        serialNumber = asset.serialNumber,
                        issueType = if (status == "broken") "Broken" else "Needs Repair",
                        description = "Detected during monthly health check."
                    )
                )

                // BOTH "broken" and "repair" now go to SDMC Repair Queue
                repository.insertRepairRequest(
                    com.nammashaale.inventory.data.model.RepairRequest(
                        assetId = asset.id,
                        assetName = asset.name,
                        serialNumber = asset.serialNumber,
                        actionRequired = if (status == "broken") "Major Repair/Replacement" else "General Maintenance",
                        priority = if (status == "broken") "high" else "medium"
                    )
                )
            }
        }
        _isComplete.value = true
    }

    fun reset() {
        _currentIndex.value = 0
        _answers.value = emptyMap()
        _isComplete.value = false
        loadBatch() // Load the next batch of assets that haven't been checked recently
    }
}
