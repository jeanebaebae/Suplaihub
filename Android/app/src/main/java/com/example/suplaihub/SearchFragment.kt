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
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SearchFragment : Fragment(R.layout.fragment_search) {

    private var showingSupplierTab = false

    private data class SearchProductUi(
        val categoryTag: String,
        val tagColorHex: String,
        val name: String,
        val price: String,
        val unit: String,
        val minOrder: String,
        val stock: String,
        val imageRes: Int
    )

    private data class SearchSupplierUi(
        val name: String,
        val category: String,
        val location: String,
        val moq: String,
        val startPrice: String,
        val badgeText: String,
        val badgeColorHex: String,
        val iconRes: Int,
        val iconColorHex: String,
        var isFavorite: Boolean = false
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val host = activity as? MainActivity

        val btnEditAddress = view.findViewById<View>(R.id.btnEditAddress)
        val ivLocationChevron = view.findViewById<View>(R.id.ivLocationChevron)
        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val tvEmptyPrompt = view.findViewById<View>(R.id.tvEmptyPrompt)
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

        view.findViewById<View>(R.id.btnCart).setOnClickListener {
            host?.openCart()
        }

        val products = listOf(
            SearchProductUi(
                categoryTag = "PP GRADE A",
                tagColorHex = "#750608",
                name = "Biji Plastik PP\nHomopolymer",
                price = "Rp 18.500",
                unit = "/kg",
                minOrder = "Min. 25 kg",
                stock = "Stok 12 Ton",
                imageRes = R.drawable.img_product_pp_search
            ),
            SearchProductUi(
                categoryTag = "HDPE VIRGIN",
                tagColorHex = "#750608",
                name = "Resin HDPE Blow\nGrade",
                price = "Rp 21.000",
                unit = "/kg",
                minOrder = "Min. 50 kg",
                stock = "Stok 8 Ton",
                imageRes = R.drawable.img_product_hdpe_search
            ),
            SearchProductUi(
                categoryTag = "ADDITIVE & COLOR",
                tagColorHex = "#B45309",
                name = "Masterbatch Warna\nPutih (TiO2)",
                price = "Rp 32.000",
                unit = "/kg",
                minOrder = "Min. 10 kg",
                stock = "Stok 5 Ton",
                imageRes = R.drawable.img_product_masterbatch_search
            ),
            SearchProductUi(
                categoryTag = "ECO RECYCLED",
                tagColorHex = "#059669",
                name = "Biji Plastik Daur Ulang\nPET Flakes",
                price = "Rp 14.500",
                unit = "/kg",
                minOrder = "Min. 100 kg",
                stock = "Stok 25 Ton",
                imageRes = R.drawable.img_product_pet_search
            )
        )

        val suppliers = listOf(
            SearchSupplierUi(
                name = "CV Plastindo Jaya Utama",
                category = "Bahan Baku Plastik, Polietilena & PET",
                location = "Bekasi, Jawa Barat",
                moq = "100 kg",
                startPrice = "Rp 18.500",
                badgeText = "PABRIK",
                badgeColorHex = "#750608",
                iconRes = R.drawable.ic_tab_building,
                iconColorHex = "#750608"
            ),
            SearchSupplierUi(
                name = "PT Polimer Nusantara Sejahtera",
                category = "Biji Plastik HDPE, LDPE & PP Virgin",
                location = "Cikarang, Bekasi",
                moq = "250 kg",
                startPrice = "Rp 21.000",
                badgeText = "DISTRIBUTOR",
                badgeColorHex = "#2563EB",
                iconRes = R.drawable.ic_cat_cube,
                iconColorHex = "#750608"
            ),
            SearchSupplierUi(
                name = "CV Surya Plastik Mandiri",
                category = "Plastik Daur Ulang, Flakes & Pellet",
                location = "Tangerang, Banten",
                moq = "50 kg",
                startPrice = "Rp 12.000",
                badgeText = "RECYCLE",
                badgeColorHex = "#059669",
                iconRes = R.drawable.ic_supplier_recycle,
                iconColorHex = "#750608"
            ),
            SearchSupplierUi(
                name = "PT Indo Makmur Polimer",
                category = "Resin PVC & Masterbatch Warna",
                location = "Bekasi Barat",
                moq = "500 kg",
                startPrice = "Rp 23.500",
                badgeText = "PABRIK",
                badgeColorHex = "#750608",
                iconRes = R.drawable.ic_supplier_warehouse,
                iconColorHex = "#750608"
            )
        )

        rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        rvProducts.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_search_product_card, parent, false)
                return object : RecyclerView.ViewHolder(itemView) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = products[position]
                val v = holder.itemView
                v.findViewById<ImageView>(R.id.ivProductImage).setImageResource(item.imageRes)
                v.findViewById<TextView>(R.id.tvMinOrder).text = item.minOrder
                v.findViewById<TextView>(R.id.tvCategoryTag).apply {
                    text = item.categoryTag
                    setTextColor(Color.parseColor(item.tagColorHex))
                }
                v.findViewById<TextView>(R.id.tvProductName).text = item.name
                v.findViewById<TextView>(R.id.tvPrice).text = item.price
                v.findViewById<TextView>(R.id.tvUnit).text = item.unit
                v.findViewById<TextView>(R.id.tvStock).text = item.stock

                v.setOnClickListener {
                    host?.openSupplierDetail()
                }
                v.findViewById<View>(R.id.btnAddInquiry).setOnClickListener {
                    Toast.makeText(
                        requireContext(),
                        "${item.name.replace("\n", " ")} ditambahkan ke keranjang",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun getItemCount(): Int = products.size
        }

        rvSuppliers.layoutManager = LinearLayoutManager(requireContext())
        rvSuppliers.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_search_supplier_card, parent, false)
                return object : RecyclerView.ViewHolder(itemView) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = suppliers[position]
                val v = holder.itemView
                val ivIcon = v.findViewById<ImageView>(R.id.ivSupplierIcon)
                ivIcon.setImageResource(item.iconRes)
                ImageViewCompat.setImageTintList(
                    ivIcon,
                    ColorStateList.valueOf(Color.parseColor(item.iconColorHex))
                )
                v.findViewById<TextView>(R.id.tvBadgeRibbon).apply {
                    text = item.badgeText
                    setBackgroundColor(Color.parseColor(item.badgeColorHex))
                }
                v.findViewById<TextView>(R.id.tvSupplierName).text = item.name
                v.findViewById<TextView>(R.id.tvSupplierCategory).text = item.category
                v.findViewById<TextView>(R.id.tvSupplierLocation).text = item.location
                v.findViewById<TextView>(R.id.tvSupplierMoq).text = item.moq
                v.findViewById<TextView>(R.id.tvSupplierPrice).text = item.startPrice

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
                    host?.openSupplierDetail()
                }
            }

            override fun getItemCount(): Int = suppliers.size
        }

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

                tvResultCount.text = "20 PRODUK DITEMUKAN"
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

                tvResultCount.text = "128 SUPPLIER DITEMUKAN"
                rvProducts.visibility = View.GONE
                rvSuppliers.visibility = View.VISIBLE
            }
        }

        fun updateSearchMode(query: String) {
            val hasQuery = query.isNotBlank()
            tvEmptyPrompt.visibility = if (hasQuery) View.GONE else View.VISIBLE
            resultsContainer.visibility = if (hasQuery) View.VISIBLE else View.GONE
            btnEditAddress.visibility = if (hasQuery) View.GONE else View.VISIBLE
            ivLocationChevron.visibility = if (hasQuery) View.GONE else View.VISIBLE
            if (hasQuery) {
                updateTabs()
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
                if (etSearch.text.isNullOrBlank()) {
                    etSearch.setText("Bahan Baku Plastik")
                    etSearch.setSelection(etSearch.text.length)
                }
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
