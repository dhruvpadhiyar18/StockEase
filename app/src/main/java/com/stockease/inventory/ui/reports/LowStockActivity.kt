package com.stockease.inventory.ui.reports

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.stockease.inventory.data.model.Product
import com.stockease.inventory.databinding.ActivityLowStockBinding
import com.stockease.inventory.ui.products.ProductListAdapter
import com.stockease.inventory.viewmodel.LowStockViewModel

class LowStockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLowStockBinding
    private val viewModel: LowStockViewModel by viewModels()
    private lateinit var productAdapter: ProductListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLowStockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        // CORRECTED: Pass the delete listener to the adapter
        productAdapter = ProductListAdapter { product ->
            showDeleteConfirmationDialog(product)
        }
        binding.lowStockRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@LowStockActivity)
            adapter = productAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.lowStockProducts.observe(this) { products ->
            productAdapter.submitList(products)
        }
    }

    // NEW: Confirmation dialog for deleting a product
    private fun showDeleteConfirmationDialog(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete '${product.name}'? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.delete(product)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
