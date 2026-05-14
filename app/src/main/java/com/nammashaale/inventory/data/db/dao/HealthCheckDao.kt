package com.nammashaale.inventory.data.db.dao

import androidx.room.*
import com.nammashaale.inventory.data.model.HealthCheckRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthCheckDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: HealthCheckRecord)

    @Query("SELECT * FROM health_checks WHERE assetId = :assetId ORDER BY checkedDate DESC")
    fun getRecordsByAssetId(assetId: Int): Flow<List<HealthCheckRecord>>

    @Query("SELECT * FROM health_checks ORDER BY checkedDate DESC")
    fun getAllRecords(): Flow<List<HealthCheckRecord>>

    @Query("SELECT * FROM health_checks ORDER BY checkedDate DESC LIMIT 10")
    fun getRecentChecks(): Flow<List<HealthCheckRecord>>
}
