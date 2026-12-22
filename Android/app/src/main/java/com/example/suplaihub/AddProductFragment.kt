package com.example.suplaihub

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
import com.example.suplaihub.data.repository.ProductRepository
import com.example.suplaihub.data.util.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Locale

class AddProductFragment : Fragment(R.layout.fragment_add_product) {

    private lateinit var productRepository: ProductRepository
    private var categories: List<CategoryDto> = emptyList()
    private var selectedCategoryId: String? = null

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

        productRepository = ProductRepository(ApiClient.getProductApiService(requireContext()))

        val scrollView = view.findViewById<ScrollView>(R.id.scrollView)
        val etProductName = view.findViewById<EditText>(R.id.etProductName)
        val etWholesalePrice = view.findViewById<EditText>(R.id.etWholesalePrice)
        val etStockAvailable = view.findViewById<EditText>(R.id.etStockAvailable)
        val btnCategoryDropdown = view.findViewById<View>(R.id.btnCategoryDropdown)
        val tvSelectedCategory = view.findViewById<TextView>(R.id.tvSelectedCategory)
        val btnSavePublish = view.findViewById<View>(R.id.btnSavePublish)
        val btnUploadPhoto = view.findViewById<View>(R.id.btnUploadPhoto)
        val btnRemovePhoto = view.findViewById<ImageButton>(R.id.btnRemovePhoto)

        layoutUploadPlaceholder = view.findViewById(R.id.layoutUploadPlaceholder)
        layoutPhotoPreview = view.findViewById(R.id.layoutPhotoPreview)
        ivProductPreview = view.findViewById(R.id.ivProductPreview)
        tvPhotoInfo = view.findViewById(R.id.tvPhotoInfo)

        FormatUtils.attachThousandSeparator(etWholesalePrice)
        FormatUtils.attachThousandSeparator(etStockAvailable)
        setupKeyboardAutoScroll(scrollView, etProductName, etWholesalePrice, etStockAvailable)

        btnUploadPhoto.setOnClickListener {
            pickPhotoLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        btnRemovePhoto.setOnClickListener {
            clearSelectedImage()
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

            btnSavePublish.isEnabled = false
            btnSavePublish.alpha = 0.7f

            viewLifecycleOwner.lifecycleScope.launch {
                val imageBytes = selectedImageBytes
                val imageMime = selectedImageMimeType
                var uploadedImageUrl: String? = null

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
                        btnSavePublish.isEnabled = true
                        btnSavePublish.alpha = 1.0f
                        Toast.makeText(
                            requireContext(),
                            uploadFailure.message ?: "Gagal mengunggah foto produk",
                            Toast.LENGTH_LONG
                        ).show()
                        return@launch
                    }

                    uploadedImageUrl = uploadResult.getOrNull()?.data?.imageUrl
                }

                val result = productRepository.addProduct(
                    categoryId = selectedCategoryId,
                    name = name,
                    price = price,
                    stock = stock,
                    unit = "kg",
                    imageUrl = uploadedImageUrl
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

    override fun onDestroyView() {
        super.onDestroyView()
        layoutUploadPlaceholder = null
        layoutPhotoPreview = null
        ivProductPreview = null
        tvPhotoInfo = null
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

    private fun clearSelectedImage() {
        selectedImageUri = null
        selectedImageMimeType = null
        selectedImageFileName = null
        selectedImageBytes = null
        ivProductPreview?.setImageDrawable(null)
        layoutPhotoPreview?.visibility = View.GONE
        layoutUploadPlaceholder?.visibility = View.VISIBLE
    }

    companion object {
        private const val MAX_IMAGE_SIZE_BYTES = 5 * 1024 * 1024
    }
}
