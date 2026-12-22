package com.example.suplaihub

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.model.ProductDto
import com.example.suplaihub.data.repository.CartRepository
import com.example.suplaihub.data.repository.ProductRepository
import com.example.suplaihub.data.util.FormatUtils
import com.example.suplaihub.data.util.ProductImageLoader
import kotlinx.coroutines.launch

class SupplierDetailFragment : Fragment(R.layout.fragment_supplier_detail) {

    private val catalog = mutableListOf<ProductDto>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val supplierId = arguments?.getString(ARG_SUPPLIER_ID)
        val supplierName = arguments?.getString(ARG_SUPPLIER_NAME)

        val ivSupplierDetailAvatar = view.findViewById<ImageView>(R.id.ivSupplierDetailAvatar)
        val tvSupplierDetailName = view.findViewById<TextView>(R.id.tvSupplierDetailName)
        val tvSupplierDetailAddress = view.findViewById<TextView>(R.id.tvSupplierDetailAddress)
        if (!supplierName.isNullOrBlank()) {
            tvSupplierDetailName.text = supplierName
        }

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val productRepository = ProductRepository(ApiClient.getProductApiService(requireContext()))
        val cartRepository = CartRepository(ApiClient.getCartApiService(requireContext()))

        val rv = view.findViewById<RecyclerView>(R.id.rvSupplierProducts)
        rv.layoutManager = GridLayoutManager(requireContext(), 2)
        val adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_supplier_product_card, parent, false)
                return object : RecyclerView.ViewHolder(itemView) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = catalog[position]
                val v = holder.itemView
                val unit = item.unit?.takeIf { it.isNotBlank() } ?: "kg"

                val ivProductImage = v.findViewById<ImageView>(R.id.ivProductImage)
                ProductImageLoader.load(
                    imageView = ivProductImage,
                    rawUrl = item.imageUrl,
                    fallbackResId = R.drawable.img_product_pp_detail,
                    scope = viewLifecycleOwner.lifecycleScope
                )
                v.findViewById<TextView>(R.id.tvCategoryTag).apply {
                    text = (item.categories?.name ?: "UMUM").uppercase()
                    setTextColor(Color.parseColor("#750608"))
                }
                v.findViewById<TextView>(R.id.tvProductName).text = item.name
                v.findViewById<TextView>(R.id.tvPrice).text = FormatUtils.formatRupiah(item.price)
                v.findViewById<TextView>(R.id.tvStock).text =
                    "Stok ${FormatUtils.formatNumber(item.stock)} $unit"

                v.findViewById<View>(R.id.btnAddInquiry).setOnClickListener { btn ->
                    btn.isEnabled = false
                    viewLifecycleOwner.lifecycleScope.launch {
                        val result = cartRepository.addToCart(productId = item.id, quantity = 1)
                        btn.isEnabled = true
                        result.onSuccess { response ->
                            Toast.makeText(
                                requireContext(),
                                response.message.ifBlank { "${item.name} ditambahkan ke keranjang" },
                                Toast.LENGTH_SHORT
                            ).show()
                        }.onFailure { error ->
                            Toast.makeText(
                                requireContext(),
                                error.message ?: "Gagal menambahkan ke keranjang",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }

            override fun getItemCount(): Int = catalog.size
        }
        rv.adapter = adapter

        // Filter produk per supplier di client karena backend belum punya GET /api/suppliers/:id
        viewLifecycleOwner.lifecycleScope.launch {
            val result = productRepository.getProducts()
            result.onSuccess { response ->
                val all = response.data.orEmpty()
                val filtered = if (!supplierId.isNullOrBlank()) {
                    all.filter { it.supplierId == supplierId }
                } else {
                    all
                }
                catalog.clear()
                catalog.addAll(filtered)
                adapter.notifyDataSetChanged()

                val supplierUser = filtered.firstOrNull()?.suppliers?.users
                if (!supplierUser?.fullName.isNullOrBlank()) {
                    tvSupplierDetailName.text = supplierUser?.fullName
                }
                val address = supplierUser?.address?.trim()
                tvSupplierDetailAddress.text = address?.takeIf { it.isNotEmpty() } ?: "Alamat belum diatur"
                ProductImageLoader.load(
                    imageView = ivSupplierDetailAvatar,
                    rawUrl = supplierUser?.avatarUrl,
                    fallbackResId = R.drawable.img_logo_cv_plastindo,
                    scope = viewLifecycleOwner.lifecycleScope
                )
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Gagal memuat produk supplier",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    companion object {
        private const val ARG_SUPPLIER_ID = "arg_supplier_id"
        private const val ARG_SUPPLIER_NAME = "arg_supplier_name"

        fun newInstance(supplierId: String?, supplierName: String?): SupplierDetailFragment {
            return SupplierDetailFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_SUPPLIER_ID, supplierId)
                    putString(ARG_SUPPLIER_NAME, supplierName)
                }
            }
        }
    }
}
