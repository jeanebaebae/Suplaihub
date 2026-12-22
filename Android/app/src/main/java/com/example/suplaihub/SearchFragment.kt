package com.example.suplaihub

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.ImageViewCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.api.SessionManager
import com.example.suplaihub.data.model.ProductDto
import com.example.suplaihub.data.repository.CartRepository
import com.example.suplaihub.data.repository.ProductRepository
import com.example.suplaihub.data.repository.UserRepository
import com.example.suplaihub.data.util.FormatUtils
import com.example.suplaihub.data.util.ProductImageLoader
import kotlinx.coroutines.launch

class SearchFragment : Fragment(R.layout.fragment_search) {

    private var showingSupplierTab = false

    private data class SearchSupplierUi(
        val supplierId: String,
        val name: String,
        val avatarUrl: String?,
        val categorySummary: String,
        val productCount: Int,
        val minPrice: Double,
        var isFavorite: Boolean = false
    )

    private lateinit var productRepository: ProductRepository
    private lateinit var cartRepository: CartRepository
    private lateinit var userRepository: UserRepository
    private lateinit var sessionManager: SessionManager

    private var allProducts: List<ProductDto> = emptyList()
    private val filteredProducts = mutableListOf<ProductDto>()
    private val filteredSuppliers = mutableListOf<SearchSupplierUi>()
    private var isLoading = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val host = activity as? MainActivity

        productRepository = ProductRepository(ApiClient.getProductApiService(requireContext()))
        cartRepository = CartRepository(ApiClient.getCartApiService(requireContext()))
        userRepository = UserRepository(ApiClient.getUserApiService(requireContext()))
        sessionManager = SessionManager(requireContext())

        val tvDeliveryAddress = view.findViewById<TextView>(R.id.tvDeliveryAddress)
        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val tvEmptyPrompt = view.findViewById<TextView>(R.id.tvEmptyPrompt)
        val resultsContainer = view.findViewById<View>(R.id.resultsContainer)
        val tvResultCount = view.findViewById<TextView>(R.id.tvResultCount)
        val rvProducts = view.findViewById<RecyclerView>(R.id.rvProducts)
        val rvSuppliers = view.findViewById<RecyclerView>(R.id.rvSuppliers)

        val tabProduk = view.findViewById<View>(R.id.tabProduk)
        val ivTabProduk = view.findViewById<ImageView>(R.id.ivTabProduk)
        val tvTabProduk = view.findViewById<TextView>(R.id.tvTabProduk)
        val indicatorProduk = view.findViewById<View>(R.id.indicatorProduk)

        val tabSupplier = view.findViewById<View>(R.id.tabSupplier)
        val ivTabSupplier = view.findViewById<ImageView>(R.id.ivTabSupplier)
        val tvTabSupplier = view.findViewById<TextView>(R.id.tvTabSupplier)
        val indicatorSupplier = view.findViewById<View>(R.id.indicatorSupplier)

        // Tampilkan alamat sementara dari SessionManager sambil mengambil data terbaru dari API
        val cachedAddress = sessionManager.getAddress()
        tvDeliveryAddress.text = cachedAddress?.takeIf { it.isNotBlank() } ?: "Alamat belum diatur"

        viewLifecycleOwner.lifecycleScope.launch {
            userRepository.getProfile().onSuccess { response ->
                val address = response.data?.address?.trim()
                if (!address.isNullOrEmpty()) {
                    tvDeliveryAddress.text = address
                    sessionManager.saveAddress(address)
                } else {
                    tvDeliveryAddress.text = "Alamat belum diatur"
                }
            }
        }

        view.findViewById<View>(R.id.btnCart).setOnClickListener {
            host?.openCart()
        }

        rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        val productAdapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_search_product_card, parent, false)
                return object : RecyclerView.ViewHolder(itemView) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = filteredProducts[position]
                val v = holder.itemView
                val unit = item.unit?.takeIf { it.isNotBlank() } ?: "kg"
                val supplierName = item.suppliers?.users?.fullName?.takeIf { it.isNotBlank() } ?: "Supplier"

                val ivProductImage = v.findViewById<ImageView>(R.id.ivProductImage)
                ProductImageLoader.load(
                    imageView = ivProductImage,
                    rawUrl = item.imageUrl,
                    fallbackResId = R.drawable.img_product_pp_search,
                    scope = viewLifecycleOwner.lifecycleScope
                )
                v.findViewById<TextView>(R.id.tvMinOrder).text = supplierName
                v.findViewById<TextView>(R.id.tvCategoryTag).apply {
                    text = (item.categories?.name ?: "UMUM").uppercase()
                    setTextColor(Color.parseColor("#750608"))
                }
                v.findViewById<TextView>(R.id.tvProductName).text = item.name
                v.findViewById<TextView>(R.id.tvPrice).text = FormatUtils.formatRupiah(item.price)
                v.findViewById<TextView>(R.id.tvUnit).text = "/$unit"
                v.findViewById<TextView>(R.id.tvStock).text =
                    "Stok ${FormatUtils.formatNumber(item.stock)} $unit"

                v.setOnClickListener {
                    host?.openSupplierDetail(
                        supplierId = item.supplierId,
                        supplierName = supplierName
                    )
                }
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

            override fun getItemCount(): Int = filteredProducts.size
        }
        rvProducts.adapter = productAdapter

        rvSuppliers.layoutManager = LinearLayoutManager(requireContext())
        val supplierAdapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_search_supplier_card, parent, false)
                return object : RecyclerView.ViewHolder(itemView) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = filteredSuppliers[position]
                val v = holder.itemView
                val ivIcon = v.findViewById<ImageView>(R.id.ivSupplierIcon)
                val ivSupplierAvatar = v.findViewById<ImageView>(R.id.ivSupplierAvatar)
                ivIcon.setImageResource(R.drawable.ic_tab_building)
                ImageViewCompat.setImageTintList(
                    ivIcon,
                    ColorStateList.valueOf(Color.parseColor("#750608"))
                )
                ProductImageLoader.loadOptional(
                    imageView = ivSupplierAvatar,
                    placeholderView = ivIcon,
                    rawUrl = item.avatarUrl,
                    scope = viewLifecycleOwner.lifecycleScope
                )
                v.findViewById<TextView>(R.id.tvBadgeRibbon).apply {
                    text = "SUPPLIER"
                    setBackgroundColor(Color.parseColor("#750608"))
                }
                v.findViewById<TextView>(R.id.tvSupplierName).text = item.name
                v.findViewById<TextView>(R.id.tvSupplierCategory).text = item.categorySummary
                v.findViewById<TextView>(R.id.tvSupplierLocation).text =
                    "${item.productCount} produk tersedia"
                v.findViewById<TextView>(R.id.tvSupplierMoq).text = "-"
                v.findViewById<TextView>(R.id.tvSupplierPrice).text =
                    FormatUtils.formatRupiah(item.minPrice)

                val btnFav = v.findViewById<ImageButton>(R.id.btnFavorite)
                btnFav.setImageResource(
                    if (item.isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
                )
                btnFav.setOnClickListener {
                    item.isFavorite = !item.isFavorite
                    btnFav.setImageResource(
                        if (item.isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline
                    )
                }

                v.setOnClickListener {
                    host?.openSupplierDetail(
                        supplierId = item.supplierId,
                        supplierName = item.name
                    )
                }
            }

            override fun getItemCount(): Int = filteredSuppliers.size
        }
        rvSuppliers.adapter = supplierAdapter

        val activeColor = ContextCompat.getColor(requireContext(), R.color.suplaihub_maroon_text)
        val mutedColor = ContextCompat.getColor(requireContext(), R.color.client_text_muted)
        val poppinsBold = ResourcesCompat.getFont(requireContext(), R.font.poppins_bold)
        val poppinsMedium = ResourcesCompat.getFont(requireContext(), R.font.poppins_medium)

        fun updateTabs() {
            if (!showingSupplierTab) {
                ImageViewCompat.setImageTintList(ivTabProduk, ColorStateList.valueOf(activeColor))
                tvTabProduk.setTextColor(activeColor)
                tvTabProduk.typeface = poppinsBold
                indicatorProduk.visibility = View.VISIBLE

                ImageViewCompat.setImageTintList(ivTabSupplier, ColorStateList.valueOf(mutedColor))
                tvTabSupplier.setTextColor(mutedColor)
                tvTabSupplier.typeface = poppinsMedium
                indicatorSupplier.visibility = View.INVISIBLE

                tvResultCount.text = if (isLoading) {
                    "MEMUAT PRODUK..."
                } else {
                    "${filteredProducts.size} PRODUK DITEMUKAN"
                }
                rvProducts.visibility = View.VISIBLE
                rvSuppliers.visibility = View.GONE
            } else {
                ImageViewCompat.setImageTintList(ivTabSupplier, ColorStateList.valueOf(activeColor))
                tvTabSupplier.setTextColor(activeColor)
                tvTabSupplier.typeface = poppinsBold
                indicatorSupplier.visibility = View.VISIBLE

                ImageViewCompat.setImageTintList(ivTabProduk, ColorStateList.valueOf(mutedColor))
                tvTabProduk.setTextColor(mutedColor)
                tvTabProduk.typeface = poppinsMedium
                indicatorProduk.visibility = View.INVISIBLE

                tvResultCount.text = if (isLoading) {
                    "MEMUAT SUPPLIER..."
                } else {
                    "${filteredSuppliers.size} SUPPLIER DITEMUKAN"
                }
                rvProducts.visibility = View.GONE
                rvSuppliers.visibility = View.VISIBLE
            }
        }

        // Filter dilakukan di client karena backend belum menyediakan query search/endpoint suppliers
        fun applyFilter(query: String) {
            val normalized = query.trim().lowercase()
            val matches = if (normalized.isEmpty()) {
                allProducts
            } else {
                allProducts.filter { product ->
                    product.name.lowercase().contains(normalized) ||
                            (product.categories?.name?.lowercase()?.contains(normalized) == true) ||
                            (product.suppliers?.users?.fullName?.lowercase()?.contains(normalized) == true)
                }
            }

            filteredProducts.clear()
            filteredProducts.addAll(matches)
            productAdapter.notifyDataSetChanged()

            val grouped = matches.groupBy { it.supplierId }.map { (supplierId, items) ->
                val supplierUser = items.firstOrNull()?.suppliers?.users
                val supplierName = supplierUser?.fullName?.takeIf { it.isNotBlank() } ?: "Supplier"
                val avatarUrl = supplierUser?.avatarUrl?.takeIf { it.isNotBlank() }
                val categories = items.mapNotNull { it.categories?.name }.distinct()
                    .joinToString(", ")
                    .ifBlank { "Berbagai kategori" }
                val minPrice = items.minOfOrNull { it.price } ?: 0.0
                SearchSupplierUi(
                    supplierId = supplierId,
                    name = supplierName,
                    avatarUrl = avatarUrl,
                    categorySummary = categories,
                    productCount = items.size,
                    minPrice = minPrice
                )
            }
            filteredSuppliers.clear()
            filteredSuppliers.addAll(grouped)
            supplierAdapter.notifyDataSetChanged()
            updateTabs()
        }

        fun updateSearchMode(query: String) {
            val showResults = query.isNotBlank() || showingSupplierTab
            tvEmptyPrompt.visibility = if (showResults) View.GONE else View.VISIBLE
            resultsContainer.visibility = if (showResults) View.VISIBLE else View.GONE
            if (showResults) {
                applyFilter(query)
            }
        }

        tabProduk.setOnClickListener {
            showingSupplierTab = false
            updateTabs()
        }

        tabSupplier.setOnClickListener {
            showingSupplierTab = true
            updateTabs()
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateSearchMode(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                updateSearchMode(etSearch.text?.toString().orEmpty())
                true
            } else {
                false
            }
        }

        val initialQuery = arguments?.getString(ARG_INITIAL_QUERY).orEmpty()
        showingSupplierTab = arguments?.getBoolean(ARG_INITIAL_TAB_SUPPLIER, false) == true
        if (initialQuery.isNotBlank()) {
            etSearch.setText(initialQuery)
            etSearch.setSelection(initialQuery.length)
        }
        updateSearchMode(initialQuery)

        isLoading = true
        updateTabs()
        viewLifecycleOwner.lifecycleScope.launch {
            val result = productRepository.getProducts()
            isLoading = false
            result.onSuccess { response ->
                allProducts = response.data.orEmpty()
                applyFilter(etSearch.text?.toString().orEmpty())
            }.onFailure { error ->
                Toast.makeText(
                    requireContext(),
                    error.message ?: "Gagal memuat produk",
                    Toast.LENGTH_LONG
                ).show()
                updateTabs()
            }
        }
    }

    companion object {
        private const val ARG_INITIAL_QUERY = "arg_initial_query"
        private const val ARG_INITIAL_TAB_SUPPLIER = "arg_initial_tab_supplier"

        fun newInstance(query: String, openSupplierTab: Boolean): SearchFragment {
            return SearchFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_INITIAL_QUERY, query)
                    putBoolean(ARG_INITIAL_TAB_SUPPLIER, openSupplierTab)
                }
            }
        }
    }
}
