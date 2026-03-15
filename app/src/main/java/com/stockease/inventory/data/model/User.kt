package com.stockease.inventory.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a user in the local database.
 * The phone number is the primary key, as it must be unique.
 */
@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val phoneNumber: String,
    val passwordHash: String
)
