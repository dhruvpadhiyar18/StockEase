package com.stockease.inventory.data.model

import com.stockease.inventory.data.model.Product
import com.stockease.inventory.data.model.Sale
import com.stockease.inventory.data.model.User

data class BackupData(
    val appVersion: Int,
    val backupDate: Long,
    val users: List<User>,
    val products: List<Product>,
    val sales: List<Sale>
)
