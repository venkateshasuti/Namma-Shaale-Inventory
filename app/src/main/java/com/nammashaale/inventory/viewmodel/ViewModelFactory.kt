package com.nammashaale.inventory.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nammashaale.inventory.data.repository.AssetRepository
import com.nammashaale.inventory.data.repository.AuthRepository

class ViewModelFactory(
    private val assetRepository: AssetRepository,
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(authRepository) as T
        }
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(assetRepository) as T
        }
        if (modelClass.isAssignableFrom(AssetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AssetViewModel(assetRepository) as T
        }
        if (modelClass.isAssignableFrom(HealthCheckViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HealthCheckViewModel(assetRepository) as T
        }
        if (modelClass.isAssignableFrom(IssueViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return IssueViewModel(assetRepository) as T
        }
        if (modelClass.isAssignableFrom(ReportViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ReportViewModel(assetRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
