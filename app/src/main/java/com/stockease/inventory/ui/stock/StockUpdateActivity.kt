package com.stockease.inventory.ui.stock

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.stockease.inventory.R
import com.stockease.inventory.data.model.Product
import com.stockease.inventory.databinding.ActivityStockUpdateBinding
import com.stockease.inventory.viewmodel.StockUpdateViewModel

class StockUpdateActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStockUpdateBinding
    private val viewModel: StockUpdateViewModel by viewModels()

    private var currentProductList: List<Product> = emptyList()
    private var selectedProduct: Product? = null
    private var categoryList: List<String> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStockUpdateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        observeViewModel()
        setupListeners()
    }

    private fun observeViewModel() {
        // Observe the list of products for the dropdown
        viewModel.productsForDropdown.observe(this) { products ->
            currentProductList = products
            val productNames = products.map { it.name }
            val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, productNames)
            binding.productAutocomplete.setAdapter(adapter)
        }

        // Observe the list of all categories for the filter menu
        viewModel.allCategories.observe(this) { categories ->
            categoryList = categories
        }

        viewModel.updateResult.observe(this) { result ->
            result.onSuccess {
                Toast.makeText(this, "Stock updated successfully", Toast.LENGTH_SHORT).show()
                finish()
            }.onFailure {
                Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupListeners() {
        binding.productAutocomplete.setOnItemClickListener { parent, _, position, _ ->
            val selectedName = parent.getItemAtPosition(position) as String
            selectedProduct = currentProductList.find { it.name == selectedName }
            binding.unitLabel.text = selectedProduct?.unitOfMeasure ?: ""
        }

        binding.submitStockUpdateButton.setOnClickListener { submitStockUpdate() }
    }

    private fun submitStockUpdate() {
        val productToUpdate = selectedProduct
        val quantity = binding.quantityEditText.text.toString().toIntOrNull()

        if (productToUpdate == null) {
            binding.productAutocomplete.error = "Please select a product"
            return
        }

        if (quantity == null || quantity <= 0) {
            binding.quantityLayout.error = "Enter a valid quantity"
            return
        }

        val isStockIn = binding.stockDirectionGroup.checkedRadioButtonId == binding.radioStockIn.id
        viewModel.updateStock(productToUpdate, quantity, isStockIn)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_filter_only, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_filter -> {
                showFilterMenu()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showFilterMenu() {
        val anchor = findViewById<View>(R.id.action_filter) ?: return
        val popup = PopupMenu(this, anchor)

        popup.menu.add("All")
        categoryList.forEach { category ->
            popup.menu.add(category)
        }

        popup.setOnMenuItemClickListener { menuItem ->
            val selectedCategory = menuItem.title.toString()
            binding.productAutocomplete.setText("", false) // Clear selection
            selectedProduct = null
            binding.unitLabel.text = ""
            if (selectedCategory == "All") {
                viewModel.setFilter(null)
                supportActionBar?.subtitle = null
            } else {
                viewModel.setFilter(selectedCategory)
                supportActionBar?.subtitle = "Filtered by: $selectedCategory"
            }
            true
        }
        popup.show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}