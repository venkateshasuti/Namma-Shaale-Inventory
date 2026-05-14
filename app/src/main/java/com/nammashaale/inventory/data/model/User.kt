package com.nammashaale.inventory.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val username: String,
    val email: String,
    val teacherId: String,
    val password: String,
    val profilePictureUri: String? = null
)
