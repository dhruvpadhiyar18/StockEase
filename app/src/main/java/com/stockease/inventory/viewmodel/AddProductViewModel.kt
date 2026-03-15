package com.stockease.inventory.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.stockease.inventory.data.database.AppDatabase
import com.stockease.inventory.data.model.Product
import kotlinx.coroutines.launch

class AddProductViewModel(application: Application) : AndroidViewModel(application) {

    private val productDao = AppDatabase.getInstance(application).productDao()

    private val _saveResult = MutableLiveData<Result<Unit>>()
    val saveResult: LiveData<Result<Unit>> = _saveResult

    fun saveProduct(
        name: String,
        category: String,
        costPrice: Double,
        sellingPrice: Double,
        currentStock: Int,
        lowStockLimit: Int,
        unitOfMeasure: String
    ) {
        viewModelScope.launch {
            try {
                val product = Product(
                    name = name,
                    category = category,
                    costPrice = costPrice,
                    sellingPrice = sellingPrice,
                    currentStock = currentStock,
                    lowStockLimit = lowStockLimit,
                    unitOfMeasure = unitOfMeasure
                )
                productDao.insertProduct(product)
                _saveResult.postValue(Result.success(Unit))
            } catch (e: Exception) {
                Log.e("AddProductViewModel", "Error saving product", e)
                _saveResult.postValue(Result.failure(e))
            }
        }
    }
}