package com.stockease.inventory.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.stockease.inventory.data.model.Product

@Dao
interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProduct(product: Product)

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): LiveData<List<Product>>

    @Query("SELECT * FROM products WHERE id = :productId")
    suspend fun getProductById(productId: Long): Product?

    @Query("SELECT * FROM products WHERE category = :category ORDER BY name ASC")
    fun getProductsByCategory(category: String): LiveData<List<Product>>

    @Query("""
        SELECT p.* FROM products p
        LEFT JOIN (SELECT productId, SUM(quantity) as total_sold FROM sales GROUP BY productId) as s
        ON p.id = s.productId
        ORDER BY s.total_sold DESC, p.name ASC
    """)
    fun getProductsSortedBySales(): LiveData<List<Product>>

    @Query("SELECT COUNT(id) FROM products")
    fun getTotalProductsCount(): LiveData<Int>

    @Query("SELECT * FROM products WHERE currentStock <= lowStockLimit ORDER BY currentStock ASC")
    fun getLowStockProducts(): LiveData<List<Product>>

    @Query("SELECT DISTINCT category FROM products ORDER BY category ASC")
    fun getAllCategories(): LiveData<List<String>>

    // -- Backup/Restore Functions --
    @Query("SELECT * FROM products")
    suspend fun getAllProductsForBackup(): List<Product>

    @Query("DELETE FROM products")
    suspend fun clearProducts()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllProducts(products: List<Product>)
}
