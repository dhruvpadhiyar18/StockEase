package com.stockease.inventory.ui.reports

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stockease.inventory.databinding.ItemSoldProductBinding
import com.stockease.inventory.viewmodel.SoldItem

class SoldItemsAdapter : ListAdapter<SoldItem, SoldItemsAdapter.SoldItemViewHolder>(SoldItemDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SoldItemViewHolder {
        val binding = ItemSoldProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SoldItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SoldItemViewHolder, position: Int) {
        val soldItem = getItem(position)
        holder.bind(soldItem)
    }

    class SoldItemViewHolder(private val binding: ItemSoldProductBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(soldItem: SoldItem) {
            binding.productName.text = soldItem.product.name
            binding.quantitySold.text = "${soldItem.quantitySold} ${soldItem.product.unitOfMeasure}"
        }
    }

    class SoldItemDiffCallback : DiffUtil.ItemCallback<SoldItem>() {
        override fun areItemsTheSame(oldItem: SoldItem, newItem: SoldItem): Boolean {
            return oldItem.product.id == newItem.product.id
        }

        override fun areContentsTheSame(oldItem: SoldItem, newItem: SoldItem): Boolean {
            return oldItem == newItem
        }
    }
}
