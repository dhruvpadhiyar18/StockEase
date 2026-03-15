package com.stockease.inventory.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.stockease.inventory.data.database.AppDatabase
import com.stockease.inventory.data.model.Product
import com.stockease.inventory.data.model.Sale
import com.stockease.inventory.utils.NotificationHelper
import kotlinx.coroutines.launch

class SalesViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val productDao = db.productDao()
    private val saleDao = db.saleDao()

    private val _allProducts = productDao.getAllProducts()
    private var _filteredProducts: LiveData<List<Product>>? = null
    private val _productsForDropdown = MediatorLiveData<List<Product>>()
    val productsForDropdown: LiveData<List<Product>> = _productsForDropdown

    val allCategories: LiveData<List<String>> = productDao.getAllCategories()

    private val _saleResult = MutableLiveData<Result<Unit>>()
    val saleResult: LiveData<Result<Unit>> = _saleResult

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

    fun recordSale(product: Product, quantity: Int) {
        viewModelScope.launch {
            try {
                var updatedProduct: Product? = null
                db.withTransaction {
                    val productInDb = productDao.getProductById(product.id) ?: throw Exception("Product not found.")

                    if (productInDb.currentStock < quantity) {
                        throw Exception("Not enough stock to complete sale.")
                    }

                    val sale = Sale(
                        productId = productInDb.id,
                        quantity = quantity,
                        salePrice = productInDb.sellingPrice
                    )
                    saleDao.insertSale(sale)

                    updatedProduct = productInDb.copy(currentStock = productInDb.currentStock - quantity)
                    productDao.updateProduct(updatedProduct!!)
                }
                _saleResult.postValue(Result.success(Unit))

                // --- NEW: Check for low stock and send notification ---
                updatedProduct?.let {
                    if (it.currentStock <= it.lowStockLimit) {
                        NotificationHelper.sendLowStockNotification(getApplication(), it)
                    }
                }

            } catch (e: Exception) {
                Log.e("SalesViewModel", "Error recording sale", e)
                _saleResult.postValue(Result.failure(e))
            }
        }
    }
}