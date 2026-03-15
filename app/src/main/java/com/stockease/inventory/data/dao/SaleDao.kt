package com.stockease.inventory.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.stockease.inventory.data.model.Sale

@Dao
interface SaleDao {

    @Insert
    suspend fun insertSale(sale: Sale)

    @Query("SELECT * FROM sales WHERE timestamp BETWEEN :startTime AND :endTime")
    suspend fun getSalesForDay(startTime: Long, endTime: Long): List<Sale>

    @Query("SELECT SUM(salePrice * quantity) FROM sales WHERE timestamp >= :startOfDay")
    fun getTodaySalesTotal(startOfDay: Long): LiveData<Double?>

    // --- NEW: For Undo Feature ---
    @Query("SELECT * FROM sales ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastSale(): Sale?

    @Delete
    suspend fun deleteSale(sale: Sale)

    // -- Backup/Restore Functions --
    @Query("SELECT * FROM sales")
    suspend fun getAllSalesForBackup(): List<Sale>

    @Query("DELETE FROM sales")
    suspend fun clearSales()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSales(sales: List<Sale>)
}
