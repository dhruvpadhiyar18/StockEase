package com.stockease.inventory.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.stockease.inventory.data.database.AppDatabase
import com.stockease.inventory.data.model.Product
import kotlinx.coroutines.launch
import java.util.Calendar

// Represents a summary of a single item's sales for the day
data class SoldItem(
    val product: Product,
    val quantitySold: Int
)

// The main report data class, now with a list of sold items
data class DailyReport(
    val totalRevenue: Double,
    val totalCost: Double,
    val totalProfit: Double,
    val soldItems: List<SoldItem> // Changed from single best seller to a list
)

class DailyReportViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val saleDao = db.saleDao()
    private val productDao = db.productDao()

    private val _report = MutableLiveData<DailyReport?>()
    val report: LiveData<DailyReport?> = _report

    fun generateReportForDay(day: Calendar) {
        viewModelScope.launch {
            val startOfDay = day.clone() as Calendar
            startOfDay.set(Calendar.HOUR_OF_DAY, 0)
            startOfDay.set(Calendar.MINUTE, 0)
            startOfDay.set(Calendar.SECOND, 0)

            val endOfDay = day.clone() as Calendar
            endOfDay.set(Calendar.HOUR_OF_DAY, 23)
            endOfDay.set(Calendar.MINUTE, 59)
            endOfDay.set(Calendar.SECOND, 59)

            val salesForDay = saleDao.getSalesForDay(startOfDay.timeInMillis, endOfDay.timeInMillis)

            var totalRevenue = 0.0
            var totalCost = 0.0
            val itemSales = mutableMapOf<Long, Int>()

            for (sale in salesForDay) {
                val product = productDao.getProductById(sale.productId)
                if (product != null) {
                    totalRevenue += sale.salePrice * sale.quantity
                    totalCost += product.costPrice * sale.quantity
                    itemSales[sale.productId] = (itemSales[sale.productId] ?: 0) + sale.quantity
                }
            }

            // --- NEW: Create a sorted list of all sold items ---
            val soldItemsList = mutableListOf<SoldItem>()
            for ((productId, quantity) in itemSales) {
                val product = productDao.getProductById(productId)
                if (product != null) {
                    soldItemsList.add(SoldItem(product, quantity))
                }
            }
            // Sort the list from highest quantity to lowest
            val sortedSoldItems = soldItemsList.sortedByDescending { it.quantitySold }

            _report.postValue(
                DailyReport(
                    totalRevenue = totalRevenue,
                    totalCost = totalCost,
                    totalProfit = totalRevenue - totalCost,
                    soldItems = sortedSoldItems
                )
            )
        }
    }
}