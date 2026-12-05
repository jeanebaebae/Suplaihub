package com.example.suplaihub.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.suplaihub.R
import com.example.suplaihub.model.Product

class ProductSearchAdapter : RecyclerView.Adapter<ProductSearchAdapter.VH>() {
    private val items = mutableListOf<Product>()

    fun setData(newItems: List<Product>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    inner class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvProductName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvProductPrice)
        val tvMoq: TextView = itemView.findViewById(R.id.tvProductMoq)
        val tvCategory: TextView = itemView.findViewById(R.id.tvProductCategory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        // ✅ Ganti layout ke item_product_grid
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product_grid, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        holder.tvName.text = item.nama
        holder.tvPrice.text = item.harga
        holder.tvMoq.text = "Min. ${item.moq}"

        // Karena data mock kita belum ada kategorinya, kita hardcode dulu
        holder.tvCategory.text = "KATEGORI"
    }

    override fun getItemCount() = items.size
}