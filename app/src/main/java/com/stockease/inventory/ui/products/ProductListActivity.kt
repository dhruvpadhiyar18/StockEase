package com.stockease.inventory.ui.products

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.PopupMenu
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.stockease.inventory.R
import com.stockease.inventory.data.model.Product
import com.stockease.inventory.databinding.ActivityProductListBinding
import com.stockease.inventory.viewmodel.ProductListViewModel
import com.stockease.inventory.viewmodel.SortOrder

class ProductListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductListBinding
    private val viewModel: ProductListViewModel by viewModels()
    private lateinit var productAdapter: ProductListAdapter

    private var categoryList: List<String> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        productAdapter = ProductListAdapter { product ->
            // This lambda is called when the delete button is clicked
            showDeleteConfirmationDialog(product)
        }
        binding.productRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@ProductListActivity)
            adapter = productAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.products.observe(this) { products ->
            productAdapter.submitList(products)
        }

        viewModel.allCategories.observe(this) { categories ->
            categoryList = categories
        }
    }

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

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_product_list, menu)
        menuInflater.inflate(R.menu.menu_sort, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_filter -> {
                showFilterMenu()
                true
            }
            R.id.action_sort -> {
                showSortMenu()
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

    private fun showSortMenu() {
        val anchor = findViewById<View>(R.id.action_sort) ?: return
        val popup = PopupMenu(this, anchor)
        popup.menu.add("Alphabetical")
        popup.menu.add("Best Selling")

        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.title) {
                "Alphabetical" -> viewModel.setSortOrder(SortOrder.ALPHABETICAL)
                "Best Selling" -> viewModel.setSortOrder(SortOrder.BEST_SELLING)
            }
            true
        }
        popup.show()
    }

    override fun onSupportNavigateUp(): Boolean {
        viewModel.setFilter(null)
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}