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
import com.example.suplaihub.data.model.ProductDto
import com.example.suplaihub.data.model.UpdateProductRequest
import com.example.suplaihub.data.repository.ProductRepository
import kotlinx.coroutines.launch

class EditProductFragment : Fragment(R.layout.fragment_edit_product) {

    private lateinit var productRepository: ProductRepository
    private var categories: List<CategoryDto> = emptyList()
    private var selectedCategoryId: String? = null
    private var productUnit: String = "kg"
    private lateinit var productId: String

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = arguments
        productId = args?.getString(ARG_PRODUCT_ID).orEmpty()
        if (productId.isBlank()) {
            Toast.makeText(requireContext(), "ID produk tidak valid", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
            return
        }

        val initialName = args?.getString(ARG_PRODUCT_NAME).orEmpty()
        val initialPrice = args?.getDouble(ARG_PRODUCT_PRICE, 0.0) ?: 0.0
        val initialStock = args?.getInt(ARG_PRODUCT_STOCK, 0) ?: 0
        productUnit = args?.getString(ARG_PRODUCT_UNIT)?.takeIf { it.isNotBlank() } ?: "kg"
        selectedCategoryId = args?.getString(ARG_CATEGORY_ID)?.takeIf { it.isNotBlank() }
        val initialCategoryName = args?.getString(ARG_CATEGORY_NAME).orEmpty()

        productRepository = ProductRepository(ApiClient.getProductApiService(requireContext()))

        val etProductName = view.findViewById<EditText>(R.id.etProductName)
        val etWholesalePrice = view.findViewById<EditText>(R.id.etWholesalePrice)
        val etStockAvailable = view.findViewById<EditText>(R.id.etStockAvailable)
        val tvPriceUnit = view.findViewById<TextView>(R.id.tvPriceUnit)
        val tvStockUnit = view.findViewById<TextView>(R.id.tvStockUnit)
        val btnCategoryDropdown = view.findViewById<View>(R.id.btnCategoryDropdown)
        val tvSelectedCategory = view.findViewById<TextView>(R.id.tvSelectedCategory)
        val btnSaveChanges = view.findViewById<View>(R.id.btnSaveChanges)

        // Prefill data produk saat ini
        etProductName.setText(initialName)
        etWholesalePrice.setText(
            if (initialPrice % 1.0 == 0.0) initialPrice.toLong().toString()
            else initialPrice.toString()
        )
        etStockAvailable.setText(initialStock.toString())
        tvPriceUnit.text = "/ $productUnit"
        tvStockUnit.text = productUnit
        if (initialCategoryName.isNotBlank()) {
            tvSelectedCategory.text = initialCategoryName
        }

        view.findViewById<View>(R.id.btnUploadPhoto).setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Upload foto produk belum tersedia di server",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Muat daftar kategori dari backend
        viewLifecycleOwner.lifecycleScope.launch {
            val result = productRepository.getCategories()
            result.onSuccess { response ->
                categories = response.data.orEmpty()
                val matched = categories.firstOrNull {
                    it.id == selectedCategoryId || it.name.equals(initialCategoryName, ignoreCase = true)
                }
                if (matched != null) {
                    selectedCategoryId = matched.id
                    tvSelectedCategory.text = matched.name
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

        btnSaveChanges.setOnClickListener {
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

            btnSaveChanges.isEnabled = false
            btnSaveChanges.alpha = 0.7f

            viewLifecycleOwner.lifecycleScope.launch {
                val request = UpdateProductRequest(
                    categoryId = selectedCategoryId,
                    name = name,
                    price = price,
                    stock = stock,
                    unit = productUnit
                )
                val result = productRepository.editProduct(productId, request)
                btnSaveChanges.isEnabled = true
                btnSaveChanges.alpha = 1.0f

                result.onSuccess { response ->
                    Toast.makeText(
                        requireContext(),
                        response.message.ifBlank { "Produk berhasil diperbarui!" },
                        Toast.LENGTH_SHORT
                    ).show()
                    parentFragmentManager.popBackStack()
                }.onFailure { error ->
                    Toast.makeText(
                        requireContext(),
                        error.message ?: "Gagal memperbarui produk",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        view.findViewById<View>(R.id.btnCancel).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    companion object {
        private const val ARG_PRODUCT_ID = "arg_product_id"
        private const val ARG_PRODUCT_NAME = "arg_product_name"
        private const val ARG_PRODUCT_PRICE = "arg_product_price"
        private const val ARG_PRODUCT_STOCK = "arg_product_stock"
        private const val ARG_PRODUCT_UNIT = "arg_product_unit"
        private const val ARG_CATEGORY_ID = "arg_category_id"
        private const val ARG_CATEGORY_NAME = "arg_category_name"

        fun newInstance(product: ProductDto): EditProductFragment {
            return EditProductFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PRODUCT_ID, product.id)
                    putString(ARG_PRODUCT_NAME, product.name)
                    putDouble(ARG_PRODUCT_PRICE, product.price)
                    putInt(ARG_PRODUCT_STOCK, product.stock)
                    putString(ARG_PRODUCT_UNIT, product.unit ?: "kg")
                    putString(ARG_CATEGORY_ID, product.categoryId ?: "")
                    putString(ARG_CATEGORY_NAME, product.categories?.name ?: "")
                }
            }
        }
    }
}
