package com.example.suplaihub

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment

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

        view.findViewById<View>(R.id.tvAllCategories).setOnClickListener {
            host.openSearch()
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
