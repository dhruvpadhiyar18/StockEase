package com.stockease.inventory.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.stockease.inventory.data.database.AppDatabase
import java.util.Calendar

class UndoRepository(context: Context) {

    private val db = AppDatabase.getInstance(context)

    suspend fun undoLastSale(): Result<Unit> = kotlin.runCatching {
        db.withTransaction {
            val lastSale = db.saleDao().getLastSale() ?: throw IllegalStateException("No sale found to undo.")

            // Check if the sale was today
            val today = Calendar.getInstance()
            today.set(Calendar.HOUR_OF_DAY, 0)
            today.set(Calendar.MINUTE, 0)
            today.set(Calendar.SECOND, 0)

            if (lastSale.timestamp < today.timeInMillis) {
                throw IllegalStateException("Cannot undo sales from previous days.")
            }

            val product = db.productDao().getProductById(lastSale.productId) ?: throw IllegalStateException("Associated product not found.")

            // Restore stock
            val updatedProduct = product.copy(currentStock = product.currentStock + lastSale.quantity)
            db.productDao().updateProduct(updatedProduct)

            // Delete the sale record
            db.saleDao().deleteSale(lastSale)
        }
    }
}