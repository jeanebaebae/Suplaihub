package com.example.suplaihub

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.model.ProductDto
import com.example.suplaihub.data.repository.ProductRepository
import com.example.suplaihub.data.util.FormatUtils
import com.example.suplaihub.data.util.ProductImageLoader
import kotlinx.coroutines.launch

class SupplierDashboardFragment : Fragment(R.layout.fragment_supplier_dashboard) {

    private lateinit var productRepository: ProductRepository
    private val myProducts = mutableListOf<ProductDto>()
    private lateinit var adapter: RecyclerView.Adapter<RecyclerView.ViewHolder>
    private lateinit var tvTotalCatalogCount: TextView
    private lateinit var tvEmptyCatalog: TextView
    private lateinit var rvSupplierMyProducts: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val host = activity as? SupplierDashboardActivity ?: return

        productRepository = ProductRepository(ApiClient.getProductApiService(requireContext()))

        tvTotalCatalogCount = view.findViewById(R.id.tvTotalCatalogCount)
        tvEmptyCatalog = view.findViewById(R.id.tvEmptyCatalog)
        rvSupplierMyProducts = view.findViewById(R.id.rvSupplierMyProducts)

        view.findViewById<View>(R.id.btnAddCatalogProduct).setOnClickListener {
            host.openAddProduct()
        }

        rvSupplierMyProducts.layoutManager = LinearLayoutManager(requireContext())
        adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_supplier_dashboard_product, parent, false)
                return object : RecyclerView.ViewHolder(itemView) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = myProducts[position]
                val v = holder.itemView
                val unit = item.unit?.takeIf { it.isNotBlank() } ?: "kg"

                val ivProductImage = v.findViewById<ImageView>(R.id.ivProductImage)
                ProductImageLoader.load(
                    imageView = ivProductImage,
                    rawUrl = item.imageUrl,
                    fallbackResId = R.drawable.img_supplier_pp,
                    scope = viewLifecycleOwner.lifecycleScope
                )

                v.findViewById<TextView>(R.id.tvCategoryName).text =
                    item.categories?.name ?: "Umum"
                v.findViewById<TextView>(R.id.tvProductName).text = item.name
                v.findViewById<TextView>(R.id.tvProductPrice).text =
                    "${FormatUtils.formatRupiah(item.price)} "
                v.findViewById<TextView>(R.id.tvProductUnit).text = "/ $unit"
                v.findViewById<TextView>(R.id.tvProductStock).text =
                    "${FormatUtils.formatNumber(item.stock)} $unit"

                v.findViewById<ImageButton>(R.id.btnEditProduct).setOnClickListener {
                    host.openEditProduct(item)
                }

                v.findViewById<ImageButton>(R.id.btnDeleteProduct).setOnClickListener {
                    confirmDeleteProduct(item)
                }
            }

            override fun getItemCount(): Int = myProducts.size
        }
        rvSupplierMyProducts.adapter = adapter

        loadMyProducts()
    }

    private fun loadMyProducts() {
        tvEmptyCatalog.text = "Memuat katalog produk..."
        tvEmptyCatalog.visibility = View.VISIBLE
        rvSupplierMyProducts.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            val result = productRepository.getMyProducts()
            result.onSuccess { response ->
                val list = response.data.orEmpty()
                myProducts.clear()
                myProducts.addAll(list)
                adapter.notifyDataSetChanged()
                updateCatalogUi()
            }.onFailure { error ->
                tvTotalCatalogCount.text = "0"
                tvEmptyCatalog.text = error.message ?: "Gagal memuat katalog produk"
                tvEmptyCatalog.visibility = View.VISIBLE
                rvSupplierMyProducts.visibility = View.GONE
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Gagal memuat katalog produk",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun confirmDeleteProduct(product: ProductDto) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Produk")
            .setMessage("Yakin ingin menghapus \"${product.name}\"?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                deleteProduct(product)
            }
            .show()
    }

    private fun deleteProduct(product: ProductDto) {
        viewLifecycleOwner.lifecycleScope.launch {
            val result = productRepository.deleteProduct(product.id)
            result.onSuccess { response ->
                myProducts.removeAll { it.id == product.id }
                adapter.notifyDataSetChanged()
                updateCatalogUi()
                Toast.makeText(
                    requireContext(),
                    response.message.ifBlank { "Produk berhasil dihapus" },
                    Toast.LENGTH_SHORT
                ).show()
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Gagal menghapus produk",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun updateCatalogUi() {
        tvTotalCatalogCount.text = myProducts.size.toString()
        if (myProducts.isEmpty()) {
            tvEmptyCatalog.text = "Belum ada produk. Tambahkan produk katalog pertama Anda."
            tvEmptyCatalog.visibility = View.VISIBLE
            rvSupplierMyProducts.visibility = View.GONE
        } else {
            tvEmptyCatalog.visibility = View.GONE
            rvSupplierMyProducts.visibility = View.VISIBLE
        }
    }
}
