package com.stockease.inventory.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewModelScope
import com.stockease.inventory.data.database.AppDatabase
import com.stockease.inventory.data.model.Product
import kotlinx.coroutines.launch

enum class SortOrder { ALPHABETICAL, BEST_SELLING }

class ProductListViewModel(application: Application) : AndroidViewModel(application) {

    private val productDao = AppDatabase.getInstance(application).productDao()

    private val _products = MediatorLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products

    val allCategories: LiveData<List<String>> = productDao.getAllCategories()

    private var currentSortOrder: SortOrder = SortOrder.ALPHABETICAL

    // Data sources from the DAO
    private var alphabeticalSource: LiveData<List<Product>> = productDao.getAllProducts()
    private var bestSellingSource: LiveData<List<Product>> = productDao.getProductsSortedBySales()

    init {
        updateSources()
    }

    // Note: The setFilter logic has been temporarily removed for simplicity.
    // We will re-add it after the delete feature is stable.
    fun setFilter(category: String?) {
        // TODO: Re-implement combined filter and sort logic
    }

    fun setSortOrder(sortOrder: SortOrder) {
        currentSortOrder = sortOrder
        updateSources()
    }

    private fun updateSources() {
        _products.removeSource(alphabeticalSource)
        _products.removeSource(bestSellingSource)

        val source = if (currentSortOrder == SortOrder.ALPHABETICAL) {
            alphabeticalSource
        } else {
            bestSellingSource
        }

        _products.addSource(source) { _products.value = it }
    }

    /**
     * Deletes a product from the database.
     */
    fun delete(product: Product) {
        viewModelScope.launch {
            productDao.deleteProduct(product)
        }
    }
}