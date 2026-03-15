package com.stockease.inventory.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.stockease.inventory.data.database.AppDatabase
import com.stockease.inventory.data.model.Product
import kotlinx.coroutines.launch

class LowStockViewModel(application: Application) : AndroidViewModel(application) {

    private val productDao = AppDatabase.getInstance(application).productDao()

    /**
     * LiveData holding the list of all products that are low on stock.
     */
    val lowStockProducts: LiveData<List<Product>> = productDao.getLowStockProducts()

    /**
     * Deletes a product from the database.
     */
    fun delete(product: Product) {
        viewModelScope.launch {
            productDao.deleteProduct(product)
        }
    }
}
