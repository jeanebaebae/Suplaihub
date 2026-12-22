package com.example.suplaihub

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.repository.ProductRepository
import com.example.suplaihub.data.util.FormatUtils
import com.example.suplaihub.data.util.ProductImageLoader
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private data class HomeSupplierUi(
        val supplierId: String,
        val name: String,
        val avatarUrl: String?,
        val categorySummary: String,
        val productCount: Int,
        val minPrice: Double
    )

    private val supplierList = mutableListOf<HomeSupplierUi>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val host = activity as? MainActivity ?: return

        view.findViewById<View>(R.id.btnCart).setOnClickListener {
            host.openCart()
        }

        view.findViewById<View>(R.id.searchLayout).setOnClickListener {
            host.openSearch()
        }

        view.findViewById<View>(R.id.btnExploreSupplier).setOnClickListener {
            host.openSearch("", openSupplierTab = true)
        }

        val tvAllCategories = view.findViewById<TextView>(R.id.tvAllCategories)
        tvAllCategories.setOnClickListener {
            host.openSearch()
        }

        view.findViewById<View>(R.id.btnSeeAllSuppliers).setOnClickListener {
            host.openSearch("", openSupplierTab = true)
        }

        data class CategorySlot(
            val container: View,
            val labelView: TextView,
            val slug: String,
            var categoryName: String
        )

        val categorySlots = listOf(
            CategorySlot(
                container = view.findViewById(R.id.catBahanBaku),
                labelView = view.findViewById(R.id.tvCatBahanBaku),
                slug = "bahan-baku",
                categoryName = "Bahan Baku"
            ),
            CategorySlot(
                container = view.findViewById(R.id.catKemasan),
                labelView = view.findViewById(R.id.tvCatKemasan),
                slug = "kemasan",
                categoryName = "Kemasan"
            ),
            CategorySlot(
                container = view.findViewById(R.id.catLogistik),
                labelView = view.findViewById(R.id.tvCatLogistik),
                slug = "logistik",
                categoryName = "Logistik"
            ),
            CategorySlot(
                container = view.findViewById(R.id.catMesin),
                labelView = view.findViewById(R.id.tvCatMesin),
                slug = "mesin",
                categoryName = "Mesin"
            ),
            CategorySlot(
                container = view.findViewById(R.id.catJasaB2B),
                labelView = view.findViewById(R.id.tvCatJasa),
                slug = "jasa",
                categoryName = "Jasa"
            )
        )

        categorySlots.forEach { slot ->
            slot.container.setOnClickListener {
                host.openSearch(slot.categoryName, openSupplierTab = false)
            }
        }

        val tvSuppliersStatus = view.findViewById<TextView>(R.id.tvSuppliersStatus)
        val rvHomeSuppliers = view.findViewById<RecyclerView>(R.id.rvHomeSuppliers)
        rvHomeSuppliers.layoutManager = LinearLayoutManager(requireContext())

        val supplierAdapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_home_supplier_card, parent, false)
                return object : RecyclerView.ViewHolder(itemView) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = supplierList[position]
                val v = holder.itemView

                val ivSupplierAvatar = v.findViewById<ImageView>(R.id.ivSupplierAvatar)
                val ivSupplierPlaceholder = v.findViewById<View>(R.id.ivSupplierPlaceholder)
                ProductImageLoader.loadOptional(
                    imageView = ivSupplierAvatar,
                    placeholderView = ivSupplierPlaceholder,
                    rawUrl = item.avatarUrl,
                    scope = viewLifecycleOwner.lifecycleScope
                )

                v.findViewById<TextView>(R.id.tvSupplierName).text = item.name
                v.findViewById<TextView>(R.id.tvSupplierCategories).text = item.categorySummary
                v.findViewById<TextView>(R.id.tvSupplierProductCount).text =
                    "${item.productCount} produk tersedia"
                v.findViewById<TextView>(R.id.tvSupplierMinPrice).text =
                    "Mulai ${FormatUtils.formatRupiah(item.minPrice)}"

                val openDetail = View.OnClickListener {
                    host.openSupplierDetail(
                        supplierId = item.supplierId,
                        supplierName = item.name
                    )
                }
                v.setOnClickListener(openDetail)
                v.findViewById<View>(R.id.btnDetailSupplier).setOnClickListener(openDetail)
            }

            override fun getItemCount(): Int = supplierList.size
        }
        rvHomeSuppliers.adapter = supplierAdapter

        val productRepository = ProductRepository(ApiClient.getProductApiService(requireContext()))

        viewLifecycleOwner.lifecycleScope.launch {
            productRepository.getCategories().onSuccess { response ->
                val categories = response.data.orEmpty()
                if (categories.isNotEmpty()) {
                    tvAllCategories.text = "Semua (${categories.size})"
                    categorySlots.forEachIndexed { index, slot ->
                        val matched = categories.firstOrNull {
                            it.slug.equals(slot.slug, ignoreCase = true) ||
                                it.name.equals(slot.categoryName, ignoreCase = true)
                        } ?: categories.getOrNull(index)

                        if (matched != null && matched.name.isNotBlank()) {
                            val exactName = matched.name.trim()
                            slot.categoryName = exactName
                            slot.labelView.text = if (exactName.equals("Bahan Baku", ignoreCase = true)) {
                                "Bahan\nBaku"
                            } else {
                                exactName
                            }
                        }
                    }
                }
            }
        }

        // Daftar supplier diturunkan dari GET /api/products karena backend belum punya GET /api/suppliers
        tvSuppliersStatus.text = "Memuat daftar supplier..."
        tvSuppliersStatus.visibility = View.VISIBLE
        rvHomeSuppliers.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            val result = productRepository.getProducts()
            result.onSuccess { response ->
                val products = response.data.orEmpty()
                val grouped = products.groupBy { it.supplierId }.map { (supplierId, items) ->
                    val supplierUser = items.firstOrNull()?.suppliers?.users
                    val name = supplierUser?.fullName?.takeIf { it.isNotBlank() } ?: "Supplier"
                    val avatarUrl = supplierUser?.avatarUrl?.takeIf { it.isNotBlank() }
                    val categorySummary = items.mapNotNull { it.categories?.name }
                        .distinct()
                        .joinToString(", ")
                        .ifBlank { "Berbagai kategori" }
                    val minPrice = items.minOfOrNull { it.price } ?: 0.0
                    HomeSupplierUi(
                        supplierId = supplierId,
                        name = name,
                        avatarUrl = avatarUrl,
                        categorySummary = categorySummary,
                        productCount = items.size,
                        minPrice = minPrice
                    )
                }

                supplierList.clear()
                supplierList.addAll(grouped)
                supplierAdapter.notifyDataSetChanged()

                if (supplierList.isEmpty()) {
                    tvSuppliersStatus.text = "Belum ada supplier yang tersedia."
                    tvSuppliersStatus.visibility = View.VISIBLE
                    rvHomeSuppliers.visibility = View.GONE
                } else {
                    tvSuppliersStatus.visibility = View.GONE
                    rvHomeSuppliers.visibility = View.VISIBLE
                }
            }.onFailure { error ->
                tvSuppliersStatus.text = error.message ?: "Gagal memuat daftar supplier"
                tvSuppliersStatus.visibility = View.VISIBLE
                rvHomeSuppliers.visibility = View.GONE
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Gagal memuat daftar supplier",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
