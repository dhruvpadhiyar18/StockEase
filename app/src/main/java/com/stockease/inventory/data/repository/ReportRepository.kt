package com.stockease.inventory.data.repository

import android.content.Context
import com.stockease.inventory.data.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportRepository(context: Context) {

    private val db = AppDatabase.getInstance(context)

    suspend fun getSalesDataAsCsv(): String = withContext(Dispatchers.IO) {
        val sales = db.saleDao().getAllSalesForBackup()
        val products = db.productDao().getAllProductsForBackup().associateBy { it.id }

        val csvBuilder = StringBuilder()
        // Add CSV Header
        csvBuilder.append("Date,Product Name,Quantity Sold,Selling Price,Total Amount,Total Profit\n")

        // Add Rows
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        for (sale in sales) {
            val product = products[sale.productId]
            if (product != null) {
                val date = dateFormat.format(Date(sale.timestamp))
                val productName = product.name
                val quantity = sale.quantity
                val sellingPrice = sale.salePrice
                val totalAmount = quantity * sellingPrice
                val totalCost = quantity * product.costPrice
                val totalProfit = totalAmount - totalCost

                csvBuilder.append("$date,\"$productName\",$quantity,$sellingPrice,$totalAmount,$totalProfit\n")
            }
        }
        csvBuilder.toString()
    }
}