package com.stockease.inventory.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.stockease.inventory.data.database.AppDatabase
import com.stockease.inventory.data.model.Product
import com.stockease.inventory.utils.NotificationHelper
import kotlinx.coroutines.launch

class StockUpdateViewModel(application: Application) : AndroidViewModel(application) {

    private val productDao = AppDatabase.getInstance(application).productDao()

    private val _allProducts = productDao.getAllProducts()
    private var _filteredProducts: LiveData<List<Product>>? = null
    private val _productsForDropdown = MediatorLiveData<List<Product>>()
    val productsForDropdown: LiveData<List<Product>> = _productsForDropdown

    val allCategories: LiveData<List<String>> = productDao.getAllCategories()

    private val _updateResult = MutableLiveData<Result<Unit>>()
    val updateResult: LiveData<Result<Unit>> = _updateResult

    init {
        _productsForDropdown.addSource(_allProducts) { _productsForDropdown.value = it }
    }

    fun setFilter(category: String?) {
        _filteredProducts?.let { _productsForDropdown.removeSource(it) }
        _productsForDropdown.removeSource(_allProducts)

        if (category == null) {
            _productsForDropdown.addSource(_allProducts) { _productsForDropdown.value = it }
        } else {
            _filteredProducts = productDao.getProductsByCategory(category)
            _filteredProducts?.let { source ->
                _productsForDropdown.addSource(source) { _productsForDropdown.value = it }
            }
        }
    }

    fun updateStock(product: Product, quantity: Int, isStockIn: Boolean) {
        viewModelScope.launch {
            try {
                val newStock = if (isStockIn) {
                    product.currentStock + quantity
                } else {
                    product.currentStock - quantity
                }

                if (newStock < 0) {
                    throw Exception("Stock cannot be negative.")
                }

                val updatedProduct = product.copy(currentStock = newStock)
                productDao.updateProduct(updatedProduct)
                _updateResult.postValue(Result.success(Unit))

                // --- NEW: Check for low stock and send notification ---
                if (!isStockIn && newStock <= product.lowStockLimit) {
                    NotificationHelper.sendLowStockNotification(getApplication(), updatedProduct)
                }

            } catch (e: Exception) {
                Log.e("StockUpdateViewModel", "Error updating stock", e)
                _updateResult.postValue(Result.failure(e))
            }
        }
    }
}