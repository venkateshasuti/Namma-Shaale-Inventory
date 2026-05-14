package com.nammashaale.inventory.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "repair_requests")
data class RepairRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val assetId: Int,
    val assetName: String,
    val serialNumber: String,
    val actionRequired: String,
    val priority: String,           // "high" | "medium" | "low"
    val requestedDate: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false
)
