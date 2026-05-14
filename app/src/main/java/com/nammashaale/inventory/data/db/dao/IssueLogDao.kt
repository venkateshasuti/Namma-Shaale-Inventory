package com.nammashaale.inventory.data.db.dao

import androidx.room.*
import com.nammashaale.inventory.data.model.IssueLog
import kotlinx.coroutines.flow.Flow

@Dao
interface IssueLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssue(issue: IssueLog)

    @Query("SELECT * FROM issue_logs ORDER BY reportedDate DESC")
    fun getAllIssues(): Flow<List<IssueLog>>

    @Query("SELECT * FROM issue_logs WHERE isResolved = 0 ORDER BY reportedDate DESC")
    fun getOpenIssues(): Flow<List<IssueLog>>

    @Query("UPDATE issue_logs SET isResolved = 1 WHERE id = :id")
    suspend fun resolveIssue(id: Int)

    @Delete
    suspend fun deleteIssue(issue: IssueLog)
}
