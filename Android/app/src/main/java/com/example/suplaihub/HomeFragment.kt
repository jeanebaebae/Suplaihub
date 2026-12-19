package com.example.suplaihub

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.suplaihub.data.api.ApiClient
import com.example.suplaihub.data.repository.ProductRepository
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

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
            host.openSearch("Bahan Baku Plastik", openSupplierTab = true)
        }

        val tvAllCategories = view.findViewById<TextView>(R.id.tvAllCategories)
        tvAllCategories.setOnClickListener {
            host.openSearch()
        }

        val productRepository = ProductRepository(ApiClient.getProductApiService(requireContext()))
        viewLifecycleOwner.lifecycleScope.launch {
            productRepository.getCategories().onSuccess { response ->
                val count = response.data?.size ?: 0
                if (count > 0) {
                    tvAllCategories.text = "Semua ($count)"
                }
            }
        }

        view.findViewById<View>(R.id.btnSeeAllSuppliers).setOnClickListener {
            host.openSearch("Bahan Baku Plastik", openSupplierTab = true)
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

        val openDetail = View.OnClickListener {
            host.openSupplierDetail()
        }
        view.findViewById<View>(R.id.cardSupplier1).setOnClickListener(openDetail)
        view.findViewById<View>(R.id.btnDetailSupplier1).setOnClickListener(openDetail)
        view.findViewById<View>(R.id.cardSupplier2).setOnClickListener(openDetail)
        view.findViewById<View>(R.id.btnDetailSupplier2).setOnClickListener(openDetail)
        view.findViewById<View>(R.id.cardSupplier3).setOnClickListener(openDetail)
        view.findViewById<View>(R.id.btnDetailSupplier3).setOnClickListener(openDetail)
    }
}
