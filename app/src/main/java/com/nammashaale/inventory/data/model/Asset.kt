package com.nammashaale.inventory.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assets")
data class Asset(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,           // "Lab Equipment" | "Sports Kit" | "Technology" | "Furniture" | "Art & Craft"
    val serialNumber: String,
    val status: String,             // "working" | "repair" | "broken"
    val photoUri: String = "",
    val notes: String = "",
    val dateAdded: Long = System.currentTimeMillis(),
    val lastCheckedDate: Long = System.currentTimeMillis()
)
