package com.nammashaale.inventory.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "issue_logs")
data class IssueLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val assetId: Int,
    val assetName: String,
    val serialNumber: String,
    val issueType: String,          // "Lost" | "Damaged" | "Stolen" | "Expired" | "Other"
    val description: String,
    val reportedDate: Long = System.currentTimeMillis(),
    val isResolved: Boolean = false
)
