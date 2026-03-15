package com.stockease.inventory.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "products", indices = [Index(value = ["name"], unique = true)])
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String,
    val costPrice: Double,
    val sellingPrice: Double,
    var currentStock: Int,
    val lowStockLimit: Int,
    val unitOfMeasure: String
)
