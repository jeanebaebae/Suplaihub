package com.example.suplaihub

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.suplaihub.adapter.ProductSearchAdapter
import com.example.suplaihub.model.Product
import com.google.android.material.bottomnavigation.BottomNavigationView

class SearchActivity : AppCompatActivity() {

    private lateinit var etSearch: EditText
    private lateinit var layoutSuggestions: LinearLayout
    private lateinit var layoutHasil: LinearLayout
    private lateinit var rvHasilPencarian: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var productAdapter: ProductSearchAdapter
    private lateinit var bottomNav: BottomNavigationView

    // ✅ 2. Mock Database
    private val mockDatabase = listOf(
        Product("Biji Plastik PP Homopolymer", "Rp 18.500", "50 kg"),
        Product("Resin HDPE Blow Grade", "Rp 21.000", "50 kg"),
        Product("Masterbatch Warna Putih", "Rp 32.000", "5 kg"),
        Product("Biji Plastik Daur Ulang PET", "Rp 14.500", "100 kg"),
        Product("Karton Box Corrugated", "Rp 5.000", "500 pcs"),
        Product("Mesin Injeksi Plastik", "Rp 15.000.000", "1 unit")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        // 1. Inisialisasi SEMUA View dulu di sini
        etSearch = findViewById(R.id.etSearch)
        layoutSuggestions = findViewById(R.id.layoutSuggestions)
        layoutHasil = findViewById(R.id.layoutHasil)
        rvHasilPencarian = findViewById(R.id.rvHasilPencarian)
        tvEmptyState = findViewById(R.id.tvEmptyState)

        // ✅ INISIALISASI BOTTOM NAVIGATION DI SINI (Dipindah ke atas)
        bottomNav = findViewById(R.id.bottomNavigation)

        // 2. Sekarang aman untuk dipakai
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        bottomNav.visibility = View.GONE // Sembunyikan navbar saat awal buka

        // Setup RecyclerView & Adapter
        productAdapter = ProductSearchAdapter()
        rvHasilPencarian.layoutManager = GridLayoutManager(this, 2)
        rvHasilPencarian.adapter = productAdapter

        // 3. Setup Bottom Navigation (Karena variabelnya sudah ada isinya)
        bottomNav.selectedItemId = R.id.nav_search // Paksa menu Cari yang menyala

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Kembali ke Home (MainActivity)
                    startActivity(Intent(this@SearchActivity, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profil -> {
                    //startActivity(Intent(this@SearchActivity, ProfilActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_search -> {
                    true
                }
                else -> false
            }
        }

        // 4. Pantau Ketikan User
        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val keyword = s.toString().trim()

                if (keyword.isEmpty()) {
                    layoutSuggestions.visibility = View.VISIBLE
                    layoutHasil.visibility = View.GONE
                    bottomNav.visibility = View.GONE // Sembunyikan lagi saat history muncul
                } else {
                    layoutSuggestions.visibility = View.VISIBLE
                    layoutHasil.visibility = View.GONE
                }
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        // 5. Pantau saat User menekan ENTER
        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val keyword = etSearch.text.toString().trim()
                if (keyword.isNotEmpty()) {
                    lakukanPencarian(keyword)
                }
                true
            } else {
                false
            }
        }

        // 6. Klik pada Riwayat
        findViewById<TextView>(R.id.tvHistory1).setOnClickListener {
            etSearch.setText("bahan baku plastik")
            lakukanPencarian("bahan baku plastik")
        }
    }

    private fun lakukanPencarian(keyword: String) {
        androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).hide(androidx.core.view.WindowInsetsCompat.Type.ime())

        layoutSuggestions.visibility = View.GONE
        layoutHasil.visibility = View.VISIBLE

        // ✅ MUNCULKAN NAVBAR SAAT HASIL PENCARIAN TAMPIL
        bottomNav.visibility = View.VISIBLE

        val hasilFilter = mockDatabase.filter {
            it.nama.contains(keyword, ignoreCase = true)
        }

        if (hasilFilter.isNotEmpty()) {
            productAdapter.setData(hasilFilter)
            rvHasilPencarian.visibility = View.VISIBLE
            tvEmptyState.visibility = View.GONE
        } else {
            productAdapter.setData(emptyList())
            rvHasilPencarian.visibility = View.GONE
            tvEmptyState.visibility = View.VISIBLE
        }
    }
}