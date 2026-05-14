package com.nammashaale.inventory.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_checks")
data class HealthCheckRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val assetId: Int,
    val status: String,
    val notes: String = "",
    val checkedDate: Long = System.currentTimeMillis(),
    val checkedBy: String = "Teacher"
)
