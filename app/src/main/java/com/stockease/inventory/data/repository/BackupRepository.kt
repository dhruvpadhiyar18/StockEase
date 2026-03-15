package com.stockease.inventory.data.repository

import android.content.Context
import com.google.gson.Gson
import com.stockease.inventory.data.database.AppDatabase
import com.stockease.inventory.data.model.BackupData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.room.withTransaction

// Forcing overwrite with correct implementation
class BackupRepository(context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val gson = Gson()

    suspend fun getBackupData(): BackupData = withContext(Dispatchers.IO) {
        BackupData(
            appVersion = 1, // Using hardcoded '1' for build stability
            backupDate = System.currentTimeMillis(),
            users = db.userDao().getAllUsersForBackup(),
            products = db.productDao().getAllProductsForBackup(),
            sales = db.saleDao().getAllSalesForBackup()
        )
    }

    suspend fun restoreDataFromBackup(backupJson: String) = withContext(Dispatchers.IO) {
        val backupData = try {
            gson.fromJson(backupJson, BackupData::class.java)
        } catch (e: Exception) {
            throw IllegalArgumentException("Invalid or corrupted backup file.")
        }

        db.withTransaction {
            // SAFER DELETE ORDER
            db.saleDao().clearSales()
            db.productDao().clearProducts()
            db.userDao().clearUsers()

            // SAFER INSERT ORDER
            db.userDao().insertAllUsers(backupData.users)
            db.productDao().insertAllProducts(backupData.products)
            db.saleDao().insertAllSales(backupData.sales)
        }
    }
}