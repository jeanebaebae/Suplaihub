package com.example.suplaihub

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.repository.ProductRepository
import com.example.suplaihub.data.util.FormatUtils
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private data class HomeSupplierUi(
        val supplierId: String,
        val name: String,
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

        view.findViewById<View>(R.id.catBahanBaku).setOnClickListener {
            host.openSearch("Bahan Baku Plastik", openSupplierTab = false)
        }
        view.findViewById<View>(R.id.catKemasan).setOnClickListener {
            host.openSearch("Kemasan", openSupplierTab = false)
        }
        view.findViewById<View>(R.id.catLogistik).setOnClickListener {
            host.openSearch("Logistik", openSupplierTab = true)
        }
        view.findViewById<View>(R.id.catMesin).setOnClickListener {
            host.openSearch("Mesin", openSupplierTab = false)
        }
        view.findViewById<View>(R.id.catJasaB2B).setOnClickListener {
            host.openSearch("Jasa B2B", openSupplierTab = true)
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
                val count = response.data?.size ?: 0
                if (count > 0) {
                    tvAllCategories.text = "Semua ($count)"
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
                    val name = items.firstOrNull()?.suppliers?.users?.fullName?.takeIf { it.isNotBlank() } ?: "Supplier"
                    val categorySummary = items.mapNotNull { it.categories?.name }
                        .distinct()
                        .joinToString(", ")
                        .ifBlank { "Berbagai kategori" }
                    val minPrice = items.minOfOrNull { it.price } ?: 0.0
                    HomeSupplierUi(
                        supplierId = supplierId,
                        name = name,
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
