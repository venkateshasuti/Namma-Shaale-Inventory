package com.nammashaale.inventory.data.db.dao

import androidx.room.*
import com.nammashaale.inventory.data.model.Asset
import kotlinx.coroutines.flow.Flow

@Dao
interface AssetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAsset(asset: Asset)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssets(assets: List<Asset>)

    @Update
    suspend fun updateAsset(asset: Asset)

    @Delete
    suspend fun deleteAsset(asset: Asset)

    @Query("SELECT * FROM assets ORDER BY dateAdded DESC")
    fun getAllAssets(): Flow<List<Asset>>

    @Query("SELECT * FROM assets WHERE id = :id")
    suspend fun getAssetById(id: Int): Asset?

    @Query("SELECT * FROM assets WHERE status = :status")
    fun getAssetsByStatus(status: String): Flow<List<Asset>>

    @Query("SELECT * FROM assets WHERE category = :category")
    fun getAssetsByCategory(category: String): Flow<List<Asset>>

    @Query("SELECT COUNT(*) FROM assets")
    fun getAssetCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM assets WHERE status = :status")
    fun getAssetCountByStatus(status: String): Flow<Int>

    @Query("SELECT * FROM assets WHERE name LIKE '%' || :query || '%' OR serialNumber LIKE '%' || :query || '%'")
    fun searchAssets(query: String): Flow<List<Asset>>
}
