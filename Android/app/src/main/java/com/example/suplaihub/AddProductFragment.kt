package com.example.suplaihub

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.model.CategoryDto
import com.example.suplaihub.data.repository.ProductRepository
import kotlinx.coroutines.launch

class AddProductFragment : Fragment(R.layout.fragment_add_product) {

    private lateinit var productRepository: ProductRepository
    private var categories: List<CategoryDto> = emptyList()
    private var selectedCategoryId: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        productRepository = ProductRepository(ApiClient.getProductApiService(requireContext()))

        val etProductName = view.findViewById<EditText>(R.id.etProductName)
        val etWholesalePrice = view.findViewById<EditText>(R.id.etWholesalePrice)
        val etStockAvailable = view.findViewById<EditText>(R.id.etStockAvailable)
        val btnCategoryDropdown = view.findViewById<View>(R.id.btnCategoryDropdown)
        val tvSelectedCategory = view.findViewById<TextView>(R.id.tvSelectedCategory)
        val btnSavePublish = view.findViewById<View>(R.id.btnSavePublish)

        view.findViewById<View>(R.id.btnUploadPhoto).setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Upload foto produk belum tersedia di server",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Muat kategori dari backend
        viewLifecycleOwner.lifecycleScope.launch {
            val result = productRepository.getCategories()
            result.onSuccess { response ->
                categories = response.data.orEmpty()
                if (categories.isNotEmpty()) {
                    val first = categories.first()
                    selectedCategoryId = first.id
                    tvSelectedCategory.text = first.name
                }
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Gagal memuat kategori",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        btnCategoryDropdown.setOnClickListener { anchor ->
            if (categories.isEmpty()) {
                Toast.makeText(requireContext(), "Daftar kategori belum tersedia", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val popup = PopupMenu(requireContext(), anchor)
            categories.forEachIndexed { index, cat ->
                popup.menu.add(0, index, index, cat.name)
            }
            popup.setOnMenuItemClickListener { item ->
                val chosen = categories.getOrNull(item.itemId)
                if (chosen != null) {
                    selectedCategoryId = chosen.id
                    tvSelectedCategory.text = chosen.name
                }
                true
            }
            popup.show()
        }

        btnSavePublish.setOnClickListener {
            val name = etProductName.text?.toString().orEmpty().trim()
            val priceDigits = etWholesalePrice.text?.toString().orEmpty().replace(Regex("[^0-9.]"), "")
            val stockDigits = etStockAvailable.text?.toString().orEmpty().replace(Regex("[^0-9]"), "")

            val price = priceDigits.toDoubleOrNull()
            val stock = stockDigits.toIntOrNull()

            if (name.isEmpty() || price == null || stock == null) {
                Toast.makeText(
                    requireContext(),
                    "Nama produk, harga, dan stok wajib diisi dengan angka valid",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            btnSavePublish.isEnabled = false
            btnSavePublish.alpha = 0.7f

            viewLifecycleOwner.lifecycleScope.launch {
                val result = productRepository.addProduct(
                    categoryId = selectedCategoryId,
                    name = name,
                    price = price,
                    stock = stock,
                    unit = "kg"
                )
                btnSavePublish.isEnabled = true
                btnSavePublish.alpha = 1.0f

                result.onSuccess { response ->
                    Toast.makeText(
                        requireContext(),
                        response.message.ifBlank { "Produk berhasil disimpan & diterbitkan!" },
                        Toast.LENGTH_SHORT
                    ).show()
                    parentFragmentManager.popBackStack()
                }.onFailure { error ->
                    Toast.makeText(
                        requireContext(),
                        error.message ?: "Gagal menambahkan produk",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        view.findViewById<View>(R.id.btnCancel).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
}
