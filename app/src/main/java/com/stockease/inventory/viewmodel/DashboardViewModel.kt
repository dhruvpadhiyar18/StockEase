package com.stockease.inventory.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.stockease.inventory.data.database.AppDatabase

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val productDao = db.productDao()

    val totalProductsCount: LiveData<Int> = productDao.getTotalProductsCount()
    val lowStockCount: LiveData<Int> = productDao.getLowStockProducts().map { it.size }

}
