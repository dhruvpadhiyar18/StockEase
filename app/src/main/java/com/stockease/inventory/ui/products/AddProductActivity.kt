package com.stockease.inventory.ui.products

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.stockease.inventory.R
import com.stockease.inventory.databinding.ActivityAddProductBinding
import com.stockease.inventory.viewmodel.AddProductViewModel

data class UnitOfMeasure(val displayName: String, val saveValue: String) {
    override fun toString(): String = displayName
}

class AddProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddProductBinding
    private val viewModel: AddProductViewModel by viewModels()

    private val unitsList = listOf(
        UnitOfMeasure("Kilogram", "kg"), UnitOfMeasure("Gram", "g"), UnitOfMeasure("Milligram", "mg"),
        UnitOfMeasure("Liter", "L"), UnitOfMeasure("Milliliter", "ml"),
        UnitOfMeasure("Piece", "pc"), UnitOfMeasure("Packet", "pkt"), UnitOfMeasure("Bottle", "btl"),
        UnitOfMeasure("Box", "box"), UnitOfMeasure("Jar", "jar"), UnitOfMeasure("Can", "can"),
        UnitOfMeasure("Bundle", "bndl"), UnitOfMeasure("Bunch", "bunch"), UnitOfMeasure("Set", "set"),
        UnitOfMeasure("Pouch", "pouch"), UnitOfMeasure("Sachet", "sachet"), UnitOfMeasure("Bar", "bar"),
        UnitOfMeasure("Stick", "stick"), UnitOfMeasure("Roll", "roll")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupUnitSpinner()
        setupCategoryAutocomplete()

        binding.saveProductButton.setOnClickListener { saveProduct() }

        observeViewModel()
    }
    
    private fun observeViewModel(){
        viewModel.saveResult.observe(this) { result ->
            result.onSuccess {
                Toast.makeText(this, getString(R.string.toast_product_saved), Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure { exception ->
                val errorMessage = if (exception.message?.contains("UNIQUE constraint failed") == true) {
                    getString(R.string.error_product_name_exists)
                } else {
                    getString(R.string.error_saving_product)
                }
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupUnitSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, unitsList)
        binding.unitSpinner.adapter = adapter
    }

    private fun setupCategoryAutocomplete() {
        val categories = resources.getStringArray(R.array.grocery_categories)
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.categoryAutocomplete.setAdapter(adapter)

        binding.categoryAutocomplete.setOnItemClickListener { _, _, _, _ ->
            if (binding.categoryAutocomplete.text.toString() == getString(R.string.category_other)) {
                binding.customCategoryLayout.visibility = View.VISIBLE
            } else {
                binding.customCategoryLayout.visibility = View.GONE
            }
        }
    }

    private fun saveProduct() {
        val name = binding.productNameEditText.text.toString().trim()
        var category = binding.categoryAutocomplete.text.toString().trim()
        val selectedUnit = binding.unitSpinner.selectedItem as UnitOfMeasure
        val unitToSave = selectedUnit.saveValue
        
        val costPrice = binding.costPriceEditText.text.toString().toDoubleOrNull()
        val sellingPrice = binding.sellingPriceEditText.text.toString().toDoubleOrNull()
        val currentStock = binding.currentStockEditText.text.toString().toIntOrNull()
        val lowStockLimit = binding.lowStockLimitEditText.text.toString().toIntOrNull()

        if (category == getString(R.string.category_other)) {
            category = binding.customCategoryEditText.text.toString().trim()
        }

        // --- Improved Validation ---
        var isValid = true
        if (name.isBlank()) {
            binding.productNameLayout.error = getString(R.string.error_field_empty)
            isValid = false
        }
        if (category.isBlank()) {
            binding.categoryLayout.error = getString(R.string.error_field_empty)
            isValid = false
        }
        if (costPrice == null || costPrice < 0) {
            binding.costPriceLayout.error = getString(R.string.error_invalid_number)
            isValid = false
        }
         if (sellingPrice == null || sellingPrice < 0) {
            binding.sellingPriceLayout.error = getString(R.string.error_invalid_number)
            isValid = false
        }
        if (currentStock == null || currentStock < 0) {
            binding.currentStockLayout.error = getString(R.string.error_invalid_number)
            isValid = false
        }
        if (lowStockLimit == null || lowStockLimit < 0) {
            binding.lowStockLimitLayout.error = getString(R.string.error_invalid_number)
            isValid = false
        }

        if (!isValid) return

        viewModel.saveProduct(
            name = name, category = category, costPrice = costPrice!!, sellingPrice = sellingPrice!!,
            currentStock = currentStock!!, lowStockLimit = lowStockLimit!!, unitOfMeasure = unitToSave
        )
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}