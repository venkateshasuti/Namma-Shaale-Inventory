package com.nammashaale.inventory.data.db.dao

import androidx.room.*
import com.nammashaale.inventory.data.model.RepairRequest
import kotlinx.coroutines.flow.Flow

@Dao
interface RepairRequestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: RepairRequest)

    @Update
    suspend fun updateRequest(request: RepairRequest)

    @Query("UPDATE repair_requests SET isCompleted = 1 WHERE id = :id")
    suspend fun markCompleted(id: Int)

    @Delete
    suspend fun deleteRequest(request: RepairRequest)

    @Query("SELECT * FROM repair_requests WHERE assetId = :assetId ORDER BY requestedDate DESC")
    fun getRequestsByAssetId(assetId: Int): Flow<List<RepairRequest>>

    @Query("SELECT * FROM repair_requests ORDER BY requestedDate DESC")
    fun getAllRequests(): Flow<List<RepairRequest>>

    @Query("SELECT * FROM repair_requests WHERE isCompleted = 0 ORDER BY requestedDate DESC")
    fun getPendingRequests(): Flow<List<RepairRequest>>
}
