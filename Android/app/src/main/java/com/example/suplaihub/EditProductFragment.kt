package com.example.suplaihub

import android.graphics.BitmapFactory
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Base64
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.model.CategoryDto
import com.example.suplaihub.data.model.ProductDto
import com.example.suplaihub.data.model.UpdateProductRequest
import com.example.suplaihub.data.repository.ProductRepository
import com.example.suplaihub.data.util.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.URL
import java.util.Locale

class EditProductFragment : Fragment(R.layout.fragment_edit_product) {

    private lateinit var productRepository: ProductRepository
    private var categories: List<CategoryDto> = emptyList()
    private var selectedCategoryId: String? = null
    private var productUnit: String = "kg"
    private lateinit var productId: String

    private var initialImageUrl: String = ""
    private var isExistingPhotoRemoved: Boolean = false
    private var selectedImageUri: Uri? = null
    private var selectedImageMimeType: String? = null
    private var selectedImageFileName: String? = null
    private var selectedImageBytes: ByteArray? = null

    private var layoutUploadPlaceholder: View? = null
    private var layoutPhotoPreview: View? = null
    private var ivProductPreview: ImageView? = null
    private var tvPhotoInfo: TextView? = null

    private val pickPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            handleSelectedImage(uri)
        }
    }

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
        initialImageUrl = args?.getString(ARG_PRODUCT_IMAGE_URL).orEmpty().trim()

        productRepository = ProductRepository(ApiClient.getProductApiService(requireContext()))

        val scrollView = view.findViewById<ScrollView>(R.id.scrollView)
        val etProductName = view.findViewById<EditText>(R.id.etProductName)
        val etWholesalePrice = view.findViewById<EditText>(R.id.etWholesalePrice)
        val etStockAvailable = view.findViewById<EditText>(R.id.etStockAvailable)
        val tvPriceUnit = view.findViewById<TextView>(R.id.tvPriceUnit)
        val tvStockUnit = view.findViewById<TextView>(R.id.tvStockUnit)
        val btnCategoryDropdown = view.findViewById<View>(R.id.btnCategoryDropdown)
        val tvSelectedCategory = view.findViewById<TextView>(R.id.tvSelectedCategory)
        val btnSaveChanges = view.findViewById<View>(R.id.btnSaveChanges)
        val btnUploadPhoto = view.findViewById<View>(R.id.btnUploadPhoto)
        val btnRemovePhoto = view.findViewById<ImageButton>(R.id.btnRemovePhoto)

        layoutUploadPlaceholder = view.findViewById(R.id.layoutUploadPlaceholder)
        layoutPhotoPreview = view.findViewById(R.id.layoutPhotoPreview)
        ivProductPreview = view.findViewById(R.id.ivProductPreview)
        tvPhotoInfo = view.findViewById(R.id.tvPhotoInfo)

        // Prefill data produk saat ini dengan format pemisah ribuan
        etProductName.setText(initialName)
        etWholesalePrice.setText(FormatUtils.formatDigitsWithDots(initialPrice.toLong().toString()))
        etStockAvailable.setText(FormatUtils.formatDigitsWithDots(initialStock.toString()))
        tvPriceUnit.text = "/ $productUnit"
        tvStockUnit.text = productUnit
        if (initialCategoryName.isNotBlank()) {
            tvSelectedCategory.text = initialCategoryName
        }

        FormatUtils.attachThousandSeparator(etWholesalePrice)
        FormatUtils.attachThousandSeparator(etStockAvailable)
        setupKeyboardAutoScroll(scrollView, etProductName, etWholesalePrice, etStockAvailable)

        if (initialImageUrl.isNotBlank()) {
            loadExistingImagePreview(initialImageUrl)
        }

        btnUploadPhoto.setOnClickListener {
            pickPhotoLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        btnRemovePhoto.setOnClickListener {
            clearSelectedImage()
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
            val priceLong = FormatUtils.parseDigitsToLong(etWholesalePrice.text)
            val stockLong = FormatUtils.parseDigitsToLong(etStockAvailable.text)

            val price = priceLong?.toDouble()
            val stock = stockLong?.takeIf { it <= Int.MAX_VALUE }?.toInt()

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
                val imageBytes = selectedImageBytes
                val imageMime = selectedImageMimeType
                var resolvedImageUrl: String? = null

                if (imageBytes != null && imageMime != null) {
                    val base64Image = withContext(Dispatchers.IO) {
                        Base64.encodeToString(imageBytes, Base64.NO_WRAP)
                    }
                    val uploadResult = productRepository.uploadProductImage(
                        imageBase64 = base64Image,
                        mimeType = imageMime,
                        fileName = selectedImageFileName
                    )

                    val uploadFailure = uploadResult.exceptionOrNull()
                    if (uploadFailure != null) {
                        btnSaveChanges.isEnabled = true
                        btnSaveChanges.alpha = 1.0f
                        Toast.makeText(
                            requireContext(),
                            uploadFailure.message ?: "Gagal mengunggah foto produk",
                            Toast.LENGTH_LONG
                        ).show()
                        return@launch
                    }

                    resolvedImageUrl = uploadResult.getOrNull()?.data?.imageUrl
                } else if (isExistingPhotoRemoved && initialImageUrl.isNotBlank()) {
                    resolvedImageUrl = ""
                }

                val request = UpdateProductRequest(
                    categoryId = selectedCategoryId,
                    name = name,
                    price = price,
                    stock = stock,
                    unit = productUnit,
                    imageUrl = resolvedImageUrl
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

    override fun onDestroyView() {
        super.onDestroyView()
        layoutUploadPlaceholder = null
        layoutPhotoPreview = null
        ivProductPreview = null
        tvPhotoInfo = null
    }

    private fun loadExistingImagePreview(rawUrl: String) {
        val fullUrl = if (rawUrl.startsWith("http://", ignoreCase = true) ||
            rawUrl.startsWith("https://", ignoreCase = true)
        ) {
            rawUrl
        } else {
            "${ApiClient.BASE_URL.trimEnd('/')}/${rawUrl.trimStart('/')}"
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                try {
                    URL(fullUrl).openStream().use { input ->
                        BitmapFactory.decodeStream(input)
                    }
                } catch (_: Exception) {
                    null
                }
            }

            if (bitmap != null && selectedImageUri == null && !isExistingPhotoRemoved) {
                ivProductPreview?.setImageBitmap(bitmap)
                tvPhotoInfo?.text = "Foto produk saat ini • Ketuk untuk ganti"
                layoutUploadPlaceholder?.visibility = View.GONE
                layoutPhotoPreview?.visibility = View.VISIBLE
            }
        }
    }

    private fun handleSelectedImage(uri: Uri) {
        val resolver = requireContext().contentResolver
        val rawMime = resolver.getType(uri)?.lowercase(Locale.ROOT)
        val mimeType = when (rawMime) {
            "image/jpeg", "image/jpg" -> "image/jpeg"
            "image/png" -> "image/png"
            else -> {
                Toast.makeText(
                    requireContext(),
                    "Format foto harus JPG atau PNG",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val fileMeta = withContext(Dispatchers.IO) {
                var displayName = "foto_produk"
                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIdx >= 0) {
                            displayName = cursor.getString(nameIdx) ?: displayName
                        }
                    }
                }

                val buffer = ByteArrayOutputStream()
                var tooLarge = false
                resolver.openInputStream(uri)?.use { input ->
                    val chunk = ByteArray(8 * 1024)
                    var total = 0
                    while (true) {
                        val read = input.read(chunk)
                        if (read == -1) break
                        total += read
                        if (total > MAX_IMAGE_SIZE_BYTES) {
                            tooLarge = true
                            break
                        }
                        buffer.write(chunk, 0, read)
                    }
                } ?: return@withContext null

                if (tooLarge) {
                    Triple(displayName, ByteArray(0), true)
                } else {
                    Triple(displayName, buffer.toByteArray(), false)
                }
            }

            if (fileMeta == null) {
                Toast.makeText(requireContext(), "Gagal membaca file gambar", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val (displayName, bytes, tooLarge) = fileMeta
            if (tooLarge) {
                Toast.makeText(
                    requireContext(),
                    "Ukuran foto melebihi batas maksimal 5 MB",
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            if (bytes.isEmpty()) {
                Toast.makeText(requireContext(), "File gambar kosong", Toast.LENGTH_SHORT).show()
                return@launch
            }

            selectedImageUri = uri
            selectedImageMimeType = mimeType
            selectedImageFileName = displayName
            selectedImageBytes = bytes
            isExistingPhotoRemoved = false

            ivProductPreview?.setImageURI(uri)
            val sizeKb = (bytes.size / 1024.0)
            val sizeText = if (sizeKb >= 1024.0) {
                String.format(Locale.US, "%.1f MB", sizeKb / 1024.0)
            } else {
                String.format(Locale.US, "%.0f KB", sizeKb)
            }
            tvPhotoInfo?.text = "$displayName ($sizeText) • Ketuk untuk ganti"
            layoutUploadPlaceholder?.visibility = View.GONE
            layoutPhotoPreview?.visibility = View.VISIBLE
        }
    }

    private fun clearSelectedImage() {
        selectedImageUri = null
        selectedImageMimeType = null
        selectedImageFileName = null
        selectedImageBytes = null
        if (initialImageUrl.isNotBlank()) {
            isExistingPhotoRemoved = true
        }
        ivProductPreview?.setImageDrawable(null)
        layoutPhotoPreview?.visibility = View.GONE
        layoutUploadPlaceholder?.visibility = View.VISIBLE
    }

    private fun setupKeyboardAutoScroll(scrollView: ScrollView, vararg inputs: EditText) {
        val extraMarginPx = (32 * resources.displayMetrics.density).toInt()

        fun ensureVisible(target: View) {
            scrollView.post {
                val rect = Rect()
                target.getDrawingRect(rect)
                rect.bottom += extraMarginPx
                scrollView.requestChildRectangleOnScreen(target, rect, false)
            }
        }

        scrollView.addOnLayoutChangeListener { _, _, _, _, bottom, _, _, _, oldBottom ->
            if (bottom < oldBottom) {
                scrollView.findFocus()?.let { ensureVisible(it) }
            }
        }

        inputs.forEach { input ->
            input.setOnFocusChangeListener { v, hasFocus ->
                if (hasFocus) {
                    ensureVisible(v)
                }
            }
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
        private const val ARG_PRODUCT_IMAGE_URL = "arg_product_image_url"
        private const val MAX_IMAGE_SIZE_BYTES = 5 * 1024 * 1024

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
                    putString(ARG_PRODUCT_IMAGE_URL, product.imageUrl ?: "")
                }
            }
        }
    }
}
