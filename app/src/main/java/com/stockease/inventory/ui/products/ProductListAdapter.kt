package com.stockease.inventory.ui.products

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stockease.inventory.data.model.Product
import com.stockease.inventory.databinding.ItemProductBinding

class ProductListAdapter(
    private val onDeleteClicked: (Product) -> Unit
) : ListAdapter<Product, ProductListAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding, onDeleteClicked)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = getItem(position)
        holder.bind(product)
    }

    class ProductViewHolder(
        private val binding: ItemProductBinding,
        private val onDeleteClicked: (Product) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        private var currentProduct: Product? = null

        init {
            binding.deleteButton.setOnClickListener {
                currentProduct?.let { product ->
                    onDeleteClicked(product)
                }
            }
        }

        fun bind(product: Product) {
            currentProduct = product
            binding.productName.text = product.name
            binding.productCategory.text = product.category
            binding.currentStock.text = product.currentStock.toString()
            binding.stockUnit.text = product.unitOfMeasure

            if (product.currentStock <= product.lowStockLimit) {
                binding.lowStockWarning.visibility = View.VISIBLE
            } else {
                binding.lowStockWarning.visibility = View.GONE
            }
        }
    }

    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }
}