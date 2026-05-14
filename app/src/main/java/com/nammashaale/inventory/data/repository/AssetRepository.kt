package com.nammashaale.inventory.data.repository

import com.nammashaale.inventory.data.db.dao.*
import com.nammashaale.inventory.data.model.*
import kotlinx.coroutines.flow.Flow

class AssetRepository(
    private val assetDao: AssetDao,
    private val healthCheckDao: HealthCheckDao,
    private val issueLogDao: IssueLogDao,
    private val repairRequestDao: RepairRequestDao
) {
    // Asset operations
    fun getAllAssets(): Flow<List<Asset>> = assetDao.getAllAssets()
    suspend fun getAssetById(id: Int): Asset? = assetDao.getAssetById(id)
    suspend fun insertAsset(asset: Asset) = assetDao.insertAsset(asset)
    suspend fun insertAssets(assets: List<Asset>) = assetDao.insertAssets(assets)
    suspend fun updateAsset(asset: Asset) = assetDao.updateAsset(asset)
    suspend fun deleteAsset(asset: Asset) = assetDao.deleteAsset(asset)
    fun getAssetsByStatus(status: String): Flow<List<Asset>> = assetDao.getAssetsByStatus(status)
    fun searchAssets(query: String): Flow<List<Asset>> = assetDao.searchAssets(query)
    fun getAssetCount(): Flow<Int> = assetDao.getAssetCount()
    fun getAssetCountByStatus(status: String): Flow<Int> = assetDao.getAssetCountByStatus(status)

    // Health Check operations
    suspend fun insertHealthCheck(record: HealthCheckRecord) = healthCheckDao.insertRecord(record)
    fun getHealthChecksForAsset(assetId: Int) = healthCheckDao.getRecordsByAssetId(assetId)
    fun getAllHealthChecks() = healthCheckDao.getAllRecords()
    fun getRecentHealthChecks() = healthCheckDao.getRecentChecks()

    // Issue Log operations
    suspend fun insertIssue(issue: IssueLog) = issueLogDao.insertIssue(issue)
    fun getAllIssues() = issueLogDao.getAllIssues()
    fun getOpenIssues() = issueLogDao.getOpenIssues()
    suspend fun resolveIssue(id: Int) = issueLogDao.resolveIssue(id)
    suspend fun deleteIssue(issue: IssueLog) = issueLogDao.deleteIssue(issue)

    // Repair Request operations
    suspend fun insertRepairRequest(request: RepairRequest) = repairRequestDao.insertRequest(request)
    fun getAllRepairRequests() = repairRequestDao.getAllRequests()
    fun getPendingRepairRequests() = repairRequestDao.getPendingRequests()
    suspend fun markRepairCompleted(id: Int) = repairRequestDao.markCompleted(id)
    suspend fun deleteRepairRequest(request: RepairRequest) = repairRequestDao.deleteRequest(request)
}
