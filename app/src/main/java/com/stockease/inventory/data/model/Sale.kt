package com.stockease.inventory.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a single sales transaction.
 */
@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Long,
    val quantity: Int,
    val salePrice: Double, // The price at the time of sale
    val timestamp: Long = System.currentTimeMillis()
)
